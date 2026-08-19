package kr.co.codeclip

import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

data class IncomingMessage(val rowId: Long, val text: String)

class MessageDatabaseReader(
    private val databasePath: Path = Path.of(
        System.getProperty("user.home"),
        "Library",
        "Messages",
        "chat.db"
    )
) : AutoCloseable {
    private var connection: Connection? = null

    fun latestRowId(): Long {
        val sql = "SELECT COALESCE(MAX(ROWID), 0) FROM message"
        openConnection().createStatement().use { statement ->
            statement.executeQuery(sql).use { result ->
                return if (result.next()) result.getLong(1) else 0L
            }
        }
    }

    fun messagesAfter(rowId: Long): List<IncomingMessage> {
        val sql = """
            SELECT ROWID, text
            FROM message
            WHERE ROWID > ?
              AND is_from_me = 0
              AND text IS NOT NULL
            ORDER BY ROWID ASC
        """.trimIndent()

        openConnection().prepareStatement(sql).use { statement ->
            statement.setLong(1, rowId)
            statement.executeQuery().use { result ->
                val messages = mutableListOf<IncomingMessage>()
                while (result.next()) {
                    messages += IncomingMessage(
                        rowId = result.getLong("ROWID"),
                        text = result.getString("text")
                    )
                }
                return messages
            }
        }
    }

    private fun openConnection(): Connection {
        connection?.takeUnless(Connection::isClosed)?.let { return it }

        require(Files.exists(databasePath)) {
            "Messages DB를 찾지 못했습니다: $databasePath"
        }

        val url = "jdbc:sqlite:file:${databasePath.toAbsolutePath()}?mode=ro"
        // mode=ro가 SQLite 연결 생성 시점부터 읽기 전용을 보장한다.
        // 연결 후 Connection#setReadOnly를 호출하면 sqlite-jdbc가 예외를 낸다.
        return DriverManager.getConnection(url).also { connection = it }
    }

    override fun close() {
        connection?.close()
        connection = null
    }
}
