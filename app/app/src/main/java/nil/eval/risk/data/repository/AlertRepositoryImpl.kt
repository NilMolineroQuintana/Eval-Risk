package nil.eval.risk.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import nil.eval.risk.data.dao.AlertDao
import nil.eval.risk.data.entity.toDomain
import nil.eval.risk.data.entity.toEntity
import nil.eval.risk.domain.interfaces.AlertRepository
import nil.eval.risk.domain.model.SeniorAlert
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

class AlertRepositoryImpl @Inject constructor(
    private val dao: AlertDao,
    private val firebaseAuth: FirebaseAuth,
) : AlertRepository {

    private val TAG = "AlertRepository"

    private val sendMutex = Mutex()

    override suspend fun savePending(alert: SeniorAlert) {
        dao.insert(alert.toEntity(sent = false))
        Log.i(TAG, "savePending: alerta id=${alert.id} '${alert.title}'")
    }

    override suspend fun sendPending() = sendMutex.withLock {
        val since = System.currentTimeMillis() - MAX_ALERT_AGE_MS
        for (alert in dao.getPending(since)) {
            when (val code = post(alert.toDomain())) {
                HttpURLConnection.HTTP_OK -> {
                    dao.markSent(alert.id)
                    Log.i(TAG, "sendPending: alerta id=${alert.id} enviada")
                }
                HTTP_UNPROCESSABLE -> {
                    dao.delete(alert.id)
                    Log.e(TAG, "sendPending: el servidor rechaza la alerta id=${alert.id}, se descarta")
                }
                else -> {
                    Log.w(TAG, "sendPending: alerta id=${alert.id} sin enviar (código $code), se reintentará")
                    return@withLock
                }
            }
        }
    }

    override suspend fun saveReceived(alert: SeniorAlert): Boolean =
        dao.insert(alert.toEntity(sent = true)) != -1L

    override fun observeAlerts(): Flow<List<SeniorAlert>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun clear() {
        dao.deleteAll()
    }

    private suspend fun post(alert: SeniorAlert): Int {
        val user = firebaseAuth.currentUser ?: return NO_RESPONSE
        return try {
            val code = postWithToken(alert, user.getIdToken(false).await().token)
            if (code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                postWithToken(alert, user.getIdToken(true).await().token)
            } else code
        } catch (e: Exception) {
            Log.w(TAG, "post: no se ha podido obtener el token", e)
            NO_RESPONSE
        }
    }

    private suspend fun postWithToken(alert: SeniorAlert, token: String?): Int = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val body = JSONObject()
                .put("id", alert.id)
                .put("title", alert.title)
                .put("description", alert.description)
                .put("riskLevel", alert.riskLevel)
                .put("method", alert.method)
                .put("detectedAt", alert.detectedAt)
                .toString()

            conn = (URL("$SERVER_URL/alerts").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $token")
            }
            conn.outputStream.use { it.write(body.toByteArray()) }
            conn.responseCode
        } catch (e: Exception) {
            Log.w(TAG, "postWithToken: sin conexión con el servidor", e)
            NO_RESPONSE
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        private const val SERVER_URL = "https://evalrisk.servernil.duckdns.org"
        private const val TIMEOUT_MS = 10_000
        private const val MAX_ALERT_AGE_MS = 24 * 60 * 60_000L
        private const val HTTP_UNPROCESSABLE = 422
        private const val NO_RESPONSE = -1
    }
}
