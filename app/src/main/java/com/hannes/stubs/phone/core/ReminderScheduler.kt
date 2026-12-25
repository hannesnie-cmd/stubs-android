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
    const val LINEUPS_CHANNEL_ID = "stubs_lineups_reminders"
    private const val EXTRA_TITLE = "extra_title"
    private const val EXTRA_SUBTITLE = "extra_subtitle"
    private const val EXTRA_ID = "extra_id"
    private const val EXTRA_GAME_ID = "extra_game_id"
    private const val EXTRA_CHANNEL = "extra_channel"
    private const val PREFS_SCHEDULED = "stubs_scheduled_notices"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                LINEUPS_CHANNEL_ID,
                "Line-ups alerts",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Alerts when starting line-ups are due."
            }
        )
    }

    /** Syncs all planned kick-off & line-up notices to AlarmManager using `ReminderPlanner.diff`. */
    fun syncPlanned(
        context: Context,
        games: List<Game>,
        choices: ReminderChoices,
        brand: BrandConfig,
        now: Instant = Instant.now(),
    ) {
        val plannerGames = games.map { PlannerGame.from(it, brand) }
        val planned = ReminderPlanner.plan(plannerGames, choices, NoticeWords.from(brand), now)
        val prefs = context.getSharedPreferences(PREFS_SCHEDULED, Context.MODE_PRIVATE)
        val existingIds = prefs.getStringSet("ids", emptySet()).orEmpty()
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel removed
        val wantedIds = planned.map { it.id }.toSet()
        for (id in existingIds - wantedIds) {
            cancelId(context, alarm, id)
        }
        // Schedule all planned
        for (notice in planned) {
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(EXTRA_ID, notice.id)
                putExtra(EXTRA_GAME_ID, notice.gameId)
                putExtra(EXTRA_TITLE, notice.title)
                putExtra(EXTRA_SUBTITLE, notice.body)
                putExtra(EXTRA_CHANNEL, if (notice.kind == NoticeKind.LINEUPS) LINEUPS_CHANNEL_ID else CHANNEL_ID)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                notice.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            runCatching {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, notice.fireDate.toEpochMilli(), pi)
            }
        }
        prefs.edit().putStringSet("ids", wantedIds).apply()
    }

    fun scheduleReminder(context: Context, game: Game, minutesBefore: Long = 15L): Boolean {
        val kickoff = game.kickoff ?: return false
        val triggerAt = kickoff.minusSeconds(minutesBefore * 60)
        if (!triggerAt.isAfter(Instant.now())) return false

        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_ID, ReminderPlanner.remindId(game.tvgId))
            putExtra(EXTRA_GAME_ID, game.tvgId)
            putExtra(EXTRA_TITLE, game.title)
            putExtra(EXTRA_SUBTITLE, "Starts in $minutesBefore min · ${game.channel.name.ifBlank { "Stubs" }}")
            putExtra(EXTRA_CHANNEL, CHANNEL_ID)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            ReminderPlanner.remindId(game.tvgId).hashCode(),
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
        cancelId(context, alarm, ReminderPlanner.remindId(gameId))
        cancelId(context, alarm, gameId)
    }

    private fun cancelId(context: Context, alarm: AlarmManager, id: String) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarm.cancel(pi)
    }

    class ReminderReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            ensureChannel(context)
            val id = intent.getStringExtra(EXTRA_ID) ?: "stubs"
            val gameId = intent.getStringExtra(EXTRA_GAME_ID) ?: id
            val title = intent.getStringExtra(EXTRA_TITLE) ?: "Match starting soon"
            val subtitle = intent.getStringExtra(EXTRA_SUBTITLE) ?: "Open Stubs to watch"
            val channelId = intent.getStringExtra(EXTRA_CHANNEL) ?: CHANNEL_ID
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(LiveCountdownManager.EXTRA_OPEN_GAME, gameId)
            }
            val openPi = PendingIntent.getActivity(
                context,
                id.hashCode(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notif = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentTitle(title)
                .setContentText(subtitle)
                .setColor(V3Tokens.ColourHex.RED.toInt())
                .setContentIntent(openPi)
                .setAutoCancel(true)
                .setPriority(if (channelId == CHANNEL_ID) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
                .build()
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            runCatching { nm.notify(id.hashCode(), notif) }
        }
    }
}
