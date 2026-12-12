package nil.eval.risk.domain.model

data class SeniorStatus(
    val zone: SafeZone?,
    val latitude: Double?,
    val longitude: Double?,
    val gpsAccuracy: Float,
    val timestamp: Long,
    val batteryLevel: Int,
    val activity: UserActivity,
)
