@file:OptIn(ExperimentalMaterial3Api::class)

package com.nikitazernyshkin.kernix.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nikitazernyshkin.kernix.AppSettings

class AdaptiveNavigationItem<T>(
    val key: T,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

@Composable
fun <T> AdaptiveNavigationScaffold(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    style: AppSettings.NavigationStyle,
    separateKey: T? = null,
    modifier: Modifier = Modifier,
) {
    when (style) {
        AppSettings.NavigationStyle.CLASSIC ->
            ClassicNavigationBar(
                items = items,
                selectedKey = selectedKey,
                onSelect = onSelect,
                modifier = modifier,
            )

        AppSettings.NavigationStyle.SLIM ->
            SlimNavigationBar(
                items = items,
                selectedKey = selectedKey,
                onSelect = onSelect,
                modifier = modifier,
            )

        AppSettings.NavigationStyle.FLOATING ->
            FloatingNavigation(
                items = items,
                selectedKey = selectedKey,
                onSelect = onSelect,
                separateKey = separateKey,
                modifier = modifier,
            )
    }
}

@Composable
private fun <T> ClassicNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier,
) {
    NavigationBar(modifier = modifier) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.key) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(item.label) },
            )
        }
    }
}

@Composable
private fun <T> SlimNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier,
) {
    ShortNavigationBar(
        modifier =
            modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(56.dp),
        windowInsets = WindowInsets(0),
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            ShortNavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.key) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                    )
                },
                label = null,
            )
        }
    }
}