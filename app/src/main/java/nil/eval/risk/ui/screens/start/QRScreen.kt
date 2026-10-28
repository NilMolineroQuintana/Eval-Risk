package nil.eval.risk.ui.screens.start

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

fun navigate(navController: NavHostController, senior: Boolean) {
    val dest = if (senior) "pin/establish" else "alerts"
    navController.navigate(dest) {
        popUpTo(0) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

@Composable
fun QRScreen(navController: NavHostController, senior: Boolean = true) {
    val code = 123456
    var codeInput by remember { mutableStateOf("") }
    var qrmode by remember { mutableStateOf(true) }
    val shape = RoundedCornerShape(12.dp)

    val title = when {
        senior -> "Escanea para vincular al senior"
        qrmode -> "Escanea el QR"
        else -> "Introduce el código"
    }

    val secondaryText = when {
        senior -> "Código: $code"
        qrmode -> "No funciona mi scanner"
        else -> "Volver al escáner"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        if (qrmode) {
            if (senior) {
                // TODO: sustituir por el QR real generado a partir del código
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .clickable(true) {
                            navigate(navController, senior)
                        }
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCode2,
                        contentDescription = "Código QR de vinculación",
                        modifier = Modifier.size(180.dp)
                    )
                }
            } else {
                // TODO: sustituir por la vista previa de la cámara
                ScannerFrame(
                    modifier = Modifier
                        .size(240.dp)
                        .clickable(true) {
                            navigate(navController, senior)
                        }
                )
            }
        } else {
            OutlinedTextField(
                value = codeInput,
                singleLine = true,
                shape = shape,
                onValueChange = { codeInput = it },
                label = { Text("Código") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                shape = shape,
                onClick = {
                    navigate(navController, senior)
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(52.dp)
            ) {
                Text("Enviar")
            }
        }

        Text(
            secondaryText,
            style = if (senior) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (senior) FontWeight.Bold else FontWeight.Normal,
            color = if (senior) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable(!senior) {
                    qrmode = !qrmode
                }
                .padding(8.dp)
        )
    }
}

@Composable
fun ScannerFrame(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        val strokeWidth = 6.dp.toPx()
        val inset = strokeWidth / 2
        val arm = size.width * 0.25f
        val radius = 16.dp.toPx()

        // Esquina superior izquierda; las demás son reflejos de esta
        val corner = Path().apply {
            moveTo(inset, arm)
            lineTo(inset, inset + radius)
            quadraticTo(inset, inset, inset + radius, inset)
            lineTo(arm, inset)
        }
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        drawPath(corner, color, style = stroke)
        scale(-1f, 1f) { drawPath(corner, color, style = stroke) }
        scale(1f, -1f) { drawPath(corner, color, style = stroke) }
        scale(-1f, -1f) { drawPath(corner, color, style = stroke) }
    }
}

@Composable
@Preview(showBackground = true)
fun QRScreenPreview() {
    QRScreen(rememberNavController())
}

@Composable
@Preview(showBackground = true)
fun QRScreenScannerPreview() {
    QRScreen(rememberNavController(), senior = false)
}
