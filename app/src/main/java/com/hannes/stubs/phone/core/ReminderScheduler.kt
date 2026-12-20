package com.hannes.stubs.phone.core

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.hannes.stubs.phone.MainActivity
import com.hannes.stubs.phone.R
import java.time.Instant

object ReminderScheduler {
    const val CHANNEL_ID = "stubs_game_reminders"
    private const val EXTRA_TITLE = "extra_title"
    private const val EXTRA_SUBTITLE = "extra_subtitle"
    private const val EXTRA_ID = "extra_id"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.reminder_channel_desc)
        }
        nm.createNotificationChannel(channel)
    }

    fun scheduleReminder(context: Context, game: Game, minutesBefore: Long = 15L): Boolean {
        val kickoff = game.kickoff ?: return false
        val triggerAt = kickoff.minusSeconds(minutesBefore * 60)
        if (!triggerAt.isAfter(Instant.now())) return false

        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ID, game.tvgId)
            putExtra(EXTRA_TITLE, game.title)
            putExtra(EXTRA_SUBTITLE, "Starts in $minutesBefore min · ${game.channel.name.ifBlank { "Stubs" }}")
        }
        val pi = PendingIntent.getBroadcast(
            context,
            game.tvgId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt.toEpochMilli(), pi)
        }
        return true
    }

    fun cancelReminder(context: Context, gameId: String) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            gameId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarm.cancel(pi)
    }

    class ReminderReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            ensureChannel(context)
            val id = intent.getStringExtra(EXTRA_ID) ?: "stubs"
            val title = intent.getStringExtra(EXTRA_TITLE) ?: "Match starting soon"
            val subtitle = intent.getStringExtra(EXTRA_SUBTITLE) ?: "Open Stubs to watch"
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                context,
                id.hashCode(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notif = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(title)
                .setContentText(subtitle)
                .setContentIntent(openPi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(id.hashCode(), notif)
        }
    }
}
