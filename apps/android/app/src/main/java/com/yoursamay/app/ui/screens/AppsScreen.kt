package com.yoursamay.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yoursamay.app.R
import com.yoursamay.app.domain.model.InstalledApp
import com.yoursamay.app.ui.viewmodel.AppsViewModel

@Composable
fun AppsScreen(viewModel: AppsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var limitDialogApp by remember { mutableStateOf<InstalledApp?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (!state.hasUsagePermission) {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.permission_usage_title))
                    Text(
                        stringResource(R.string.permission_usage_body),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Button(onClick = { viewModel.openUsageSettings() }) {
                        Text(stringResource(R.string.grant_permission))
                    }
                }
            }
        }

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = viewModel::onSearchChange,
            label = { Text(stringResource(R.string.search_apps)) },
            modifier = Modifier.fillMaxWidth()
        )

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(24.dp))
        } else {
            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(state.apps, key = { it.packageName }) { app ->
                    val limit = state.limits[app.packageName]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { limitDialogApp = app }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(app.label)
                            Text(
                                limit?.let { "${it.dailyLimitSeconds / 60} min/day" } ?: "No limit",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(if (limit != null) "Edit" else stringResource(R.string.set_limit))
                    }
                }
            }
        }
    }

    limitDialogApp?.let { app ->
        LimitDialog(
            appName = app.label,
            initialMinutes = state.limits[app.packageName]?.dailyLimitSeconds?.div(60) ?: 30,
            onDismiss = { limitDialogApp = null },
            onSave = { minutes ->
                viewModel.setLimit(app.packageName, app.label, minutes)
                limitDialogApp = null
            }
        )
    }
}

@Composable
fun LimitDialog(
    appName: String,
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var minutes by remember { mutableStateOf(initialMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$appName — ${stringResource(R.string.daily_limit)}") },
        text = {
            OutlinedTextField(
                value = minutes,
                onValueChange = { minutes = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.minutes)) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { minutes.toIntOrNull()?.let(onSave) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
