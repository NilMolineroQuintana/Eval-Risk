package nil.eval.risk.domain.interfaces

import org.maplibre.spatialk.geojson.Position

interface LocationRepository {
    suspend fun search(query: String): Position?
}