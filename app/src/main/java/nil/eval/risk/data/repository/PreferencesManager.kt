package nil.eval.risk.data.repository

import android.content.SharedPreferences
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

    fun clear() {
        preferences.edit().clear().commit()
    }
}
