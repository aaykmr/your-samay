package com.yoursamay.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yoursamay.app.ui.viewmodel.AnalyticsViewModel
import kotlin.math.min

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Today's usage", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        Text(
            formatDuration(state.totalSeconds),
            modifier = Modifier.padding(vertical = 8.dp),
            style = androidx.compose.material3.MaterialTheme.typography.titleLarge
        )

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(24.dp))
        } else if (state.usage.isEmpty()) {
            Text("No usage recorded today", modifier = Modifier.padding(16.dp))
        } else {
            val maxSeconds = state.usage.maxOfOrNull { it.totalSeconds } ?: 1
            LazyColumn {
                items(state.usage, key = { it.platformAppToken }) { item ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(item.appName)
                            Text(formatDuration(item.totalSeconds))
                            LinearProgressIndicator(
                                progress = { min(1f, item.totalSeconds.toFloat() / maxSeconds) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatDuration(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return when {
        h > 0 -> "${h}h ${m}m"
        m > 0 -> "${m}m ${s}s"
        else -> "${s}s"
    }
}
