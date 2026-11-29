package nil.eval.risk.ui.screens.start

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import nil.eval.risk.ui.viewmodels.AuthUiState
import nil.eval.risk.ui.viewmodels.AuthViewModel

@Composable
fun RecoverScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    var email by remember { mutableStateOf("") }

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shape = RoundedCornerShape(12.dp)

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is AuthUiState.Success || state is AuthUiState.Error) {
            Toast.makeText(context, if (state is AuthUiState.Success) "Correo de recuperación enviado" else (state as AuthUiState.Error).message, Toast.LENGTH_SHORT).show()
            if (state is AuthUiState.Success) {
                navController.navigate("login") {
                    popUpTo(0)
                }
            }
            viewModel.resetUiState()
        }
    }

    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            "Introduce el correo electrónico asociado a tu cuenta",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = email,
            singleLine = true,
            shape = shape,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            shape = shape,
            onClick = {
                viewModel.recoverPassword(email)
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(0.8f)
                .height(52.dp)
        ) {
            Text("Recuperar")
        }
    }
}

@Composable
@Preview(showBackground = true)
fun RecoverScreenPreview() {
    RecoverScreen(rememberNavController())
}
