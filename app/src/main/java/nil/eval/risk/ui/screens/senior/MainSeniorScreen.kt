package nil.eval.risk.ui.screens.senior

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@Composable
fun MainSeniorScreen(navController: NavHostController) {
    var connected by remember { mutableStateOf(true) }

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
                modifier = Modifier
                    .size(240.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        connected = !connected
                    }
            )

            Text(
                if (connected) "Estás conectado" else "No estás conectado",
                style = MaterialTheme.typography.headlineSmall,
            )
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
