package nil.eval.risk.receiver

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import dagger.hilt.android.AndroidEntryPoint
import nil.eval.risk.data.repository.PreferencesManager
import nil.eval.risk.service.TelemetryManager
import javax.inject.Inject

@AndroidEntryPoint
class GeofenceReceiver : BaseReceiver() {

    @Inject lateinit var preferencesManager: PreferencesManager
    @Inject lateinit var telemetryManager: TelemetryManager

    private val TAG = "GeofenceReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) {
            Log.e(TAG, "onReceive: error de geovalla código=${event.errorCode}")
            return
        }

        val time = event.triggeringLocation?.time ?: System.currentTimeMillis()
        when (event.geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_EXIT -> {
                if (preferencesManager.outTimestamp == 0L) preferencesManager.outTimestamp = time
                Log.i(TAG, "onReceive: SALIDA de la zona segura")
            }
            Geofence.GEOFENCE_TRANSITION_ENTER -> {
                preferencesManager.outTimestamp = 0L
                Log.i(TAG, "onReceive: ENTRADA en la zona segura")
            }
            else -> return
        }

        telemetryManager.requestImmediateSnapshot()
    }
}
