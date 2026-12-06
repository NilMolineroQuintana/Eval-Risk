package nil.eval.risk.domain.model

data class LinkCode(
    val code: String,
    val expiresAt: Long,
)

object LinkCodeFormat {
    const val LENGTH = 6
    const val TTL_MS = 10 * 60 * 1000L

    private const val QR_PREFIX = "evalrisk:link:"
    private val CODE_REGEX = Regex("\\d{$LENGTH}")

    fun isValid(code: String): Boolean = CODE_REGEX.matches(code)

    fun toQrPayload(code: String): String = QR_PREFIX + code

    fun parse(raw: String): String? {
        val text = raw.trim()
        val code = if (text.startsWith(QR_PREFIX)) text.removePrefix(QR_PREFIX) else text
        return code.takeIf(::isValid)
    }
}
