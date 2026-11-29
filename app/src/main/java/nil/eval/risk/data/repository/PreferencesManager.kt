package nil.eval.risk.data.repository

import android.content.SharedPreferences
import nil.eval.risk.domain.model.ActivitySample
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.UserActivity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    private val preferences: SharedPreferences
) {

    var mode: String?
        get() = preferences.getString("mode", null)
        set(value) { preferences.edit().putString("mode", value).commit() }

    var pin: String?
        get() = preferences.getString("pin", null)
        set(value) { preferences.edit().putString("pin", value).commit() }

    var safeZone: SafeZone?
        get() {
            if (!preferences.contains("zone_lat")) return null
            return SafeZone(
                latitude = preferences.getFloat("zone_lat", 0f).toDouble(),
                longitude = preferences.getFloat("zone_lon", 0f).toDouble(),
                radius = preferences.getFloat("zone_radius", 0f),
            )
        }
        set(value) {
            val editor = preferences.edit()
            if (value == null) {
                editor.remove("zone_lat").remove("zone_lon").remove("zone_radius")
            } else {
                editor.putFloat("zone_lat", value.latitude.toFloat())
                    .putFloat("zone_lon", value.longitude.toFloat())
                    .putFloat("zone_radius", value.radius)
            }
            editor.commit()
        }

    var telemetryEnabled: Boolean
        get() = preferences.getBoolean("telemetry_enabled", false)
        set(value) { preferences.edit().putBoolean("telemetry_enabled", value).commit() }

    var outTimestamp: Long
        get() = preferences.getLong("out_timestamp", 0L)
        set(value) { preferences.edit().putLong("out_timestamp", value).commit() }

    var lastMovementAt: Long
        get() = preferences.getLong("last_movement_at", 0L)
        set(value) { preferences.edit().putLong("last_movement_at", value).commit() }

    var movementAnchor: Pair<Double, Double>?
        get() {
            if (!preferences.contains("anchor_lat")) return null
            return Pair(
                preferences.getFloat("anchor_lat", 0f).toDouble(),
                preferences.getFloat("anchor_lon", 0f).toDouble(),
            )
        }
        set(value) {
            val editor = preferences.edit()
            if (value == null) {
                editor.remove("anchor_lat").remove("anchor_lon")
            } else {
                editor.putFloat("anchor_lat", value.first.toFloat())
                    .putFloat("anchor_lon", value.second.toFloat())
            }
            editor.commit()
        }

    var lastActivity: ActivitySample?
        get() {
            val name = preferences.getString("activity_type", null) ?: return null
            val activity = UserActivity.entries.find { it.name == name } ?: return null
            return ActivitySample(
                activity = activity,
                confidence = preferences.getInt("activity_confidence", 0),
                timestamp = preferences.getLong("activity_timestamp", 0L),
            )
        }
        set(value) {
            val editor = preferences.edit()
            if (value == null) {
                editor.remove("activity_type").remove("activity_confidence").remove("activity_timestamp")
            } else {
                editor.putString("activity_type", value.activity.name)
                    .putInt("activity_confidence", value.confidence)
                    .putLong("activity_timestamp", value.timestamp)
            }
            editor.commit()
        }

    fun clear() {
        preferences.edit().clear().commit()
    }
}
