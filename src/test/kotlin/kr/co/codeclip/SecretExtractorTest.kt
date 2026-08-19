package kr.co.codeclip

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SecretExtractorTest {
    private val extractor = SecretExtractor()

    @Test
    fun `한국어 인증번호를 추출한다`() {
        val message = """
            [Web발신]
            [인증번호:354873] 사용자본인 인증번호를 입력해주세요(U Cloud)
        """.trimIndent()

        val result = extractor.extract(message, 1L)

        assertEquals("354873", result.single().value)
        assertEquals(SecretKind.VERIFICATION_CODE, result.single().kind)
    }

    @Test
    fun `PW 값을 특수문자까지 추출한다`() {
        val message = """
            [Web발신]
            [APPM] HOST : SA-ixiassist-prd-sr02, ID : root, PW : TL^b
        """.trimIndent()

        val result = extractor.extract(message, 2L)

        assertEquals("TL^b", result.single().value)
        assertEquals(SecretKind.PASSWORD, result.single().kind)
    }

    @Test
    fun `일반 숫자는 인증번호로 오인하지 않는다`() {
        val result = extractor.extract("주문번호 354873의 배송이 시작되었습니다", 3L)

        assertTrue(result.isEmpty())
    }
}

