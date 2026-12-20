package com.nikitazernyshkin.kernix.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nikitazernyshkin.kernix.ProcessInfo
import com.nikitazernyshkin.kernix.R
import com.nikitazernyshkin.kernix.viewModel.ProcessViewModel

@Composable
fun ProcessesScreen(viewModel: ProcessViewModel) {
    val processes by viewModel.state.collectAsState()
    var selectedProcess by remember { mutableStateOf<ProcessInfo?>(null) }

    selectedProcess?.let { process ->
        ProcessInfoDialog(
            process = process,
            onDismiss = { selectedProcess = null },
            onKill = {
                viewModel.killProcess(process.name)
                selectedProcess = null
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.screen_processes),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.processes_count, processes.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        items(processes, key = { it.name }) { process ->
            ProcessCard(
                process = process,
                onInfo = { selectedProcess = process },
                onKill = { viewModel.killProcess(process.name) },
            )
        }
    }
}