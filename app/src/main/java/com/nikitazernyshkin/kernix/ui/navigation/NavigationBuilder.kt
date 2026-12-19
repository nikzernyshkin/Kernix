package com.nikitazernyshkin.kernix.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.nikitazernyshkin.kernix.ui.screens.HomeScreen
import com.nikitazernyshkin.kernix.ui.screens.ProfileScreen
import com.nikitazernyshkin.kernix.ui.screens.SearchScreen
import com.nikitazernyshkin.kernix.viewModel.ProcessViewModel

fun NavGraphBuilder.appNavGraph(
    processViewModel: ProcessViewModel
) {
    composable<Route.Home> {
        HomeScreen(processViewModel)
    }
    composable<Route.Search> {
        SearchScreen()
    }
    composable<Route.Profile> {
        ProfileScreen()
    }
}
