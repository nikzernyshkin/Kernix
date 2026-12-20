package com.nikitazernyshkin.kernix.ui.navigation

import androidx.compose.runtime.Composable
import com.nikitazernyshkin.kernix.ui.screens.HomeScreen
import com.nikitazernyshkin.kernix.ui.screens.ProcessesScreen
import com.nikitazernyshkin.kernix.ui.screens.SearchScreen
import com.nikitazernyshkin.kernix.ui.screens.SettingsScreen
import com.nikitazernyshkin.kernix.viewModel.ProcessViewModel

@Composable
fun AppNavContent(
    route: Screen,
    processViewModel: ProcessViewModel,
) {
    when (route) {
        Screen.Home -> HomeScreen(processViewModel)
        Screen.Search -> SearchScreen(processViewModel)
        Screen.Processes -> ProcessesScreen(processViewModel)
        Screen.Settings -> SettingsScreen()
    }
}