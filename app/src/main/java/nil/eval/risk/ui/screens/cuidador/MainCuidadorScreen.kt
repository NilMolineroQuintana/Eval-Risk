package nil.eval.risk.ui.screens.cuidador

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

data class Alert(
    val title: String,
    val description: String,
    val time: String
)

@Composable
fun MainCuidadorScreen(navController: NavHostController) {
    val mockData = listOf(
        Alert("Prueba", "Lorem ipsum dolor sit amet consectetur adipiscing elit class felis faucibus duis est, aptent proin lobortis risus imperdiet curabitur dui convallis bibendum cubilia.", "XX:XX"),
        Alert("Emergencia", "Esto es una prueba de emergencia", "20:00"),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            for (alert in mockData) {
                AlertTab(alert)
            }
        }
        Button(
            onClick = { /*TODO*/ }
        ) {
            Text("Limpiar")
        }
    }
}

@Composable
fun AlertTab(alert: Alert) {
    var expanded by remember { mutableStateOf(false) }
    var canExpand by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(10.dp)
            .animateContentSize()
            .clickable(enabled = canExpand) {
                expanded = !expanded
            }
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                alert.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = alert.description,
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                onTextLayout = { textLayoutResult ->
                    if (!expanded) {
                        canExpand = textLayoutResult.hasVisualOverflow
                    }
                }
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(alert.time)
            if (canExpand) {
                Icon(
                    imageVector = if (!expanded) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                    contentDescription = if (!expanded) "Expandir" else "Contraer"
                )
            }
        }
    }
}

@Composable
@Preview
fun AlertTabPreview() {
    AlertTab(Alert("Prueba", "Lorem ipsum dolor sit amet consectetur adipiscing elit class felis faucibus duis est, aptent proin lobortis risus imperdiet curabitur dui convallis bibendum cubilia.", "XX:XX"))
}

@Composable
@Preview(showBackground = true)
fun MainCuidadorScreenPreview() {
    MainCuidadorScreen(rememberNavController())
}