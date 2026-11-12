package nil.eval.risk

import nil.eval.risk.domain.buildSnapshot
import nil.eval.risk.domain.distanceMeters
import nil.eval.risk.domain.hasMoved
import nil.eval.risk.domain.model.SafeZone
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
        now: Long = 10_000L,
    ) = buildSnapshot(
        latitude = latitude,
        longitude = 0.6200,
        speed = 1f,
        accuracy = 5f,
        zone = zone,
        previousOutTimestamp = previousOutTimestamp,
        lastMovementAt = lastMovementAt,
        activity = "UNKNOWN",
        batteryLevel = -1,
        now = now,
    )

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
        assertEquals(7_000L, snapshot(insideLat, lastMovementAt = 3_000L, now = 10_000L).idleTime)
        assertEquals(0L, snapshot(insideLat, lastMovementAt = 0L).idleTime)
    }

    @Test
    fun hasMoved_soloSiSuperaElUmbral() {
        val anchor = Pair(41.6176, 0.62)
        assertTrue(hasMoved(null, 41.6176, 0.62))
        assertFalse(hasMoved(anchor, 41.6177, 0.62))
        assertTrue(hasMoved(anchor, 41.6180, 0.62))
    }
}
