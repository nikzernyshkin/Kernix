package com.nikitazernyshkin.kernix.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.nikitazernyshkin.kernix.AppSettings
import com.nikitazernyshkin.kernix.viewModel.ProcessViewModel

@Composable
fun AppNavigation(
    processViewModel: ProcessViewModel,
) {
    val topLevelRoutes = remember { topLevelScreens.toSet() }
    val navigationState =
        rememberNavigationState(
            startRoute = Screen.Home,
            topLevelRoutes = topLevelRoutes,
        )
    val navigator = remember(navigationState) { Navigator(navigationState) }

    val selectedScreen =
        if (navigationState.currentRoute in topLevelRoutes) {
            navigationState.currentRoute
        } else {
            navigationState.topLevelRoute
        }
    val items =
        topLevelScreens.map { screen ->
            AdaptiveNavigationItem(
                key = screen,
                label = stringResource(screen.labelRes),
                icon = screen.icon,
                selectedIcon = screen.iconFilled,
            )
        }

    CompositionLocalProvider(LocalNavigator provides navigator) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                AdaptiveNavigationScaffold(
                    items = items,
                    selectedKey = selectedScreen,
                    onSelect = { screen -> navigator.navigate(screen) },
                    style = AppSettings.navigationStyle,
                    separateKey = Screen.Search,
                )
            },
        ) { innerPadding ->
            NavDisplay(
                entries =
                    navigationState.toEntries(entryProvider = { route ->
                        NavEntry(route) {
                            AppNavContent(route as Screen, processViewModel)
                        }
                    }),
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                onBack = { navigator.goBack() },
            )
        }
    }
}