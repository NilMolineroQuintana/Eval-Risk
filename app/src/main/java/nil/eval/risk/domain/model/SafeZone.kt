package nil.eval.risk.domain.model

import org.maplibre.spatialk.geojson.Position
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class SafeZone(
    val latitude: Double,
    val longitude: Double,
    val radius: Float,
) {
    fun outline(points: Int = 64): List<Position> {
        val lat = Math.toRadians(latitude)
        val lon = Math.toRadians(longitude)
        val angular = radius / EARTH_RADIUS_METERS

        val ring = (0 until points).map { i ->
            val bearing = 2 * Math.PI * i / points
            val lat2 = asin(sin(lat) * cos(angular) + cos(lat) * sin(angular) * cos(bearing))
            val lon2 = lon + atan2(
                sin(bearing) * sin(angular) * cos(lat),
                cos(angular) - sin(lat) * sin(lat2)
            )
            Position(longitude = Math.toDegrees(lon2), latitude = Math.toDegrees(lat2))
        }
        return ring + listOf(ring.first())
    }

    companion object {
        const val MIN_RADIUS = 50f
        const val MAX_RADIUS = 1000f
        const val DEFAULT_RADIUS = 250f
        private const val EARTH_RADIUS_METERS = 6_371_000.0
    }
}
