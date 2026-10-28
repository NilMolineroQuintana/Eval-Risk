package nil.eval.risk.ui.screens.cuidador

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
fun AlertScreen(navController: NavHostController) {
    val mockData = listOf(
        Alert("Prueba", "Lorem ipsum dolor sit amet consectetur adipiscing elit class felis faucibus duis est, aptent proin lobortis risus imperdiet curabitur dui convallis bibendum cubilia.", "XX:XX"),
        Alert("Emergencia", "Esto es una prueba de emergencia", "20:00"),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            for (alert in mockData) {
                AlertTab(alert)
            }
        }
        OutlinedButton(
            shape = RoundedCornerShape(12.dp),
            onClick = { /*TODO*/ },
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(
                "Limpiar",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun AlertTab(alert: Alert) {
    var expanded by remember { mutableStateOf(false) }
    var canExpand by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(enabled = canExpand) {
                expanded = !expanded
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                alert.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = alert.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            Text(
                alert.time,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (canExpand) {
                Icon(
                    imageVector = if (!expanded) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
                    contentDescription = if (!expanded) "Expandir" else "Contraer",
                    modifier = Modifier.size(24.dp)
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
fun AlertScreenPreview() {
    AlertScreen(rememberNavController())
}
