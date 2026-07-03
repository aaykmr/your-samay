package com.yoursamay.app.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.provider.Settings
import com.yoursamay.app.data.local.AppLimitDao
import com.yoursamay.app.data.local.AppLimitEntity
import com.yoursamay.app.data.local.UsageSessionDao
import com.yoursamay.app.data.local.UsageSessionEntity
import com.yoursamay.app.data.local.toDomain
import com.yoursamay.app.data.local.toEntity
import com.yoursamay.app.domain.model.AppLimit
import com.yoursamay.app.domain.model.DailyUsage
import com.yoursamay.app.domain.model.InstalledApp
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appLimitDao: AppLimitDao,
    private val usageSessionDao: UsageSessionDao
) {
    fun observeLimits(): Flow<List<AppLimit>> =
        appLimitDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeEnabledLimits(): Flow<List<AppLimit>> =
        appLimitDao.observeEnabled().map { list -> list.map { it.toDomain() } }

    suspend fun getLimitForPackage(packageName: String): AppLimit? =
        appLimitDao.getByPackage(packageName)?.toDomain()

    suspend fun upsertLimit(
        packageName: String,
        appName: String,
        dailyLimitSeconds: Int,
        enabled: Boolean = true
    ) {
        val existing = appLimitDao.getByPackage(packageName)
        val entity = if (existing != null) {
            existing.copy(
                dailyLimitSeconds = dailyLimitSeconds,
                enabled = enabled,
                updatedAt = System.currentTimeMillis(),
                synced = false
            )
        } else {
            AppLimitEntity(
                platformAppToken = packageName,
                appName = appName,
                dailyLimitSeconds = dailyLimitSeconds,
                enabled = enabled,
                synced = false
            )
        }
        appLimitDao.upsert(entity)
    }

    suspend fun setLimitEnabled(limit: AppLimit, enabled: Boolean) {
        appLimitDao.upsert(limit.toEntity().copy(enabled = enabled, synced = false))
    }

    suspend fun recordSession(
        appId: String,
        packageName: String,
        appName: String,
        startedAt: Long,
        endedAt: Long
    ) {
        val duration = ((endedAt - startedAt) / 1000).toInt().coerceAtLeast(0)
        if (duration <= 0) return
        usageSessionDao.insert(
            UsageSessionEntity(
                appId = appId,
                platformAppToken = packageName,
                appName = appName,
                startedAt = startedAt,
                endedAt = endedAt,
                durationSeconds = duration,
                synced = false
            )
        )
    }

    suspend fun getUsedSecondsToday(packageName: String): Int {
        val (start, end) = todayBounds()
        val totals = usageSessionDao.getDailyTotals(start, end)
        return totals.find { it.platformAppToken == packageName }?.total ?: 0
    }

    suspend fun getDailyAnalytics(): Pair<List<DailyUsage>, Int> {
        val (start, end) = todayBounds()
        val totals = usageSessionDao.getDailyTotals(start, end)
        val usage = totals.map { DailyUsage(it.platformAppToken, it.appName, it.total) }
        val total = usageSessionDao.getTotalForDay(start, end) ?: 0
        return usage to total
    }

    suspend fun getInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { resolveInfo ->
                val appInfo = resolveInfo.activityInfo.applicationInfo
                if (appInfo.packageName == context.packageName) return@mapNotNull null
                InstalledApp(
                    packageName = appInfo.packageName,
                    label = pm.getApplicationLabel(appInfo).toString()
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun getAppIcon(packageName: String): Drawable? = try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (_: Exception) {
        null
    }

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings() {
        context.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun todayBounds(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return start to cal.timeInMillis
    }
}
