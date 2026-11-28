package nil.eval.risk.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.UserActivity

@Entity(
    tableName = "context_snapshots"
)
data class ContextSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val insideZone: Boolean,
    val distance: Float,
    val outTimestamp: Long,
    val timestamp: Long,
    val activity: String,
    val speed: Float,
    val batteryLevel: Int,
    val idleTime: Long,
    val gpsAccuracy: Float,
)

fun ContextSnapshotEntity.toDomain() = ContextSnapshot(
    id = id,
    latitude = latitude,
    longitude = longitude,
    insideZone = insideZone,
    distance = distance,
    outTimestamp = outTimestamp,
    timestamp = timestamp,
    activity = UserActivity.valueOf(activity),
    speed = speed,
    batteryLevel = batteryLevel,
    idleTime = idleTime,
    gpsAccuracy = gpsAccuracy,
)

fun ContextSnapshot.toEntity() = ContextSnapshotEntity(
    latitude = latitude,
    longitude = longitude,
    insideZone = insideZone,
    distance = distance,
    outTimestamp = outTimestamp,
    timestamp = timestamp,
    activity = activity.name,
    speed = speed,
    batteryLevel = batteryLevel,
    idleTime = idleTime,
    gpsAccuracy = gpsAccuracy,
)