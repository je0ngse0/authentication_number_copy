package kr.co.codeclip

import java.time.Instant

enum class SecretKind {
    VERIFICATION_CODE,
    PASSWORD
}

data class DetectedSecret(
    val kind: SecretKind,
    val value: String,
    val sourceRowId: Long,
    val detectedAt: Instant = Instant.now()
) {
    val menuLabel: String
        get() = when (kind) {
            SecretKind.VERIFICATION_CODE -> "인증번호: $value"
            SecretKind.PASSWORD -> "PW: ${mask(value)}"
        }

    private fun mask(raw: String): String {
        if (raw.length <= 2) return "•".repeat(raw.length)
        return raw.take(2) + "•".repeat((raw.length - 2).coerceAtMost(6))
    }
}

