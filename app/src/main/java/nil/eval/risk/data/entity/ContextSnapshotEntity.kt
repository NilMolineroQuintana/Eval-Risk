package nil.eval.risk.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.SnapshotTrigger
import nil.eval.risk.domain.model.UserActivity

@Entity(
    tableName = "context_snapshots"
)
data class ContextSnapshotEntity(
    @PrimaryKey val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val insideZone: Boolean,
    val distance: Float,
    val outTimestamp: Long,
    val activity: String,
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
    val trigger: String,
)

fun ContextSnapshotEntity.toDomain() = ContextSnapshot(
    timestamp = timestamp,
    latitude = latitude,
    longitude = longitude,
    insideZone = insideZone,
    distance = distance,
    outTimestamp = outTimestamp,
    activity = UserActivity.valueOf(activity),
    speed = speed,
    batteryLevel = batteryLevel,
    idleTimeMs = idleTimeMs,
    gpsAccuracy = gpsAccuracy,
    charging = charging,
    activityConfidence = activityConfidence,
    activityAgeMs = activityAgeMs,
    zoneLatitude = zoneLatitude,
    zoneLongitude = zoneLongitude,
    zoneRadius = zoneRadius,
    deviceId = deviceId,
    trigger = SnapshotTrigger.valueOf(trigger),
)

fun ContextSnapshot.toEntity() = ContextSnapshotEntity(
    timestamp = timestamp,
    latitude = latitude,
    longitude = longitude,
    insideZone = insideZone,
    distance = distance,
    outTimestamp = outTimestamp,
    activity = activity.name,
    speed = speed,
    batteryLevel = batteryLevel,
    idleTimeMs = idleTimeMs,
    gpsAccuracy = gpsAccuracy,
    charging = charging,
    activityConfidence = activityConfidence,
    activityAgeMs = activityAgeMs,
    zoneLatitude = zoneLatitude,
    zoneLongitude = zoneLongitude,
    zoneRadius = zoneRadius,
    deviceId = deviceId,
    trigger = trigger.name,
)
