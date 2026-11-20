package nil.eval.risk.ui.screens.senior

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import nil.eval.risk.ui.viewmodels.TelemetryUiState
import nil.eval.risk.ui.viewmodels.TelemetryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainSeniorScreen(navController: NavHostController, viewModel: TelemetryViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val connected by viewModel.isConnected.collectAsStateWithLifecycle()
    val latest by viewModel.latestSnapshot.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.start()
    }

    LaunchedEffect(uiState) {
        if (uiState is TelemetryUiState.Error) {
            Toast.makeText(context, (uiState as TelemetryUiState.Error).message, Toast.LENGTH_SHORT).show()
            viewModel.resetUiState()
        }
    }

    Box (modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = if (connected) Icons.Filled.CloudQueue else Icons.Filled.CloudOff,
                contentDescription = if (connected) "Conectado" else "Desconectado",
                tint = if (connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(240.dp)
            )

            Text(
                if (connected) "Estás conectado" else "No estás conectado",
                style = MaterialTheme.typography.headlineSmall,
            )

            latest?.let {
                val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                Text(
                    "Última actualización: $time",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        // Zona oculta (esquina superior derecha) para entrar a ajustes con pulsación larga
        Box(
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.TopEnd)
                .background(Color.Black.copy(alpha = 0.05f))
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    onLongClick = {
                        navController.navigate("pin/enter")
                    },
                    onClick = {}
                )
        )
    }
}

@Composable
@Preview(showBackground = true)
fun MainSeniorScreenPreview() {
    MainSeniorScreen(rememberNavController())
}
