package nil.eval.risk.domain.model

data class ContextSnapshot(
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val insideZone: Boolean,
    val distance: Float,
    val outTimestamp: Long,
    val timestamp: Long,
    val activity: UserActivity,
    val speed: Float,
    val batteryLevel: Int,
    val idleTime: Long,
    val gpsAccuracy: Float,
)