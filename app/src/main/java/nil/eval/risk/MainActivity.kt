package nil.eval.risk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import nil.eval.risk.ui.screens.senior.MainSeniorScreen
import nil.eval.risk.ui.screens.start.LoginScreen
import nil.eval.risk.ui.screens.start.ModeScreen
import nil.eval.risk.ui.screens.start.QRScreen
import nil.eval.risk.ui.screens.start.RecoverScreen
import nil.eval.risk.ui.theme.EvalRiskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EvalRiskTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val baseRoute = navBackStackEntry?.destination?.route?.substringBefore('/')

    val routesWithTopBar = listOf("recover", "qr", "mainsenior")
    val showTopBar = baseRoute in routesWithTopBar

    Scaffold(
        topBar = {
            if (showTopBar) TopBar(navController)
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        AppNavGraph(modifier = Modifier.padding(innerPadding), navController)
    }
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startDestination = "login"
        ) {
            composable("login") {
                LoginScreen(navController)
            }
            composable("recover") {
                RecoverScreen(navController)
            }
            composable("mode") {
                ModeScreen(navController)
            }
            composable(
                route = "qr/{senior}",
                arguments = listOf(navArgument("senior") {
                    type = NavType.BoolType
                    defaultValue = true
                })
            ) {
                val isSenior = it.arguments?.getBoolean("senior") ?: true
                QRScreen(navController, isSenior)
            }
            composable("mainsenior") {
                MainSeniorScreen(navController)
            }
        }
    }
}

@Composable
fun TopBar(navController: NavHostController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 48.dp,
                start = 0.dp,
                end = 0.dp,
                bottom = 0.dp
            )
    ) {
        IconButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBackIosNew,
                contentDescription = "Retroceder"
            )
        }
        Text(
            "Sample",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
@Preview(showBackground = true)
fun TopBarPreview() {
    TopBar(rememberNavController())
}

@Composable
@Preview(showBackground = true)
fun MainAppPreview() {
    MainApp()
}