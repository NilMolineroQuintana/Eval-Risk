package nil.eval.risk.domain

import nil.eval.risk.domain.model.ActivitySample
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.SnapshotTrigger
import nil.eval.risk.domain.model.UserActivity
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

const val MOVEMENT_THRESHOLD_METERS = 25f

// Si la última actividad detectada es más antigua que esto, se guarda UNKNOWN (salvo STILL, ver currentActivity)
const val ACTIVITY_MAX_AGE_MS = 5 * 60_000L

fun buildSnapshot(
    latitude: Double,
    longitude: Double,
    speed: Float,
    accuracy: Float,
    zone: SafeZone?,
    previousOutTimestamp: Long,
    lastMovementAt: Long,
    lastActivity: ActivitySample?,
    batteryLevel: Int,
    charging: Boolean,
    deviceId: String,
    trigger: SnapshotTrigger,
    now: Long,
): ContextSnapshot {
    val distance = zone?.let { distanceMeters(latitude, longitude, it.latitude, it.longitude) } ?: -1f
    val insideZone = zone == null || distance <= zone.radius

    val outTimestamp = when {
        insideZone -> 0L
        previousOutTimestamp > 0L -> previousOutTimestamp
        else -> now
    }

    val idleTimeMs = if (lastMovementAt > 0L) now - lastMovementAt else 0L

    return ContextSnapshot(
        latitude = latitude,
        longitude = longitude,
        insideZone = insideZone,
        distance = distance,
        outTimestamp = outTimestamp,
        timestamp = now,
        activity = currentActivity(lastActivity, now),
        speed = speed,
        batteryLevel = batteryLevel,
        idleTimeMs = idleTimeMs,
        gpsAccuracy = accuracy,
        charging = charging,
        activityConfidence = lastActivity?.confidence ?: -1,
        activityAgeMs = lastActivity?.let { now - it.timestamp } ?: -1L,
        zoneLatitude = zone?.latitude ?: 0.0,
        zoneLongitude = zone?.longitude ?: 0.0,
        zoneRadius = zone?.radius ?: -1f,
        deviceId = deviceId,
        trigger = trigger,
    )
}

fun currentActivity(last: ActivitySample?, now: Long): UserActivity {
    if (last == null) return UserActivity.UNKNOWN
    if (last.activity == UserActivity.STILL) return UserActivity.STILL
    if (now - last.timestamp > ACTIVITY_MAX_AGE_MS) return UserActivity.UNKNOWN
    return last.activity
}

// Al arrancar el servicio se descarta la actividad heredada de una sesión anterior:
// sin esto, una muestra STILL de hace horas se guardaría como actividad actual
fun freshActivityOrNull(sample: ActivitySample?, now: Long): ActivitySample? =
    sample?.takeIf { now - it.timestamp <= ACTIVITY_MAX_AGE_MS }

fun hasMoved(anchor: Pair<Double, Double>?, latitude: Double, longitude: Double): Boolean {
    if (anchor == null) return true
    return distanceMeters(anchor.first, anchor.second, latitude, longitude) > MOVEMENT_THRESHOLD_METERS
}

fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
    val earthRadius = 6_371_000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    return (earthRadius * 2 * atan2(sqrt(a), sqrt(1 - a))).toFloat()
}
