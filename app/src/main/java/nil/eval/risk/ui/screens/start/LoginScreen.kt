package nil.eval.risk.ui.screens.start

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import nil.eval.risk.ui.viewmodels.AuthUiState
import nil.eval.risk.ui.viewmodels.AuthViewModel

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            navController.navigate("mode") {
                popUpTo("login") {
                    inclusive = true
                }
            }
        } else if (uiState is AuthUiState.Error) {
            val message = (uiState as AuthUiState.Error).message
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = email,
            singleLine = true,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        OutlinedTextField(
            value = password,
            singleLine = true,
            onValueChange = { password = it },
            label = { Text("Contraseña") }
        )

        Text(
            "He olvidado la contraseña",
            modifier = Modifier.clickable(true) {
                navController.navigate("recover")
            }
        )

        Button(
            onClick = {
//                navController.navigate("mode") {
//                    popUpTo(0) {
//                        inclusive = true
//                    }
//
//                    launchSingleTop = true
//                }
                viewModel.registerUser(email, password)
            }
        ) {
            Text("Registrarse")
        }

        Button(
            onClick = {
//                navController.navigate("mode") {
//                    popUpTo("login") {
//                        inclusive = true
//                    }
//
//                    launchSingleTop = true
//                }
                viewModel.loginUser(email, password)
            }
        ) {
            Text("Iniciar sesión")
        }
    }
}

@Composable
@Preview(showBackground = true)
fun LoginPreivew() {
    LoginScreen(rememberNavController())
}