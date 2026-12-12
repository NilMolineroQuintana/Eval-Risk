package nil.eval.risk.ui.screens.cuidador

import android.text.format.DateUtils
import android.widget.Toast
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import nil.eval.risk.domain.model.SeniorStatus
import nil.eval.risk.domain.model.UserActivity
import nil.eval.risk.ui.viewmodels.LocationUiState
import nil.eval.risk.ui.viewmodels.LocationViewModel
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Polygon
import org.maplibre.spatialk.geojson.Position
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LocationScreen(navController: NavHostController, vm: LocationViewModel = hiltViewModel()) {
    val mod = Modifier.fillMaxSize()

    val context = LocalContext.current
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is LocationUiState.Error) {
            Toast.makeText(context, (uiState as LocationUiState.Error).message, Toast.LENGTH_SHORT).show()
            vm.resetUiState()
        }
    }

    when (uiState) {
        LocationUiState.Loading -> Box(
            contentAlignment = Alignment.Center,
            modifier = mod
        ) {
            CircularProgressIndicator()
        }
        LocationUiState.NotLinked -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            modifier = mod.padding(24.dp)
        ) {
            Text(
                "Todavía no hay ningún Senior vinculado.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = { navController.navigate("qr/false") }
            ) {
                Text("Vincular")
            }
        }
        else -> Box(
            modifier = mod
        ) {
            SeniorMap(
                status = status,
                modifier = mod
            )
            val last = status
            val boxModifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 16.dp)
            if (last?.latitude != null) {
                val pattern = if (DateUtils.isToday(last.timestamp)) "HH:mm" else "dd/MM HH:mm"
                InfoBox(
                    "${last.gpsAccuracy.roundToInt()} m",
                    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(last.timestamp)),
                    last.batteryLevel,
                    activityLabel(last.activity),
                    modifier = boxModifier
                )
            } else if (last != null) {
                NoDataBox(modifier = boxModifier)
            }
        }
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
fun NoDataBox(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)

    Text(
        "El Senior todavía no ha enviado ninguna ubicación.",
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape)
            .background(MaterialTheme.colorScheme.surface, shape)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    )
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
    radiusMeters: Float = 250f,
    camera: CameraState = rememberCameraState(
        firstPosition = CameraPosition(target = center, zoom = 15.0)
    )
) {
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
fun SeniorMap(status: SeniorStatus?, modifier: Modifier = Modifier) {
    val zone = status?.zone
    val senior = if (status?.latitude != null && status.longitude != null) {
        Position(longitude = status.longitude, latitude = status.latitude)
    } else null
    val center = senior
        ?: zone?.let { Position(longitude = it.longitude, latitude = it.latitude) }
        ?: Position(longitude = 1.2, latitude = 41.6)

    val camera = rememberCameraState(
        firstPosition = CameraPosition(target = center, zoom = 15.0)
    )
    LaunchedEffect(center) {
        camera.animateTo(CameraPosition(target = center, zoom = camera.position.zoom))
    }

    val color = MaterialTheme.colorScheme.primary
    val lineWidth = 2.dp
    val lineWidthPx = with(LocalDensity.current) { lineWidth.toPx() }

    MaplibreMap(
        modifier = modifier,
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        cameraState = camera,
        options = MapOptions(
            ornamentOptions = OrnamentOptions(
                isLogoEnabled = false,
                isAttributionEnabled = true
            )
        )
    ) {
        if (zone != null) {
            val zoneData = remember(zone) { GeoJsonData.Features(Polygon(zone.outline())) }
            val zoneSource = rememberGeoJsonSource(zoneData)
            FillLayer(
                id = "safe-zone-fill",
                source = zoneSource,
                color = const(color),
                opacity = const(0.12f)
            )
            LineLayer(
                id = "safe-zone-line",
                source = zoneSource,
                color = const(color),
                width = const(lineWidth),
                dasharray = const(listOf(16f / lineWidthPx, 12f / lineWidthPx))
            )
        }
        if (senior != null) {
            val seniorSource = rememberGeoJsonSource(GeoJsonData.Features(Point(senior)))
            CircleLayer(
                id = "senior-position",
                source = seniorSource,
                color = const(color),
                radius = const(8.dp),
                strokeColor = const(Color.White),
                strokeWidth = const(3.dp)
            )
        }
    }
}

private fun activityLabel(activity: UserActivity): String = when (activity) {
    UserActivity.STILL -> "Quieto"
    UserActivity.WALKING -> "Caminando"
    UserActivity.IN_VEHICLE -> "En vehículo"
    UserActivity.UNKNOWN -> "Desconocida"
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
@Preview
fun NoDataBoxPreview() {
    NoDataBox()
}
