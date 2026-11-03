package nil.eval.risk.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import nil.eval.risk.AppError
import nil.eval.risk.domain.interfaces.UserRepository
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

    override suspend fun getUserConfig(): UserConfig? {
        if (preferencesManager.mode != null) {
            return UserConfig(
                mode = preferencesManager.mode,
                pin = preferencesManager.pin,
            )
        }

        val doc = userDoc() ?: return null
        return try {
            val snapshot = doc.get().await()
            val config = UserConfig(
                mode = snapshot.getString("mode"),
                pin = snapshot.getString("pin"),
            )
            preferencesManager.mode = config.mode
            preferencesManager.pin = config.pin
            config
        } catch (e: Exception) {
            Log.e("UserRepository", "Error al leer users/{uid}", e)
            null
        }
    }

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

    override fun clearLocalConfig() {
        preferencesManager.clear()
    }

    private fun save(field: String, value: String): AppError {
        val doc = userDoc() ?: return AppError.NotLoggedIn
        doc.set(mapOf(field to value), SetOptions.merge())
            .addOnFailureListener { e ->
                Log.e("UserRepository", "Error al guardar $field en users/{uid}", e)
            }
        return AppError.Ok
    }
}
