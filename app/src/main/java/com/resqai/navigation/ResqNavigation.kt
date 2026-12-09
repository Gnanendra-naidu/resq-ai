package com.resqai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Map
import androidx.compose.ui.graphics.vector.ImageVector

object ResqRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val PERMISSIONS = "permissions"
    const val AUTH = "auth"

    // 5 Bottom Navigation Tabs
    const val HOME = "home"
    const val MAPS = "maps"
    const val ASSIST = "assist"
    const val MESH = "mesh"
    const val PROFILE = "profile"

    // Secondary Feature Routes
    const val COMPASS = "compass"
    const val ACADEMY = "academy"
    const val LOGISTICS = "logistics"
    const val SOS = "sos"
    const val ADMIN = "admin"
    const val SETTINGS = "settings"
}

data class BottomTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val ResqBottomTabs = listOf(
    BottomTabItem(ResqRoutes.HOME, "Home", Icons.Default.Home),
    BottomTabItem(ResqRoutes.MAPS, "Maps", Icons.Default.Map),
    BottomTabItem(ResqRoutes.ASSIST, "RESQ ASSIST", Icons.Default.Assistant),
    BottomTabItem(ResqRoutes.MESH, "RESQ MESH", Icons.Default.Hub),
    BottomTabItem(ResqRoutes.PROFILE, "Profile", Icons.Default.AccountCircle)
)
