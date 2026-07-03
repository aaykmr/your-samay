package com.yoursamay.app.data.local

import com.yoursamay.app.domain.model.AppLimit

fun AppLimitEntity.toDomain() = AppLimit(
    id = id,
    platformAppToken = platformAppToken,
    appName = appName,
    dailyLimitSeconds = dailyLimitSeconds,
    enabled = enabled,
    updatedAt = updatedAt
)

fun AppLimit.toEntity(synced: Boolean = false) = AppLimitEntity(
    id = id,
    platformAppToken = platformAppToken,
    appName = appName,
    dailyLimitSeconds = dailyLimitSeconds,
    enabled = enabled,
    updatedAt = updatedAt,
    synced = synced
)
