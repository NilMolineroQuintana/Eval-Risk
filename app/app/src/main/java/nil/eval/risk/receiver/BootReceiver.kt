package nil.eval.risk.receiver

import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import nil.eval.risk.data.repository.PreferencesManager
import nil.eval.risk.service.TelemetryManager
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BaseReceiver() {

    @Inject lateinit var telemetryManager: TelemetryManager
    @Inject lateinit var preferencesManager: PreferencesManager

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        if (preferencesManager.telemetryEnabled) {
            Log.i("BootReceiver", "onReceive: rearrancando la telemetría (${intent.action})")
            telemetryManager.start()
        }
    }
}
