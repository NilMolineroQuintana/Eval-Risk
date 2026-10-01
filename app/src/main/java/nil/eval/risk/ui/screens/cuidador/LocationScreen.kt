package nil.eval.risk.ui.screens.cuidador

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@Composable
fun LocationScreen(navController: NavHostController) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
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