package nil.eval.risk.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import nil.eval.risk.MainActivity
import nil.eval.risk.data.repository.PreferencesManager
import nil.eval.risk.domain.interfaces.AlertRepository
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.SeniorAlert
import nil.eval.risk.domain.model.UserConfig
import javax.inject.Inject

@AndroidEntryPoint
class AlertMessagingService : FirebaseMessagingService() {

    @Inject lateinit var alertRepository: AlertRepository
    @Inject lateinit var userRepository: UserRepository
    @Inject lateinit var preferencesManager: PreferencesManager

    private val TAG = "AlertMessagingService"

    override fun onRegistered(installationId: String) {
        Log.d(TAG, "onRegistered: FID nuevo")
        if (preferencesManager.mode != UserConfig.MODE_CUIDADOR) return
        runBlocking { userRepository.saveFcmFid(installationId) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        if (preferencesManager.mode != UserConfig.MODE_CUIDADOR) {
            Log.w(TAG, "onMessageReceived: este móvil no tiene sesión de Cuidador, se ignora")
            return
        }

        val alert = message.data.toSeniorAlert()
        if (alert == null) {
            Log.w(TAG, "onMessageReceived: mensaje sin los campos de una alerta, se ignora")
            return
        }

        val receivedAt = System.currentTimeMillis()
        val sentAt = message.data["sentAt"]?.toLongOrNull() ?: 0L
        Log.i(TAG, "onMessageReceived: alerta id=${alert.id} latencia=${receivedAt - alert.detectedAt} ms (servidor→móvil ${receivedAt - sentAt} ms)")

        if (runBlocking { alertRepository.saveReceived(alert) }) {
            showNotification(alert)
        } else {
            Log.d(TAG, "onMessageReceived: alerta id=${alert.id} repetida, se ignora")
        }
    }

    private fun Map<String, String>.toSeniorAlert(): SeniorAlert? {
        return SeniorAlert(
            id = this["id"] ?: return null,
            title = this["title"] ?: return null,
            description = this["description"] ?: return null,
            riskLevel = this["riskLevel"] ?: return null,
            method = this["method"] ?: return null,
            detectedAt = this["detectedAt"]?.toLongOrNull() ?: return null,
        )
    }

    private fun showNotification(alert: SeniorAlert) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Alertas", NotificationManager.IMPORTANCE_HIGH)
        )

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(alert.title)
            .setContentText(alert.description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alert.description))
            .setWhen(alert.detectedAt)
            .setShowWhen(true)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(alert.id.hashCode(), notification)
    }

    companion object {
        private const val CHANNEL_ID = "alerts"
    }
}
