package nil.eval.risk.data.repository

import android.os.Build
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import nil.eval.risk.AppError
import nil.eval.risk.BuildConfig
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.UserConfig
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val preferencesManager: PreferencesManager
) : UserRepository {

    private fun userDoc() = firebaseAuth.currentUser?.uid?.let {
        firestore.collection("users").document(it)
    }

    override suspend fun syncFromCloud(): Boolean {
        val doc = userDoc() ?: return false
        return try {
            val snapshot = withTimeout(CLOUD_TIMEOUT_MS) { doc.get(Source.SERVER).await() }

            preferencesManager.mode = snapshot.getString("mode")
            preferencesManager.pin = snapshot.getString("pin")

            val latitude = snapshot.getDouble("safeZone.latitude")
            val longitude = snapshot.getDouble("safeZone.longitude")
            val radius = snapshot.getDouble("safeZone.radius")
            preferencesManager.safeZone =
                if (latitude != null && longitude != null && radius != null) {
                    SafeZone(latitude, longitude, radius.toFloat())
                } else null
            true
        } catch (e: Exception) {
            Log.w("UserRepository", "Sin conexión con Firestore, se usa la configuración local", e)
            false
        }
    }

    override suspend fun getUserConfig(): UserConfig =
        UserConfig(
            mode = preferencesManager.mode,
            pin = preferencesManager.pin,
        )

    override suspend fun saveMode(mode: String): AppError {
        val result = save("mode", mode)
        if (result == AppError.Ok) preferencesManager.mode = mode
        return result
    }

    override suspend fun savePin(pin: String): AppError {
        val result = save("pin", pin)
        if (result == AppError.Ok) preferencesManager.pin = pin
        return result
    }

    override suspend fun getSafeZone(): SafeZone? = preferencesManager.safeZone

    override suspend fun saveSafeZone(zone: SafeZone): AppError {
        val value = mapOf(
            "latitude" to zone.latitude,
            "longitude" to zone.longitude,
            "radius" to zone.radius,
        )
        val result = save("safeZone", value)
        if (result == AppError.Ok) preferencesManager.safeZone = zone
        return result
    }

    override suspend fun saveDeviceInfo(): AppError {
        val value = mapOf(
            "manufacturer" to Build.MANUFACTURER,
            "model" to Build.MODEL,
            "sdk" to Build.VERSION.SDK_INT,
            "appVersion" to BuildConfig.VERSION_NAME,
        )
        return save("device", value)
    }

    override fun clearLocalConfig() {
        preferencesManager.clear()
    }

    private fun save(field: String, value: Any): AppError {
        val doc = userDoc() ?: return AppError.NotLoggedIn
        doc.set(mapOf(field to value), SetOptions.merge())
            .addOnFailureListener { e ->
                Log.e("UserRepository", "Error al guardar $field en users/{uid}", e)
            }
        return AppError.Ok
    }

    companion object {
        private const val CLOUD_TIMEOUT_MS = 3_000L
    }
}
