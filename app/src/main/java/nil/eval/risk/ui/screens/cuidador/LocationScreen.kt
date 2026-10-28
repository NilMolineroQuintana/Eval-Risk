package nil.eval.risk.ui.screens.cuidador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun LocationScreen(navController: NavHostController) {
    val mod = Modifier.fillMaxSize()

    val center = Position(longitude = 1.2, latitude = 41.6)

    Box(
        modifier = mod
    ) {
        GeofenceMap(
            center = center,
            radiusMeters = 250f,
            modifier = mod
        )
        InfoBox(
            "1m",
            "12:00",
            100,
            "Caminando",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        )
    }
}

@Composable
fun InfoBox(accuracy: String, lastSeen: String, remainingBattery: Int, activity: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape)
            .background(MaterialTheme.colorScheme.surface, shape)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        InfoRow("Precisión del GPS", accuracy)
        InfoRow("Última vez visto", lastSeen)
        InfoRow("Batería restante", "$remainingBattery%")
        InfoRow("Actividad actual", activity)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    val textStyle = MaterialTheme.typography.bodyLarge

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            label,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = textStyle,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun GeofenceMap(
    center: Position,
    modifier: Modifier = Modifier,
    radiusMeters: Float = 250f
) {
    val camera = rememberCameraState(
        firstPosition = CameraPosition(target = center, zoom = 15.0)
    )

    // Escala real del mapa (la misma que usa la barra de escala), así el círculo coincide con los metros
    val metersPerDp = camera.metersPerDpAtTarget
    val radiusDp = if (metersPerDp > 0.0) (radiusMeters / metersPerDp).dp else 0.dp

    Box(modifier.clipToBounds()) {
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
        // TODO: sustituir por una CircleLayer de MapLibre cuando la geovalla venga de Firebase
        GeofenceOverlay(
            radius = radiusDp,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun GeofenceOverlay(radius: Dp, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .requiredSize(radius * 2)
            .drawBehind {
                drawCircle(color = color.copy(alpha = 0.12f))
                drawCircle(
                    color = color,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                    )
                )
            }
    ) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Zona segura",
            tint = color,
            modifier = Modifier.size(40.dp)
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
