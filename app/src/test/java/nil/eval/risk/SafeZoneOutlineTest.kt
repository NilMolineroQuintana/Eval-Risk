package nil.eval.risk

import nil.eval.risk.domain.distanceMeters
import nil.eval.risk.domain.model.SafeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class SafeZoneOutlineTest {

    private val zone = SafeZone(latitude = 41.6176, longitude = 0.6200, radius = 250f)

    @Test
    fun `todos los puntos del borde estan a la distancia del radio`() {
        for (point in zone.outline()) {
            val distance = distanceMeters(zone.latitude, zone.longitude, point.latitude, point.longitude)
            assertEquals(zone.radius, distance, 1f)
        }
    }

    @Test
    fun `el anillo esta cerrado y tiene los puntos pedidos`() {
        val outline = zone.outline(points = 32)
        assertEquals(33, outline.size)
        assertEquals(outline.first(), outline.last())
    }
}
