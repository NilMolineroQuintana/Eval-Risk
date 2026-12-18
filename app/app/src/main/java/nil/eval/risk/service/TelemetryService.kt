package nil.eval.risk.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.BatteryManager
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import nil.eval.risk.data.repository.PreferencesManager
import nil.eval.risk.domain.buildAlert
import nil.eval.risk.domain.buildSnapshot
import nil.eval.risk.domain.hasMoved
import nil.eval.risk.domain.interfaces.ActivityRepository
import nil.eval.risk.domain.interfaces.AlertRepository
import nil.eval.risk.domain.interfaces.TelemetryRepository
import nil.eval.risk.domain.interfaces.UserRepository
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.SnapshotTrigger
import javax.inject.Inject

@AndroidEntryPoint
class TelemetryService : LifecycleService() {

    @Inject lateinit var locationClient: FusedLocationProviderClient
    @Inject lateinit var telemetryManager: TelemetryManager
    @Inject lateinit var telemetryRepository: TelemetryRepository
    @Inject lateinit var preferencesManager: PreferencesManager
    @Inject lateinit var activityRepository: ActivityRepository
    @Inject lateinit var userRepository: UserRepository
    @Inject lateinit var alertRepository: AlertRepository

    private val TAG = "TelemetryService"

    private var lastLocationTime = -1L

    private var startPending = false

    @SuppressLint("HardwareIds")
    private fun deviceId(): String =
        Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID).orEmpty()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { location ->
                lifecycleScope.launch { onLocation(location, SnapshotTrigger.PERIODIC) }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                buildNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } catch (e: Exception) {
            Log.w(TAG, "onStartCommand: no se puede pasar a primer plano, se para el servicio", e)
            stopSelf()
            return START_NOT_STICKY
        }

        if (!telemetryManager.hasLocationPermission()) {
            Log.w(TAG, "onStartCommand: sin permiso de ubicación, se para el servicio")
            stopSelf()
            return START_NOT_STICKY
        }

        if (!telemetryManager.isRunning.value) {
            startLocationUpdates()
        } else if (intent?.action == ACTION_REFRESH) {
            requestCurrentLocation(SnapshotTrigger.GEOFENCE)
        }
        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Telemetría", NotificationManager.IMPORTANCE_LOW)
        )
    }

    override fun onDestroy() {
        locationClient.removeLocationUpdates(locationCallback)
        activityRepository.stop()
        telemetryManager.setRunning(false)
        Log.i(TAG, "onDestroy: servicio parado")
        super.onDestroy()
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, LOCATION_INTERVAL_MS)
            .setMinUpdateIntervalMillis(LOCATION_INTERVAL_MS)
            .build()
        startPending = true
        locationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
        requestCurrentLocation(SnapshotTrigger.PERIODIC)
        activityRepository.start()
        telemetryManager.setRunning(true)
        Log.i(TAG, "startLocationUpdates: pidiendo ubicación cada ${LOCATION_INTERVAL_MS / 1000} s")
    }

    @SuppressLint("MissingPermission")
    private fun requestCurrentLocation(trigger: SnapshotTrigger) {
        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                location?.let { lifecycleScope.launch { onLocation(it, trigger) } }
            }
    }

    private suspend fun onLocation(location: Location, source: SnapshotTrigger) {
        if (location.time == lastLocationTime) {
            return
        }
        lastLocationTime = location.time

        val trigger = if (startPending) SnapshotTrigger.START else source
        startPending = false

        val now = System.currentTimeMillis()

        if (preferencesManager.safeZone == null && location.accuracy <= SafeZone.MIN_RADIUS) {
            userRepository.saveSafeZone(SafeZone(location.latitude, location.longitude, SafeZone.DEFAULT_RADIUS))
            telemetryManager.registerGeofence()
            Log.i(TAG, "onLocation: zona segura creada en la ubicación actual")
        }

        if (hasMoved(preferencesManager.movementAnchor, location.latitude, location.longitude)) {
            preferencesManager.movementAnchor = Pair(location.latitude, location.longitude)
            preferencesManager.lastMovementAt = now
        }

        val battery = getSystemService(BatteryManager::class.java)
        val snapshot = buildSnapshot(
            latitude = location.latitude,
            longitude = location.longitude,
            speed = if (location.hasSpeed()) location.speed else -1f,
            accuracy = location.accuracy,
            zone = preferencesManager.safeZone,
            previousOutTimestamp = preferencesManager.outTimestamp,
            lastMovementAt = preferencesManager.lastMovementAt,
            lastActivity = activityRepository.lastActivity.value,
            batteryLevel = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                .takeIf { it in 0..100 } ?: -1,
            charging = battery.isCharging,
            deviceId = deviceId(),
            trigger = trigger,
            now = now,
        )

        if (snapshot.outTimestamp != preferencesManager.outTimestamp) {
            preferencesManager.outTimestamp = snapshot.outTimestamp
        }
        val previous = telemetryRepository.observeLatest().first()
        telemetryRepository.save(snapshot)

        buildAlert(previous, snapshot)?.let { alertRepository.savePending(it) }
        alertRepository.sendPending()
    }

    private fun buildNotification(): Notification {
        val reshowIntent = PendingIntent.getService(
            this,
            0,
            Intent(this, TelemetryService::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("EvalRisk activo")
            .setContentText("Compartiendo tu ubicación con tu cuidador")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .setDeleteIntent(reshowIntent)
            .build()
    }

    companion object {
        const val ACTION_REFRESH = "nil.eval.risk.action.REFRESH"
        const val LOCATION_INTERVAL_MS = 5 * 60_000L
        private const val CHANNEL_ID = "telemetry"
        private const val NOTIFICATION_ID = 1
    }
}
