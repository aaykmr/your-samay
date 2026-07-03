package com.yoursamay.app.core.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.yoursamay.app.MainActivity
import com.yoursamay.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_timer_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_timer_desc)
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun buildTimerNotification(
        appName: String,
        remainingSeconds: Int,
        totalSeconds: Int,
        progressPercent: Int
    ): Notification {
        val remoteViews = RemoteViews(context.packageName, R.layout.notification_timer).apply {
            setTextViewText(R.id.timer_app_name, appName)
            setTextViewText(R.id.timer_remaining, formatTime(remainingSeconds))
            setProgressBar(R.id.timer_progress, 100, progressPercent, false)
        }

        val showTimeIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, TimerNotificationReceiver::class.java).apply {
                action = ACTION_SHOW_TIME
                putExtra(EXTRA_REMAINING, remainingSeconds)
                putExtra(EXTRA_APP_NAME, appName)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentTitle(context.getString(R.string.notification_timer_title, appName, formatTime(remainingSeconds)))
            .setContentText(context.getString(R.string.notification_timer_expanded, formatTime(remainingSeconds)))
            .addAction(0, context.getString(R.string.action_show_time), showTimeIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun showExpandedTime(appName: String, remainingSeconds: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(appName)
            .setContentText(context.getString(R.string.notification_timer_expanded, formatTime(remainingSeconds)))
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                context.getString(R.string.notification_timer_expanded, formatTime(remainingSeconds))
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(EXPANDED_NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "timer_channel"
        const val NOTIFICATION_ID = 1001
        const val EXPANDED_NOTIFICATION_ID = 1002
        const val ACTION_SHOW_TIME = "com.yoursamay.SHOW_TIME"
        const val EXTRA_REMAINING = "remaining"
        const val EXTRA_APP_NAME = "app_name"

        fun formatTime(seconds: Int): String {
            val m = seconds / 60
            val s = seconds % 60
            return "%d:%02d".format(m, s)
        }
    }
}

class TimerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TimerNotificationManager.ACTION_SHOW_TIME) {
            val remaining = intent.getIntExtra(TimerNotificationManager.EXTRA_REMAINING, 0)
            val appName = intent.getStringExtra(TimerNotificationManager.EXTRA_APP_NAME) ?: "App"
            TimerNotificationManager(context.applicationContext).showExpandedTime(appName, remaining)
        }
    }
}
