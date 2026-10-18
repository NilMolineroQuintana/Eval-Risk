package nil.eval.risk.ui.screens.cuidador

import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.location.rememberDefaultLocationProvider
import org.maplibre.compose.location.rememberUserLocationState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import android.Manifest
import androidx.compose.material.icons.filled.MyLocation
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.OrnamentOptions

@Composable
fun LocationScreen(navController: NavHostController) {
    val mod = Modifier.fillMaxSize()

    val center = Position(longitude = 1.2, latitude = 41.6)

    Box(
        modifier = mod
    ) {
        GeofenceMap(
            center = center,
            radiusM = 250.0,
            modifier = mod
        )
        InfoBox(
            "1m",
            "12:00",
            100,
            "Caminando",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        )
    }
}

@Composable
fun InfoBox(accuracy: String, lastSeen: String, remainingBattery: Int, activity: String, modifier: Modifier = Modifier) {
    val textStyle = MaterialTheme.typography.titleMedium

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 48.dp)
    ) {
        Column (
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                "Precisión del GPS: ${accuracy}",
                style = textStyle
            )
            Text(
                "Última vez visto: ${lastSeen}",
                style = textStyle
            )
            Text(
                "Batería restante: ${remainingBattery}",
                style = textStyle
            )
            Text(
                "Actividad: ${activity}",
                style = textStyle
            )
        }
    }
}

@Composable
fun GeofenceMap(
    center: Position,
    radiusM: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun granted() = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    var hasPermission by remember { mutableStateOf(granted()) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasPermission = granted() }

    val camera = rememberCameraState(
        firstPosition = CameraPosition(target = center, zoom = 15.0)
    )
    val locationState =
        if (hasPermission) rememberUserLocationState(rememberDefaultLocationProvider()) else null

    Box(modifier) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
            cameraState = camera,
            options = MapOptions(
                ornamentOptions = OrnamentOptions(
                    isLogoEnabled = false,
                    isAttributionEnabled = true
                )
            )
        )
    }
}

@Composable
@Preview
fun InfoBoxPreview() {
    InfoBox(
        "1m",
        "12:00",
        100,
        "Caminando"
    )
}

@Composable
@Preview(showBackground = true)
fun LocationScreenPreview() {
    LocationScreen(rememberNavController())
}