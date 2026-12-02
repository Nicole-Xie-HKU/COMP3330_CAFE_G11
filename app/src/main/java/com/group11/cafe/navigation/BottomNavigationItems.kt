package com.group11.cafe.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavigationItem(val label: String, val route: String, val icon: ImageVector)

val homeItem = BottomNavigationItem("Home", Screen.Dashboard.route, Icons.Outlined.Home)
val settingsItem = BottomNavigationItem("Settings", Screen.Settings.route, Icons.Outlined.Settings)
val guestItems = listOf(homeItem, settingsItem)
val accountItems = listOf(homeItem,
    BottomNavigationItem("Discover", Screen.Discover.route, Icons.Outlined.Event),
    BottomNavigationItem("My tasks", Screen.MyTasks.route, Icons.Outlined.Checklist), settingsItem)
