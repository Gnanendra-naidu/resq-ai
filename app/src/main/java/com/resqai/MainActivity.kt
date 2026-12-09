package com.resqai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.resqai.features.ResqAppViewModel
import com.resqai.features.academy.AcademyScreen
import com.resqai.features.admin.AdminConsoleScreen
import com.resqai.features.admin.ProfileScreen
import com.resqai.features.admin.SettingsScreen
import com.resqai.features.assistant.AssistantScreen
import com.resqai.features.auth.*
import com.resqai.features.compass.CompassScreen
import com.resqai.features.dashboard.DashboardScreen
import com.resqai.features.logistics.LogisticsScreen
import com.resqai.features.maps.MapsScreen
import com.resqai.features.mesh.MeshScreen
import com.resqai.features.sos.SosScreen
import com.resqai.navigation.ResqBottomTabs
import com.resqai.navigation.ResqRoutes
import com.resqai.ui.components.ConnectivityTopBanner
import com.resqai.ui.theme.ResqColors
import com.resqai.ui.theme.ResqTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResqTheme {
                ResqAppRoot()
            }
        }
    }
}

@Composable
fun ResqAppRoot(viewModel: ResqAppViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val session by viewModel.session.collectAsState()
    val onboardingDone by viewModel.onboardingDone.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val syncRecords by viewModel.syncRecords.collectAsState()
    val bannerMessage by viewModel.statusBanner.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        bannerMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearBanner()
        }
    }

    val topLevelRoutes = remember { ResqBottomTabs.map { it.route }.toSet() }
    val showBottomChrome = currentRoute in topLevelRoutes

    Scaffold(
        containerColor = ResqColors.NavyBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (showBottomChrome) {
                ConnectivityTopBanner(
                    isOnline = isOnline,
                    isDemoMode = session?.isDemoMode ?: true,
                    pendingSyncCount = syncRecords.count { it.status == "PENDING" },
                    onSosClick = { navController.navigate(ResqRoutes.SOS) }
                )
            }
        },
        bottomBar = {
            if (showBottomChrome) {
                NavigationBar(containerColor = ResqColors.NavySurface) {
                    ResqBottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(ResqRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ResqColors.CyanAccent,
                                selectedTextColor = ResqColors.CyanAccent,
                                indicatorColor = ResqColors.ElectricBlue.copy(alpha = 0.22f),
                                unselectedIconColor = ResqColors.TextMuted,
                                unselectedTextColor = ResqColors.TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = ResqRoutes.SPLASH
            ) {
                composable(ResqRoutes.SPLASH) {
                    SplashScreen(
                        hasSession = session != null,
                        onboardingDone = onboardingDone,
                        onNavigateNext = { target ->
                            navController.navigate(target) {
                                popUpTo(ResqRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }
                composable(ResqRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onContinueToPermissions = {
                            navController.navigate(ResqRoutes.PERMISSIONS)
                        }
                    )
                }
                composable(ResqRoutes.PERMISSIONS) {
                    PermissionIntroScreen(
                        onFinished = {
                            viewModel.finishOnboarding()
                            navController.navigate(ResqRoutes.AUTH) {
                                popUpTo(ResqRoutes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }
                composable(ResqRoutes.AUTH) {
                    AuthScreen(
                        viewModel = viewModel,
                        onAuthenticated = {
                            navController.navigate(ResqRoutes.HOME) {
                                popUpTo(ResqRoutes.AUTH) { inclusive = true }
                            }
                        }
                    )
                }

                // 5 Primary Bottom Tabs
                composable(ResqRoutes.HOME) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }
                composable(ResqRoutes.MAPS) {
                    MapsScreen(
                        viewModel = viewModel,
                        onOpenCompass = { navController.navigate(ResqRoutes.COMPASS) }
                    )
                }
                composable(ResqRoutes.ASSIST) {
                    AssistantScreen(viewModel = viewModel)
                }
                composable(ResqRoutes.MESH) {
                    MeshScreen(viewModel = viewModel)
                }
                composable(ResqRoutes.PROFILE) {
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onLoggedOut = {
                            navController.navigate(ResqRoutes.AUTH) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // Secondary Native Feature Screens
                composable(ResqRoutes.COMPASS) {
                    CompassScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(ResqRoutes.ACADEMY) {
                    AcademyScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(ResqRoutes.LOGISTICS) {
                    LogisticsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(ResqRoutes.SOS) {
                    SosScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(ResqRoutes.ADMIN) {
                    AdminConsoleScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(ResqRoutes.SETTINGS) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
