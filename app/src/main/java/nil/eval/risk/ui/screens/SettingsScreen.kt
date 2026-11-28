package nil.eval.risk.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.ui.screens.cuidador.GeofenceMap
import nil.eval.risk.ui.viewmodels.GeofenceUiState
import nil.eval.risk.ui.viewmodels.GeofenceViewModel
import nil.eval.risk.ui.viewmodels.UserUiState
import nil.eval.risk.ui.viewmodels.UserViewModel
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.spatialk.geojson.Position
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(navController: NavController) {
    val shape = RoundedCornerShape(12.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        FilledTonalButton(
            shape = shape,
            onClick = {
                navController.navigate("pin/change")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Cambiar PIN")
        }
        FilledTonalButton(
            shape = shape,
            onClick = {
                navController.navigate("geofence")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Cambiar geovalla")
        }
    }
}

@Composable
fun PinScreen(navController: NavHostController, mode: String, viewModel: UserViewModel = hiltViewModel()) {
    var pin by remember { mutableStateOf("") }
    val shape = RoundedCornerShape(12.dp)

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is UserUiState.Success) {
            viewModel.resetUiState()

            val dest = when (mode) {
                "establish" -> "permissions"
                "enter" -> "settings"
                else -> null
            }

            if (dest != null) {
                navController.navigate(dest) {
                    if (mode == "establish") {
                        popUpTo(0)
                    } else {
                        popUpTo("pin/{mode}") { inclusive = true }
                    }
                }
            } else {
                Toast.makeText(context, "PIN cambiado", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        } else if (uiState is UserUiState.Error) {
            val message = (uiState as UserUiState.Error).message
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.resetUiState()
        }
    }

    val buttonText = when (mode) {
        "establish" -> "Establecer"
        "enter" -> "Entrar"
        else -> "Cambiar"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        OutlinedTextField(
            value = pin,
            singleLine = true,
            shape = shape,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            onValueChange = { pin = it },
            label = { Text("PIN") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            shape = shape,
            onClick = {
                if (mode == "enter") {
                    viewModel.checkPin(pin)
                } else {
                    viewModel.savePin(pin)
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(52.dp)
        ) {
            Text(buttonText)
        }
    }
}

@Composable
fun GeoFenceScreen(
    navController: NavHostController,
    vm: GeofenceViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val zone by vm.zone.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var radius by remember { mutableFloatStateOf(SafeZone.DEFAULT_RADIUS) }
    var center by remember { mutableStateOf(Position(longitude = 1.2, latitude = 41.6)) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val camera = rememberCameraState(
        firstPosition = CameraPosition(target = center, zoom = 15.0)
    )

    LaunchedEffect(zone) {
        zone?.let {
            center = Position(longitude = it.longitude, latitude = it.latitude)
            radius = it.radius
            camera.animateTo(CameraPosition(target = center, zoom = 15.0))
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is GeofenceUiState.Success -> {
                center = state.position
                camera.animateTo(CameraPosition(target = state.position, zoom = 15.0))
                vm.resetUiState()
            }
            is GeofenceUiState.Saved -> {
                Toast.makeText(context, "Geovalla guardada", Toast.LENGTH_SHORT).show()
                vm.resetUiState()
                navController.popBackStack()
            }
            is GeofenceUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                vm.resetUiState()
            }
            else -> Unit
        }
    }

    Box(Modifier.fillMaxSize()) {
        GeofenceMap(
            center = center,
            radiusMeters = radius,
            camera = camera,
            modifier = Modifier.fillMaxSize()
        )
        SearchPanel(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .imePadding(),
            query = query,
            onQueryChange = { query = it },
            onSearch = {
                focusManager.clearFocus()
                vm.search(query)
            },
            radiusMeters = radius,
            onRadiusChange = { radius = it },
            onSave = { vm.saveZone(camera.position.target, radius) },
        )
    }
}

@Composable
fun SearchPanel(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    radiusMeters: Float,
    onRadiusChange: (Float) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    radiusRange: ClosedFloatingPointRange<Float> = SafeZone.MIN_RADIUS..SafeZone.MAX_RADIUS,
) {
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(50),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = TextAlign.Center,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                leadingIcon = {
                    IconButton(onClick = onSearch) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                        )
                    }
                },
                placeholder = {
                    Text(
                        text = "Busca",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Slider(
                    value = radiusMeters,
                    onValueChange = onRadiusChange,
                    valueRange = radiusRange,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${radiusMeters.roundToInt()} metros",
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = onSave,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(48.dp)
            ) {
                Text(
                    text = "Guardar",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun SettingsScreenPreview() {
    SettingsScreen(rememberNavController())
}

@Composable
@Preview(showBackground = true)
fun PinChangePreview() {
    PinScreen(rememberNavController(), mode = "establish")
}

@Preview(showBackground = true)
@Composable
private fun SearchPanelPreview() {
    var query by remember { mutableStateOf("") }
    var radius by remember { mutableFloatStateOf(SafeZone.DEFAULT_RADIUS) }

    MaterialTheme {
        SearchPanel(
            query = query,
            onQueryChange = { query = it },
            onSearch = { },
            radiusMeters = radius,
            onRadiusChange = { radius = it },
            onSave = { },
        )
    }
}