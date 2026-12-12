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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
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
import nil.eval.risk.ui.screens.start.PermissionsScreen
import nil.eval.risk.ui.screens.start.QRScreen
import nil.eval.risk.ui.screens.start.RecoverScreen
import nil.eval.risk.ui.screens.start.SplashScreen
import nil.eval.risk.ui.theme.EvalRiskTheme
import nil.eval.risk.ui.viewmodels.AuthViewModel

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
    val showBottomBar: Boolean = false,
    val showDivider: Boolean = false
)

fun getScaffoldConfig(entry: NavBackStackEntry?): ScaffoldConfig? {
    val destination = entry?.destination ?: return null
    val baseRoute = destination.route?.substringBefore('/')

    return when (baseRoute) {
        "recover"    -> ScaffoldConfig(title = "")
        "qr"         -> ScaffoldConfig(title = "")
        "permissions" -> ScaffoldConfig(title = "Permisos", canNavigateBack = false)
        "mainsenior" -> ScaffoldConfig(title = "Senior", canNavigateBack = false)
        "alerts"     -> ScaffoldConfig(title = "Alertas", canNavigateBack = false, canLogout = true, showBottomBar = true)
        "location"   -> ScaffoldConfig(title = "Localización", canNavigateBack = false, canLogout = true, showBottomBar = true, showDivider = true)
        "settings"   -> ScaffoldConfig(title = "Configuración", canNavigateBack = true)
        "geofence"   -> ScaffoldConfig(title = "Cambiar geovalla", canNavigateBack = true, showDivider = true)

        "pin" -> {
            val mode = entry.arguments?.getString("mode")?.lowercase()
            val dynamicTitle = when (mode) {
                "establish" -> "Establecer PIN"
                "change"    -> "Cambiar PIN"
                "enter"     -> "Configuración"
                else        -> "Seguridad PIN"
            }
            // Al establecer el PIN no hay a dónde volver (viene de la vinculación con popUpTo(0))
            ScaffoldConfig(title = dynamicTitle, canNavigateBack = mode != "establish")
        }

        else -> null
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val topBarConfig = getScaffoldConfig(navBackStackEntry)?.let {
        it.copy(canNavigateBack = it.canNavigateBack && navController.previousBackStackEntry != null)
    }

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
    val authViewModel: AuthViewModel = hiltViewModel()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startDestination = "splash"
        ) {
            composable("splash") {
                SplashScreen(onTimeout = {
                    authViewModel.resolveStartDestination { dest ->
                        navController.navigate(dest) {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                })
            }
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
            composable("permissions") {
                PermissionsScreen(navController)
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
fun TopBar(navController: NavHostController, scaffoldConfig: ScaffoldConfig, viewModel: AuthViewModel = hiltViewModel()) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 8.dp)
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
                modifier = if (!scaffoldConfig.canNavigateBack) Modifier.padding(start = 16.dp) else Modifier
            )
            if (scaffoldConfig.canLogout) {
                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = {
                        viewModel.logout()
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
        if (scaffoldConfig.showDivider) {
            HorizontalDivider()
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        BottomBarButton(
            onClick = {
                navController.navigate("alerts") {
                    popUpTo("alerts")
                    launchSingleTop = true
                }
            },
            ico = Icons.Filled.Notifications,
            label = "Alertas",
            selected = currentRoute == "alerts",
            modifier = Modifier.weight(1f)
        )
        BottomBarButton(
            onClick = {
                navController.navigate("location") {
                    popUpTo("alerts")
                    launchSingleTop = true
                }
            },
            ico = Icons.Filled.LocationOn,
            label = "Localización",
            selected = currentRoute == "location",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun BottomBarButton(
    onClick: () -> Unit,
    ico: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        modifier = modifier
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
        ) {
            Icon(
                imageVector = ico,
                contentDescription = label,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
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