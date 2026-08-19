package kr.co.codeclip

import java.time.Duration
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

class MessageMonitor(
    private val reader: MessageDatabaseReader,
    private val extractor: SecretExtractor,
    private val onSecretsChanged: (List<DetectedSecret>) -> Unit,
    private val onError: (String) -> Unit,
    private val retention: Duration = Duration.ofMinutes(5)
) : AutoCloseable {
    private val executor = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "messages-monitor").apply { isDaemon = true }
    }
    private val secrets = linkedMapOf<SecretKind, DetectedSecret>()
    private var lastRowId = 0L
    private var initialized = false
    private var task: ScheduledFuture<*>? = null

    fun start() {
        if (task != null) return

        task = executor.scheduleWithFixedDelay(::pollSafely, 0, 1, TimeUnit.SECONDS)
    }

    private fun pollSafely() {
        try {
            if (!initialized) {
                // 권한이 나중에 허용되더라도 기존 메시지를 처음부터 훑지 않는다.
                lastRowId = reader.latestRowId()
                initialized = true
                onSecretsChanged(emptyList())
                return
            }

            val messages = reader.messagesAfter(lastRowId)
            messages.forEach { message ->
                lastRowId = maxOf(lastRowId, message.rowId)
                extractor.extract(message.text, message.rowId).forEach { secret ->
                    secrets[secret.kind] = secret
                }
            }

            val expiresBefore = Instant.now().minus(retention)
            val expired = secrets.entries.removeIf { (_, secret) ->
                secret.detectedAt.isBefore(expiresBefore)
            }

            if (messages.isNotEmpty() || expired) {
                onSecretsChanged(secrets.values.toList())
            }
        } catch (error: Exception) {
            reader.close()
            onError(readableError(error))
        }
    }

    private fun readableError(error: Exception): String {
        val message = error.message.orEmpty()
        return if (
            message.contains("authorization denied", ignoreCase = true) ||
            message.contains("operation not permitted", ignoreCase = true) ||
            message.contains("not authorized", ignoreCase = true)
        ) {
            "전체 디스크 접근 권한이 필요합니다"
        } else if (message.contains("readonly", ignoreCase = true) ||
            message.contains("read-only", ignoreCase = true)
        ) {
            "읽기 전용 DB 연결에 실패했습니다"
        } else if (message.contains("no such table", ignoreCase = true)) {
            "Messages DB 형식이 예상과 다릅니다"
        } else {
            "Messages DB 연결 실패"
        }
    }

    override fun close() {
        task?.cancel(true)
        executor.shutdownNow()
        reader.close()
    }
}
