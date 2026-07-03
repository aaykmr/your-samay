package com.yoursamay.app.core.sync

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.yoursamay.app.data.auth.AuthManager
import com.yoursamay.app.data.local.AppLimitDao
import com.yoursamay.app.data.local.UsageSessionDao
import com.yoursamay.app.data.remote.AppLimitDto
import com.yoursamay.app.data.remote.SyncLimitsRequest
import com.yoursamay.app.data.remote.SyncUsageRequest
import com.yoursamay.app.data.remote.UsageSessionDto
import com.yoursamay.app.data.remote.YourSamayApi
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.deviceDataStore by preferencesDataStore("device")

@Singleton
class SyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun enqueueImmediate() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    companion object {
        const val WORK_NAME = "your_samay_sync"
    }
}

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val api: YourSamayApi,
    private val authManager: AuthManager,
    private val appLimitDao: AppLimitDao,
    private val usageSessionDao: UsageSessionDao
) : CoroutineWorker(context, params) {

    private val deviceIdKey = stringPreferencesKey("device_id")
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)

    override suspend fun doWork(): Result {
        val token = authManager.getAccessToken() ?: return Result.success()
        val authHeader = "Bearer $token"
        val deviceId = getOrCreateDeviceId()

        val limits = appLimitDao.getUnsynced()
        if (limits.isNotEmpty()) {
            val response = api.syncLimits(
                authHeader,
                SyncLimitsRequest(
                    deviceId = deviceId,
                    lastSyncAt = isoFormat.format(Date()),
                    limits = limits.map {
                        AppLimitDto(
                            id = it.id,
                            platformAppToken = it.platformAppToken,
                            appName = it.appName,
                            dailyLimitSeconds = it.dailyLimitSeconds,
                            enabled = it.enabled,
                            updatedAt = isoFormat.format(Date(it.updatedAt))
                        )
                    }
                )
            )
            appLimitDao.markSynced(limits.map { it.id })
        }

        val sessions = usageSessionDao.getUnsynced()
        if (sessions.isNotEmpty()) {
            val response = api.syncUsage(
                authHeader,
                SyncUsageRequest(
                    deviceId = deviceId,
                    sessions = sessions.map {
                        UsageSessionDto(
                            eventId = it.eventId,
                            appId = it.appId,
                            platformAppToken = it.platformAppToken,
                            startedAt = isoFormat.format(Date(it.startedAt)),
                            endedAt = isoFormat.format(Date(it.endedAt)),
                            durationSeconds = it.durationSeconds
                        )
                    }
                )
            )
            usageSessionDao.markSynced(sessions.map { it.eventId })
        }

        return Result.success()
    }

    private suspend fun getOrCreateDeviceId(): String {
        val prefs = applicationContext.deviceDataStore.data.first()
        val existing = prefs[deviceIdKey]
        if (existing != null) return existing
        val id = UUID.randomUUID().toString()
        applicationContext.deviceDataStore.edit { it[deviceIdKey] = id }
        return id
    }
}
