package nil.eval.risk.domain.model

data class SeniorAlert(
    val id: String,
    val title: String,
    val description: String,
    val riskLevel: String,
    val method: String,
    val detectedAt: Long,
)
