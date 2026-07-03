package com.yoursamay.app.domain.model

data class InstalledApp(
    val packageName: String,
    val label: String
)

data class AppLimit(
    val id: String,
    val platformAppToken: String,
    val appName: String,
    val dailyLimitSeconds: Int,
    val enabled: Boolean,
    val updatedAt: Long
)

data class DailyUsage(
    val platformAppToken: String,
    val appName: String,
    val totalSeconds: Int
)
