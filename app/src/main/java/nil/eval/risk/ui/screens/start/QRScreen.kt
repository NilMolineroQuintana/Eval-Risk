package nil.eval.risk.ui.screens.start

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import nil.eval.risk.domain.model.LinkCodeFormat
import nil.eval.risk.domain.model.UserConfig
import nil.eval.risk.ui.viewmodels.LinkUiState
import nil.eval.risk.ui.viewmodels.LinkViewModel
import nil.eval.risk.ui.viewmodels.UserUiState
import nil.eval.risk.ui.viewmodels.UserViewModel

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
fun QRScreen(
    navController: NavHostController,
    senior: Boolean = true,
    viewModel: UserViewModel = hiltViewModel(),
    linkViewModel: LinkViewModel = hiltViewModel()
) {
    val code by linkViewModel.code.collectAsStateWithLifecycle()
    val linkState by linkViewModel.uiState.collectAsStateWithLifecycle()
    var codeInput by remember { mutableStateOf("") }
    var qrmode by remember { mutableStateOf(true) }
    val shape = RoundedCornerShape(12.dp)

    val mode = if (senior) UserConfig.MODE_SENIOR else UserConfig.MODE_CUIDADOR
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(senior) {
        if (senior) linkViewModel.startSeniorLink()
    }

    LaunchedEffect(linkState) {
        when (val state = linkState) {
            is LinkUiState.Linked -> {
                linkViewModel.resetUiState()
                viewModel.saveMode(mode)
            }
            is LinkUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                linkViewModel.resetUiState()
            }
            else -> Unit
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UserUiState.Success) {
            viewModel.resetUiState()
            navigate(navController, senior)
        } else if (uiState is UserUiState.Error) {
            val message = (uiState as UserUiState.Error).message
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.resetUiState()
        }
    }

    val title = when {
        senior -> "Escanea para vincular al senior"
        qrmode -> "Escanea el QR"
        else -> "Introduce el código"
    }

    val secondaryText = when {
        senior -> code?.let { "Código: $it" } ?: "Generando código…"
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
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    val current = code
                    if (current != null) {
                        QrCode(
                            content = LinkCodeFormat.toQrPayload(current),
                            modifier = Modifier
                                .size(208.dp)
                                .semantics { contentDescription = "Código QR de vinculación" }
                        )
                    } else {
                        CircularProgressIndicator()
                    }
                }
            } else {
                QrScanner(
                    onCode = linkViewModel::onQrScanned,
                    modifier = Modifier.size(240.dp)
                )
            }
        } else {
            OutlinedTextField(
                value = codeInput,
                singleLine = true,
                shape = shape,
                onValueChange = { codeInput = it.filter(Char::isDigit).take(LinkCodeFormat.LENGTH) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Código") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                shape = shape,
                enabled = linkState != LinkUiState.Loading,
                onClick = {
                    linkViewModel.linkWithCode(codeInput)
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
