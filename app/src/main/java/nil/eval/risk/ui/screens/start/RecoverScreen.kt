package nil.eval.risk.ui.screens.start

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success || uiState is AuthUiState.Error) {
            Toast.makeText(context, if (uiState is AuthUiState.Success) "Correo de recuperación enviado" else (uiState as AuthUiState.Error).message, Toast.LENGTH_SHORT).show()
            if (uiState is AuthUiState.Success) {
                navController.navigate("login") {
                    popUpTo(0)
                }
            }
        }
    }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text("Introduce el correo electrónico asociado a tu cuenta")
        OutlinedTextField(
            value = email,
            singleLine = true,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        Button(
            onClick = {
                viewModel.recoverPassword(email)
            }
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