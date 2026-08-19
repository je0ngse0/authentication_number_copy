package kr.co.codeclip

class SecretExtractor {
    private val verificationPatterns = listOf(
        Regex(
            """(?:인증\s*번호|인증\s*코드|보안\s*코드|verification\s*code|security\s*code|OTP)\D{0,20}(\d{4,8})""",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            """(\d{4,8})\D{0,20}(?:인증\s*번호|인증\s*코드|보안\s*코드|verification\s*code|security\s*code|OTP)""",
            RegexOption.IGNORE_CASE
        )
    )

    private val passwordPattern = Regex(
        """(?:^|[,\[\]\s])PW\s*:\s*([^\s,;\]\r\n]+)""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE)
    )

    fun extract(message: String, rowId: Long): List<DetectedSecret> {
        val results = mutableListOf<DetectedSecret>()

        verificationPatterns.firstNotNullOfOrNull { pattern ->
            pattern.find(message)?.groupValues?.getOrNull(1)
        }?.let { code ->
            results += DetectedSecret(SecretKind.VERIFICATION_CODE, code, rowId)
        }

        passwordPattern.find(message)?.groupValues?.getOrNull(1)?.let { password ->
            results += DetectedSecret(SecretKind.PASSWORD, password, rowId)
        }

        return results
    }
}

