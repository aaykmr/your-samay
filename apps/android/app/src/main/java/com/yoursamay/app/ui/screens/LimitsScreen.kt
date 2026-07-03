package com.yoursamay.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.yoursamay.app.domain.model.AppLimit
import com.yoursamay.app.ui.viewmodel.LimitsViewModel

@Composable
fun LimitsScreen(viewModel: LimitsViewModel = hiltViewModel()) {
    val limits by viewModel.limits.collectAsState()
    var editLimit by remember { mutableStateOf<AppLimit?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (limits.isEmpty()) {
            Text(
                stringResource(R.string.no_limits),
                modifier = Modifier.padding(24.dp)
            )
        } else {
            LazyColumn {
                items(limits, key = { it.id }) { limit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(limit.appName)
                                Text(
                                    "${limit.dailyLimitSeconds / 60} min/day",
                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(
                                checked = limit.enabled,
                                onCheckedChange = { viewModel.toggleEnabled(limit) }
                            )
                            Text(
                                text = if (limit.enabled) stringResource(R.string.enabled)
                                else stringResource(R.string.disabled),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                            Text(
                                text = "Edit",
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .clickable { editLimit = limit }
                            )
                        }
                    }
                }
            }
        }
    }

    editLimit?.let { limit ->
        LimitDialog(
            appName = limit.appName,
            initialMinutes = limit.dailyLimitSeconds / 60,
            onDismiss = { editLimit = null },
            onSave = { minutes ->
                viewModel.updateLimit(limit, minutes)
                editLimit = null
            }
        )
    }
}
