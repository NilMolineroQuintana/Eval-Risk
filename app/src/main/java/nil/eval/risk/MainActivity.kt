package nil.eval.risk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import nil.eval.risk.ui.screens.GeoFenceScreen
import nil.eval.risk.ui.screens.PinScreen
import nil.eval.risk.ui.screens.SettingsScreen
import nil.eval.risk.ui.screens.cuidador.AlertScreen
import nil.eval.risk.ui.screens.cuidador.LocationScreen
import nil.eval.risk.ui.screens.senior.MainSeniorScreen
import nil.eval.risk.ui.screens.start.LoginScreen
import nil.eval.risk.ui.screens.start.ModeScreen
import nil.eval.risk.ui.screens.start.QRScreen
import nil.eval.risk.ui.screens.start.RecoverScreen
import nil.eval.risk.ui.theme.EvalRiskTheme

@AndroidEntryPoint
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

data class ScaffoldConfig(
    val title: String,
    val canNavigateBack: Boolean = true,
    val canLogout: Boolean = false,
    val showBottomBar: Boolean = false
)

fun getScaffoldConfig(entry: NavBackStackEntry?): ScaffoldConfig? {
    val destination = entry?.destination ?: return null
    val baseRoute = destination.route?.substringBefore('/')

    return when (baseRoute) {
        "recover"    -> ScaffoldConfig(title = "Recuperar contraseña")
        "mode"       -> ScaffoldConfig(title = "Selección de modo", canNavigateBack = false)
        "qr"         -> ScaffoldConfig(title = "")
        "mainsenior" -> ScaffoldConfig(title = "Senior", canNavigateBack = false)
        "alerts"     -> ScaffoldConfig(title = "Alertas", canNavigateBack = false, canLogout = true, showBottomBar = true)
        "location"   -> ScaffoldConfig(title = "Localización", canNavigateBack = false, canLogout = true, showBottomBar = true)
        "settings"   -> ScaffoldConfig(title = "Ajustes", canNavigateBack = true)
        "geofence"   -> ScaffoldConfig(title = "Geovalla", canNavigateBack = true)

        "pin" -> {
            val mode = entry.arguments?.getString("mode")?.lowercase()
            val dynamicTitle = when (mode) {
                "establish" -> "Crear PIN"
                "change"    -> "Cambiar PIN"
                "enter"     -> "Desbloquear"
                else        -> "Seguridad PIN"
            }
            ScaffoldConfig(title = dynamicTitle, canNavigateBack = true)
        }

        else -> null
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val topBarConfig = getScaffoldConfig(navBackStackEntry)

    Scaffold(
        topBar = {
            if (topBarConfig != null) {
                TopBar(navController, topBarConfig)
            }
        },
        bottomBar = {
            if (topBarConfig?.showBottomBar == true) {
                BottomBar(navController)
            }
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
            composable("settings") {
                SettingsScreen(navController)
            }
            composable(
                route = "pin/{mode}",
                arguments = listOf(navArgument("mode") {
                    type = NavType.StringType
                    defaultValue = "establish"
                })
            ) {
                val mode = it.arguments?.getString("mode") ?: ""
                PinScreen(navController, mode)
            }
            composable("geofence") {
                GeoFenceScreen(navController)
            }
            composable("mainsenior") {
                MainSeniorScreen(navController)
            }
            composable("alerts") {
                AlertScreen(navController)
            }
            composable("location") {
                LocationScreen(navController)
            }
        }
    }
}

@Composable
fun TopBar(navController: NavHostController, scaffoldConfig: ScaffoldConfig) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = 48.dp,
                bottom = 16.dp
            )
    ) {
        if (scaffoldConfig.canNavigateBack) {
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
        }
        Text(
            scaffoldConfig.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = if (!scaffoldConfig.canNavigateBack) Modifier.padding(start = 12.dp) else Modifier
        )
        if (scaffoldConfig.canLogout) {
            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = {
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Cerrar sesión"
                )
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color.LightGray)
    ) {
        BottomBarButton(
            onClick = {
                navController.navigate("alerts")
            },
            ico = Icons.Filled.Notifications,
            label = "Alertas",
            modifier = Modifier.width(90.dp)
        )
        BottomBarButton(
            onClick = {
                navController.navigate("location")
            },
            ico = Icons.Filled.LocationOn,
            label = "Localización",
            modifier = Modifier.width(90.dp)
        )
    }
}

@Composable
fun BottomBarButton(
    onClick: () -> Unit,
    ico: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        modifier = modifier
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = ico,
                contentDescription = label,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
@Preview(showBackground = true)
fun TopBarPreview() {
    TopBar(rememberNavController(), ScaffoldConfig("Test",))
}

@Composable
@Preview(showBackground = true)
fun TopBarNoBackPreview() {
    TopBar(rememberNavController(), ScaffoldConfig("Test", false,))
}

@Composable
@Preview(showBackground = true)
fun MainAppPreview() {
    MainApp()
}

@Composable
@Preview
fun BottomBarPreview() {
    BottomBar(rememberNavController())
}