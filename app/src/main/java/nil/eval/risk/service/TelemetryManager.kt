package nil.eval.risk.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import nil.eval.risk.AppError
import nil.eval.risk.data.repository.PreferencesManager
import nil.eval.risk.receiver.GeofenceReceiver
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val geofencingClient: GeofencingClient,
    private val preferencesManager: PreferencesManager,
) {

    private val TAG = "TelemetryManager"

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val geofencePendingIntent: PendingIntent by lazy {
        PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, GeofenceReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    fun start(): AppError {
        if (!hasAllPermissions()) {
            Log.w(TAG, "start: faltan permisos, no se arranca la telemetría")
            return AppError.Telemetry.PermissionDenied
        }
        if (isRunning.value) return AppError.Ok

        preferencesManager.telemetryEnabled = true
        ContextCompat.startForegroundService(context, Intent(context, TelemetryService::class.java))
        registerGeofence()
        Log.i(TAG, "start: telemetría arrancada")
        return AppError.Ok
    }

    fun setRunning(running: Boolean) {
        _isRunning.value = running
    }

    fun requestImmediateSnapshot() {
        if (!preferencesManager.telemetryEnabled || !hasAllPermissions()) return
        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, TelemetryService::class.java).setAction(TelemetryService.ACTION_REFRESH)
            )
        } catch (e: Exception) {
            Log.e(TAG, "requestImmediateSnapshot: no se ha podido avisar al servicio", e)
        }
    }

    @SuppressLint("MissingPermission")
    fun registerGeofence() {
        val zone = preferencesManager.safeZone
        if (zone == null || !hasAllPermissions()) {
            Log.w(TAG, "registerGeofence: sin zona o sin permisos")
            return
        }

        val geofence = Geofence.Builder()
            .setRequestId(SAFE_ZONE_ID)
            .setCircularRegion(zone.latitude, zone.longitude, zone.radius)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER or GeofencingRequest.INITIAL_TRIGGER_EXIT)
            .addGeofence(geofence)
            .build()

        geofencingClient.addGeofences(request, geofencePendingIntent)
            .addOnSuccessListener { Log.i(TAG, "registerGeofence: geovalla registrada radio=${zone.radius}") }
            .addOnFailureListener { e -> Log.e(TAG, "registerGeofence: error al registrar", e) }
    }

    fun hasLocationPermission() = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)

    fun hasBackgroundLocationPermission() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)

    fun hasNotificationPermission() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                isGranted(Manifest.permission.POST_NOTIFICATIONS)

    fun hasActivityRecognitionPermission() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                isGranted(Manifest.permission.ACTIVITY_RECOGNITION)

    fun hasAllPermissions() =
        hasLocationPermission() && hasBackgroundLocationPermission() &&
                hasNotificationPermission() && hasActivityRecognitionPermission()

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    companion object {
        const val SAFE_ZONE_ID = "safe_zone"
    }
}
