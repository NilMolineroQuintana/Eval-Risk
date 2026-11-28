package nil.eval.risk.domain.model

data class SafeZone(
    val latitude: Double,
    val longitude: Double,
    val radius: Float,
) {
    companion object {
        const val MIN_RADIUS = 50f
        const val MAX_RADIUS = 1000f
        const val DEFAULT_RADIUS = 250f
    }
}
