package nil.eval.risk.domain

import nil.eval.risk.domain.model.ActivitySample
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.SafeZone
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
    activity: UserActivity,
    batteryLevel: Int,
    now: Long,
): ContextSnapshot {
    val distance = zone?.let { distanceMeters(latitude, longitude, it.latitude, it.longitude) } ?: -1f
    val insideZone = zone == null || distance <= zone.radius

    val outTimestamp = when {
        insideZone -> 0L
        previousOutTimestamp > 0L -> previousOutTimestamp
        else -> now
    }

    val idleTime = if (lastMovementAt > 0L) now - lastMovementAt else 0L

    return ContextSnapshot(
        latitude = latitude,
        longitude = longitude,
        insideZone = insideZone,
        distance = distance,
        outTimestamp = outTimestamp,
        timestamp = now,
        activity = activity,
        speed = speed,
        batteryLevel = batteryLevel,
        idleTime = idleTime,
        gpsAccuracy = accuracy,
    )
}

fun currentActivity(last: ActivitySample?, now: Long): UserActivity {
    if (last == null) return UserActivity.UNKNOWN
    if (last.activity == UserActivity.STILL) return UserActivity.STILL
    if (now - last.timestamp > ACTIVITY_MAX_AGE_MS) return UserActivity.UNKNOWN
    return last.activity
}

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
