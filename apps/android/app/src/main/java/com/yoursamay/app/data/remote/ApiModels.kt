package com.yoursamay.app.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(val email: String, val password: String)

data class AuthResponse(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    val user: UserDto
)

data class UserDto(val id: String, val email: String)

data class AppLimitDto(
    val id: String,
    val platformAppToken: String,
    val appName: String?,
    val dailyLimitSeconds: Int,
    val enabled: Boolean,
    val updatedAt: String
)

data class UsageSessionDto(
    val eventId: String,
    val appId: String,
    val platformAppToken: String?,
    val startedAt: String,
    val endedAt: String,
    val durationSeconds: Int
)

data class SyncLimitsRequest(
    val deviceId: String,
    val lastSyncAt: String?,
    val limits: List<AppLimitDto>
)

data class SyncLimitsResponse(val synced: Int, val conflicts: List<AppLimitDto>)

data class SyncUsageRequest(
    val deviceId: String,
    val sessions: List<UsageSessionDto>
)

data class SyncUsageResponse(val accepted: Int, val duplicates: Int)
