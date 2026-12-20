package com.nikitazernyshkin.kernix.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.nikitazernyshkin.kernix.R

val topLevelScreens =
    listOf(
        Screen.Home,
        Screen.Search,
        Screen.Processes,
        Screen.Settings,
    )

val Screen.labelRes: Int
    get() =
        when (this) {
            Screen.Home -> R.string.nav_home
            Screen.Search -> R.string.nav_search
            Screen.Processes -> R.string.nav_processes
            Screen.Settings -> R.string.nav_settings
        }

val Screen.icon: ImageVector
    get() =
        when (this) {
            Screen.Home -> Icons.Outlined.Home
            Screen.Search -> Icons.Outlined.Search
            Screen.Processes -> Icons.Outlined.Person
            Screen.Settings -> Icons.Outlined.Settings
        }

val Screen.iconFilled: ImageVector
    get() =
        when (this) {
            Screen.Home -> Icons.Filled.Home
            Screen.Search -> Icons.Filled.Search
            Screen.Processes -> Icons.Filled.Person
            Screen.Settings -> Icons.Filled.Settings
        }