package nil.eval.risk.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nil.eval.risk.domain.interfaces.LocationRepository
import org.json.JSONArray
import org.maplibre.spatialk.geojson.Position
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class LocationRepositoryImpl: LocationRepository {

    override suspend fun search(query: String): Position? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val q = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://nominatim.openstreetmap.org/search?q=$q&format=json&limit=1")
            conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "EvalRisk/1.0 nmq2@alumnes.udl.cat")
                connectTimeout = 8000
                readTimeout = 8000
            }
            val arr = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
            if (arr.length() == 0) return@withContext null
            val o = arr.getJSONObject(0)
            Position(
                longitude = o.getDouble("lon"),
                latitude = o.getDouble("lat"),
            )
        } catch (e: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

}