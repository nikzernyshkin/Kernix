package com.nikitazernyshkin.kernix.ui.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nikitazernyshkin.kernix.AppSettings
import com.nikitazernyshkin.kernix.R

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        item {
            Text(
                text = stringResource(R.string.settings_language),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        items(AppSettings.Language.entries.toList()) { language ->
            SettingsRadioRow(
                label = stringResource(language.labelRes),
                selected = AppSettings.language == language,
                onClick = {
                    AppSettings.language = language
                    (context as? Activity)?.recreate()
                },
            )
        }
        item { Spacer(Modifier.height(8.dp)) }
        item {
            Text(
                text = stringResource(R.string.settings_navigation_style),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        items(AppSettings.NavigationStyle.entries.toList()) { style ->
            SettingsRadioRow(
                label = stringResource(style.labelRes),
                selected = AppSettings.navigationStyle == style,
                onClick = { AppSettings.navigationStyle = style },
            )
        }
    }
}

@Composable
private fun SettingsRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}