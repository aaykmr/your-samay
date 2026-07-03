package com.yoursamay.app.core.monitor

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.yoursamay.app.core.overlay.TimerNotificationManager
import com.yoursamay.app.core.usage.UsageTracker
import com.yoursamay.app.data.repository.AppRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LimitMonitorService : Service() {

    @Inject lateinit var usageTracker: UsageTracker
    @Inject lateinit var repository: AppRepository
    @Inject lateinit var notificationManager: TimerNotificationManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null

    private var sessionStart: Long = 0
    private var currentPackage: String? = null
    private var currentAppId: String? = null
    private var currentAppName: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startMonitoring()
        return START_STICKY
    }

    override fun onDestroy() {
        endCurrentSession()
        monitorJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private fun startMonitoring() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            val placeholder = notificationManager.buildTimerNotification(
                appName = "Your Samay",
                remainingSeconds = 0,
                totalSeconds = 0,
                progressPercent = 100
            )
            startForeground(TimerNotificationManager.NOTIFICATION_ID, placeholder)

            while (isActive) {
                tick()
                delay(1000)
            }
        }
    }

    private suspend fun tick() {
        val foreground = usageTracker.getForegroundPackage() ?: run {
            endCurrentSession()
            clearNotification()
            return
        }

        if (foreground == packageName) {
            return
        }

        val limits = repository.observeEnabledLimits().first()
        val limit = limits.find { it.platformAppToken == foreground }

        if (limit == null) {
            if (currentPackage != null) endCurrentSession()
            clearNotification()
            return
        }

        val usedToday = repository.getUsedSecondsToday(foreground)
        val remaining = (limit.dailyLimitSeconds - usedToday).coerceAtLeast(0)

        if (currentPackage != foreground) {
            endCurrentSession()
            currentPackage = foreground
            currentAppId = limit.id
            currentAppName = limit.appName
            sessionStart = System.currentTimeMillis()
        }

        if (remaining <= 0) {
            showLimitReached(limit.appName)
            endCurrentSession()
            return
        }

        val progress = if (limit.dailyLimitSeconds > 0) {
            ((remaining.toFloat() / limit.dailyLimitSeconds) * 100).toInt()
        } else 0

        val notification = notificationManager.buildTimerNotification(
            appName = limit.appName,
            remainingSeconds = remaining,
            totalSeconds = limit.dailyLimitSeconds,
            progressPercent = progress
        )
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.notify(TimerNotificationManager.NOTIFICATION_ID, notification)
    }

    private suspend fun endCurrentSession() {
        val pkg = currentPackage ?: return
        val appId = currentAppId ?: return
        val name = currentAppName ?: return
        if (sessionStart > 0) {
            val end = System.currentTimeMillis()
            repository.recordSession(appId, pkg, name, sessionStart, end)
        }
        currentPackage = null
        currentAppId = null
        currentAppName = null
        sessionStart = 0
    }

    private fun clearNotification() {
        val placeholder = notificationManager.buildTimerNotification(
            "Your Samay", 0, 0, 100
        )
        startForeground(TimerNotificationManager.NOTIFICATION_ID, placeholder)
    }

    private fun showLimitReached(appName: String) {
        val notification = notificationManager.buildTimerNotification(
            appName = appName,
            remainingSeconds = 0,
            totalSeconds = 0,
            progressPercent = 0
        )
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.notify(TimerNotificationManager.NOTIFICATION_ID, notification)
    }

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, LimitMonitorService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
