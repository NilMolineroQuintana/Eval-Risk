package nil.eval.risk.ui.screens.start

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Elderly
import androidx.compose.material.icons.filled.Man
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@Composable
fun ModeScreen(navController: NavHostController) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .offset(y = (-24).dp)
    ) {
        Text(
            "¿Quién eres?",
            style = MaterialTheme.typography.headlineMedium
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
        ) {
            ModeButton(ico = Icons.Filled.Elderly, title = "Senior", contentDescription = "Icono de persona mayor", color = MaterialTheme.colorScheme.primaryContainer, onClick = { navController.navigate("qr/true")})
            ModeButton(ico = Icons.Filled.Man, title = "Cuidador", contentDescription = "Icono de cuidador", color = MaterialTheme.colorScheme.secondaryContainer, onClick = { navController.navigate("qr/false")})
        }
    }
}

@Composable
fun ModeButton(ico: ImageVector, title: String, contentDescription: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(color)
                .clickable(true) { onClick() }
        ) {
            Icon(
                imageVector = ico,
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp)
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun ModeScreenPreview() {
    ModeScreen(rememberNavController())
}
