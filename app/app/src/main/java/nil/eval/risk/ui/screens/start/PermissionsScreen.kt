package nil.eval.risk.ui.screens.start

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import nil.eval.risk.ui.viewmodels.TelemetryViewModel

@SuppressLint("BatteryLife")
@Composable
fun PermissionsScreen(navController: NavHostController, viewModel: TelemetryViewModel = hiltViewModel()) {
    val context = LocalContext.current

    var refresh by remember { mutableIntStateOf(0) }

    LifecycleResumeEffect(Unit) {
        refresh++
        onPauseOrDispose { }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { refresh++ }
    val singleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { refresh++ }
    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { refresh++ }

    val hasLocation = remember(refresh) { viewModel.hasLocationPermission() }
    val hasBackground = remember(refresh) { viewModel.hasBackgroundLocationPermission() }
    val hasNotifications = remember(refresh) { viewModel.hasNotificationPermission() }
    val hasActivity = remember(refresh) { viewModel.hasActivityRecognitionPermission() }
    val hasAll = remember(refresh) { viewModel.hasAllPermissions() }
    val ignoresBattery = remember(refresh) {
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            "Para avisar a tu cuidador, la app necesita estos permisos",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))

        PermissionStep(
            text = "1. Ubicación",
            granted = hasLocation,
            onClick = {
                locationLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
        )
        PermissionStep(
            text = "2. Ubicación \"Permitir siempre\"",
            granted = hasBackground,
            enabled = hasLocation,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    singleLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }
            }
        )
        PermissionStep(
            text = "3. Notificaciones",
            granted = hasNotifications,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    singleLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )
        PermissionStep(
            text = "4. Actividad física",
            granted = hasActivity,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    singleLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                }
            }
        )
        PermissionStep(
            text = "5. Sin límite de batería (recomendado)",
            granted = ignoresBattery,
            onClick = {
                settingsLauncher.launch(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                        .setData(Uri.parse("package:${context.packageName}"))
                )
            }
        )

        Spacer(Modifier.height(8.dp))
        Button(
            shape = RoundedCornerShape(12.dp),
            enabled = hasAll,
            onClick = {
                navController.navigate("mainsenior") { popUpTo(0) }
            },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(52.dp)
        ) {
            Text("Continuar")
        }
    }
}

@Composable
fun PermissionStep(
    text: String,
    granted: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    FilledTonalButton(
        shape = RoundedCornerShape(12.dp),
        enabled = enabled && !granted,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(text, modifier = Modifier.weight(1f))
        if (granted) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Concedido")
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PermissionStepPreview() {
    Column {
        PermissionStep("1. Ubicación", granted = true, onClick = {})
        PermissionStep("2. Ubicación \"Permitir siempre\"", granted = false, onClick = {})
    }
}

@Composable
@Preview(showBackground = true)
fun PermissionsScreenPreview() {
    PermissionsScreen(rememberNavController())
}
