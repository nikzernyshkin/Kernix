package com.nikitazernyshkin.kernix.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VideogameAsset
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nikitazernyshkin.kernix.R
import com.nikitazernyshkin.kernix.viewModel.ProcessViewModel
import com.nikitazernyshkin.kernix.viewModel.SystemMetrics

@Composable
fun HomeScreen(viewModel: ProcessViewModel) {
    val metrics = viewModel.metrics

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        item {
            MetricCard(
                title = stringResource(R.string.home_cpu),
                icon = Icons.Outlined.Speed,
                primaryLabel = stringResource(R.string.home_load),
                primaryValue = stringResource(R.string.home_percent_value, metrics.cpuLoad),
                secondaryLabel = stringResource(R.string.home_temperature),
                secondaryValue = stringResource(R.string.home_temp_value, metrics.cpuTemp),
                progress = metrics.cpuLoad / 100f,
            )
        }

        item {
            MetricCard(
                title = stringResource(R.string.home_gpu),
                icon = Icons.Outlined.VideogameAsset,
                primaryLabel = stringResource(R.string.home_load),
                primaryValue = stringResource(R.string.home_percent_value, metrics.gpuLoad),
                progress = metrics.gpuLoad / 100f,
            )
        }

        item {
            val ramProgress = if (metrics.ramTotalMb == 0L) 0f else metrics.ramUsedMb.toFloat() / metrics.ramTotalMb
            MetricCard(
                title = stringResource(R.string.home_ram),
                icon = Icons.Outlined.Memory,
                primaryLabel = stringResource(R.string.home_used),
                primaryValue = stringResource(R.string.home_mb_value, metrics.ramUsedMb.toInt(), metrics.ramTotalMb.toInt()),
                secondaryLabel = stringResource(R.string.home_free),
                secondaryValue = stringResource(R.string.home_mb_value, (metrics.ramTotalMb - metrics.ramUsedMb).toInt(), metrics.ramTotalMb.toInt()),
                progress = ramProgress,
            )
        }

        item {
            val storageProgress = if (metrics.storageTotalGb <= 0f) 0f else metrics.storageUsedGb / metrics.storageTotalGb
            MetricCard(
                title = stringResource(R.string.home_storage),
                icon = Icons.Outlined.Storage,
                primaryLabel = stringResource(R.string.home_used),
                primaryValue = stringResource(R.string.home_gb_value, metrics.storageUsedGb, metrics.storageTotalGb),
                secondaryLabel = stringResource(R.string.home_free),
                secondaryValue = stringResource(R.string.home_gb_value, (metrics.storageTotalGb - metrics.storageUsedGb).coerceAtLeast(0f), metrics.storageTotalGb),
                progress = storageProgress,
            )
        }

        item {
            MetricCard(
                title = stringResource(R.string.home_battery),
                icon = Icons.Outlined.BatteryStd,
                primaryLabel = stringResource(R.string.home_level),
                primaryValue = stringResource(R.string.home_percent_value, metrics.batteryLevel),
                secondaryLabel = stringResource(R.string.home_temperature),
                secondaryValue = stringResource(R.string.home_temp_value, metrics.batteryTemp),
                progress = metrics.batteryLevel / 100f,
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    icon: ImageVector,
    primaryLabel: String,
    primaryValue: String,
    progress: Float,
    secondaryLabel: String? = null,
    secondaryValue: String? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )
            }

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = primaryLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (secondaryLabel != null && secondaryValue != null) {
                    Text(
                        text = "$secondaryLabel: $secondaryValue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}