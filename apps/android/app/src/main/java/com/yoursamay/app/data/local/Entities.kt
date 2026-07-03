package com.yoursamay.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "app_limits")
data class AppLimitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val platformAppToken: String,
    val appName: String,
    val dailyLimitSeconds: Int,
    val enabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)

@Entity(tableName = "usage_sessions")
data class UsageSessionEntity(
    @PrimaryKey val eventId: String = UUID.randomUUID().toString(),
    val appId: String,
    val platformAppToken: String,
    val appName: String,
    val startedAt: Long,
    val endedAt: Long,
    val durationSeconds: Int,
    val synced: Boolean = false
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val payloadType: String,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
