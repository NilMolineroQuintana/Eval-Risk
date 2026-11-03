package nil.eval.risk.domain.model

data class UserConfig(
    val mode: String? = null,
    val pin: String? = null,
) {
    companion object {
        const val MODE_SENIOR = "senior"
        const val MODE_CUIDADOR = "cuidador"
    }
}
