package nil.eval.risk.data.repository

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.ActivityRecognitionClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import nil.eval.risk.domain.freshActivityOrNull
import nil.eval.risk.domain.interfaces.ActivityRepository
import nil.eval.risk.domain.model.ActivitySample
import nil.eval.risk.receiver.ActivityRecognitionReceiver

class ActivityRepositoryImpl(
    private val context: Context,
    private val activityClient: ActivityRecognitionClient,
    private val preferencesManager: PreferencesManager,
) : ActivityRepository {

    private val TAG = "ActivityRepository"

    private val _lastActivity = MutableStateFlow(preferencesManager.lastActivity)
    override val lastActivity: StateFlow<ActivitySample?> = _lastActivity.asStateFlow()

    private val activityPendingIntent: PendingIntent by lazy {
        PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, ActivityRecognitionReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    override fun start() {
        _lastActivity.value = freshActivityOrNull(_lastActivity.value, System.currentTimeMillis())
        try {
            activityClient.requestActivityUpdates(ACTIVITY_DETECTION_INTERVAL_MS, activityPendingIntent)
                .addOnSuccessListener {
                    Log.i(TAG, "start: requestActivityUpdates OK cada ${ACTIVITY_DETECTION_INTERVAL_MS / 1000} s")
                }
                .addOnFailureListener { e -> Log.e(TAG, "start: error al pedir actualizaciones", e) }
        } catch (e: SecurityException) {
            Log.w(TAG, "start: sin permiso de reconocimiento de actividad", e)
        }
    }

    @SuppressLint("MissingPermission")
    override fun stop() {
        try {
            activityClient.removeActivityUpdates(activityPendingIntent)
            Log.i(TAG, "stop: actualizaciones de actividad paradas")
        } catch (e: SecurityException) {
            Log.w(TAG, "stop: sin permiso de reconocimiento de actividad", e)
        }
    }

    override fun update(sample: ActivitySample) {
        _lastActivity.value = sample
        preferencesManager.lastActivity = sample
    }

    companion object {
        // Intervalo de detección: afecta al consumo de batería (métrica del TFG)
        const val ACTIVITY_DETECTION_INTERVAL_MS = 60_000L
    }
}
