package nil.eval.risk.domain.model

data class ContextSnapshot(
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val insideZone: Boolean,
    val distance: Float,
    val outTimestamp: Long,
    val activity: UserActivity,
    val speed: Float,
    val batteryLevel: Int,
    val idleTimeMs: Long,
    val gpsAccuracy: Float,
    val charging: Boolean,
    val activityConfidence: Int,
    val activityAgeMs: Long,
    val zoneLatitude: Double,
    val zoneLongitude: Double,
    val zoneRadius: Float,
    val deviceId: String,
    val trigger: SnapshotTrigger,
)

enum class SnapshotTrigger {
    PERIODIC,
    START,
    GEOFENCE,
}