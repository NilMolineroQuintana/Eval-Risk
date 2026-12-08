package nil.eval.risk

import com.google.android.gms.location.DetectedActivity
import nil.eval.risk.data.entity.toDomain
import nil.eval.risk.data.entity.toEntity
import nil.eval.risk.domain.ACTIVITY_MAX_AGE_MS
import nil.eval.risk.domain.buildSnapshot
import nil.eval.risk.domain.currentActivity
import nil.eval.risk.domain.distanceMeters
import nil.eval.risk.domain.freshActivityOrNull
import nil.eval.risk.domain.hasMoved
import nil.eval.risk.domain.model.ActivitySample
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.SnapshotTrigger
import nil.eval.risk.domain.model.UserActivity
import nil.eval.risk.receiver.toUserActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapshotBuilderTest {

    private val zone = SafeZone(latitude = 41.6176, longitude = 0.6200, radius = 200f)

    private val insideLat = 41.6186
    private val outsideLat = 41.6206

    private fun snapshot(
        latitude: Double,
        zone: SafeZone? = this.zone,
        previousOutTimestamp: Long = 0L,
        lastMovementAt: Long = 0L,
        lastActivity: ActivitySample? = null,
        charging: Boolean = false,
        trigger: SnapshotTrigger = SnapshotTrigger.PERIODIC,
        now: Long = 10_000L,
    ) = buildSnapshot(
        latitude = latitude,
        longitude = 0.6200,
        speed = 1f,
        accuracy = 5f,
        zone = zone,
        previousOutTimestamp = previousOutTimestamp,
        lastMovementAt = lastMovementAt,
        lastActivity = lastActivity,
        batteryLevel = -1,
        charging = charging,
        deviceId = "device-1",
        trigger = trigger,
        now = now,
    )

    @Test
    fun guardaElDispositivoYElMotivo() {
        val s = snapshot(insideLat, trigger = SnapshotTrigger.GEOFENCE)
        assertEquals("device-1", s.deviceId)
        assertEquals(SnapshotTrigger.GEOFENCE, s.trigger)
    }

    @Test
    fun room_idaYVueltaConservaTodosLosCampos() {
        val s = snapshot(
            insideLat,
            lastActivity = ActivitySample(UserActivity.WALKING, confidence = 80, timestamp = 9_000L),
            trigger = SnapshotTrigger.START,
        )
        assertEquals(s, s.toEntity().toDomain())
    }

    @Test
    fun guardaLaZonaUsadaYSiCarga() {
        val s = snapshot(insideLat, charging = true)
        assertEquals(zone.latitude, s.zoneLatitude, 0.0)
        assertEquals(zone.longitude, s.zoneLongitude, 0.0)
        assertEquals(zone.radius, s.zoneRadius)
        assertTrue(s.charging)
    }

    @Test
    fun sinZona_radioMenosUno() {
        assertEquals(-1f, snapshot(insideLat, zone = null).zoneRadius)
    }

    @Test
    fun sinActividad_confianzaYAntiguedadMenosUno() {
        val s = snapshot(insideLat)
        assertEquals(UserActivity.UNKNOWN, s.activity)
        assertEquals(-1, s.activityConfidence)
        assertEquals(-1L, s.activityAgeMs)
    }

    @Test
    fun stillAntiguo_seGuardaConSuAntiguedadParaDetectarlo() {
        val last = ActivitySample(UserActivity.STILL, confidence = 70, timestamp = 1_000L)
        val s = snapshot(insideLat, lastActivity = last, now = 1_000L + 10 * ACTIVITY_MAX_AGE_MS)
        assertEquals(UserActivity.STILL, s.activity)
        assertEquals(70, s.activityConfidence)
        assertEquals(10 * ACTIVITY_MAX_AGE_MS, s.activityAgeMs)
    }

    @Test
    fun distanceMeters_unaMilesimaDeGradoSonUnos111Metros() {
        val d = distanceMeters(41.6176, 0.62, 41.6186, 0.62)
        assertEquals(111f, d, 1f)
    }

    @Test
    fun dentroDeLaZona_outTimestampEsCero() {
        val s = snapshot(insideLat, previousOutTimestamp = 5_000L)
        assertTrue(s.insideZone)
        assertEquals(0L, s.outTimestamp)
    }

    @Test
    fun alSalirDeLaZona_outTimestampEsAhora() {
        val s = snapshot(outsideLat, now = 10_000L)
        assertFalse(s.insideZone)
        assertEquals(10_000L, s.outTimestamp)
        assertEquals(333f, s.distance, 2f)
    }

    @Test
    fun siSigueFuera_seMantieneElMomentoDeSalida() {
        val s = snapshot(outsideLat, previousOutTimestamp = 4_000L, now = 10_000L)
        assertEquals(4_000L, s.outTimestamp)
    }

    @Test
    fun sinZona_seConsideraDentroYDistanciaMenosUno() {
        val s = snapshot(outsideLat, zone = null)
        assertTrue(s.insideZone)
        assertEquals(-1f, s.distance)
        assertEquals(0L, s.outTimestamp)
    }

    @Test
    fun idleTime_esElTiempoDesdeElUltimoMovimiento() {
        assertEquals(7_000L, snapshot(insideLat, lastMovementAt = 3_000L, now = 10_000L).idleTimeMs)
        assertEquals(0L, snapshot(insideLat, lastMovementAt = 0L).idleTimeMs)
    }

    @Test
    fun hasMoved_soloSiSuperaElUmbral() {
        val anchor = Pair(41.6176, 0.62)
        assertTrue(hasMoved(null, 41.6176, 0.62))
        assertFalse(hasMoved(anchor, 41.6177, 0.62))
        assertTrue(hasMoved(anchor, 41.6180, 0.62))
    }

    @Test
    fun currentActivity_sinDatosEsUnknown() {
        assertEquals(UserActivity.UNKNOWN, currentActivity(null, now = 10_000L))
    }

    @Test
    fun currentActivity_recienteSeMantiene() {
        val last = ActivitySample(UserActivity.WALKING, confidence = 80, timestamp = 10_000L)
        assertEquals(UserActivity.WALKING, currentActivity(last, now = 10_000L + ACTIVITY_MAX_AGE_MS))
    }

    @Test
    fun currentActivity_antiguaEsUnknown() {
        val last = ActivitySample(UserActivity.WALKING, confidence = 100, timestamp = 10_000L)
        assertEquals(UserActivity.UNKNOWN, currentActivity(last, now = 10_001L + ACTIVITY_MAX_AGE_MS))
    }

    @Test
    fun currentActivity_stillNoCaduca() {
        val last = ActivitySample(UserActivity.STILL, confidence = 100, timestamp = 10_000L)
        assertEquals(UserActivity.STILL, currentActivity(last, now = 10_000L + 10 * ACTIVITY_MAX_AGE_MS))
    }

    @Test
    fun freshActivityOrNull_descartaStillDeOtraSesion() {
        val last = ActivitySample(UserActivity.STILL, confidence = 100, timestamp = 10_000L)
        assertEquals(null, freshActivityOrNull(last, now = 10_000L + ACTIVITY_MAX_AGE_MS + 1))
    }

    @Test
    fun freshActivityOrNull_mantieneMuestraReciente() {
        val last = ActivitySample(UserActivity.STILL, confidence = 100, timestamp = 10_000L)
        assertEquals(last, freshActivityOrNull(last, now = 10_000L + ACTIVITY_MAX_AGE_MS))
    }

    @Test
    fun freshActivityOrNull_sinMuestraDevuelveNull() {
        assertEquals(null, freshActivityOrNull(null, now = 10_000L))
    }

    @Test
    fun toUserActivity_mapeaLosTiposDeGoogle() {
        assertEquals(UserActivity.WALKING, toUserActivity(DetectedActivity.WALKING))
        assertEquals(UserActivity.WALKING, toUserActivity(DetectedActivity.ON_FOOT))
        assertEquals(UserActivity.WALKING, toUserActivity(DetectedActivity.RUNNING))
        assertEquals(UserActivity.IN_VEHICLE, toUserActivity(DetectedActivity.IN_VEHICLE))
        assertEquals(UserActivity.IN_VEHICLE, toUserActivity(DetectedActivity.ON_BICYCLE))
        assertEquals(UserActivity.STILL, toUserActivity(DetectedActivity.STILL))
        assertEquals(UserActivity.UNKNOWN, toUserActivity(DetectedActivity.TILTING))
        assertEquals(UserActivity.UNKNOWN, toUserActivity(DetectedActivity.UNKNOWN))
    }
}
