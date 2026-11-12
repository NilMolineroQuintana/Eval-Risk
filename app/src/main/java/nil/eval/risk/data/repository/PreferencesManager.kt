package nil.eval.risk.data.repository

import android.content.SharedPreferences
import nil.eval.risk.domain.model.SafeZone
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

    fun clear() {
        preferences.edit().clear().commit()
    }
}
