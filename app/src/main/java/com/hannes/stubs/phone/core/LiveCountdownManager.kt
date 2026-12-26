package com.hannes.stubs.phone.core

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

/**
 * Android ongoing Live Countdown notification (native equivalent of iOS Live Activities, SPEC v17 §3.2).
 * Shows a live countdown chronometer to kick-off with quick Watch & Briefing actions.
 */
object LiveCountdownManager {
    const val CHANNEL_ID = "stubs_live_countdown"
    private const val NOTIF_ID = 77_001
    const val ACTION_STOP = "com.hannes.stubs.phone.ACTION_STOP_COUNTDOWN"
    const val EXTRA_OPEN_GAME = "extra_open_game"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val ch = NotificationChannel(
            CHANNEL_ID,
            "Live kick-off countdown",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Ongoing countdown for your next game."
            setShowBadge(false)
        }
        nm.createNotificationChannel(ch)
    }

    fun start(context: Context, game: Game, brand: BrandConfig) {
        ensureChannel(context)
        val now = Instant.now()
        val kickoff = game.kickoff
        val isLive = game.isLive(now)
        val (l1, l2) = game.displayMatchup(brand)
        val title = if (l2 != null) "$l1 ${game.matchupSeparator(brand)} $l2" else l1
        val sub = listOfNotNull(
            if (isLive) brand.stubWord("live") else brand.phoneWord("countdown_kickoff"),
            game.competitionShort ?: game.competition,
            game.broadcaster ?: game.channel.name.takeIf { it.isNotBlank() },
        ).joinToString(" · ")

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_GAME, game.tvgId)
        }
        val openPi = PendingIntent.getActivity(
            context,
            NOTIF_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = Intent(context, StopReceiver::class.java).apply { action = ACTION_STOP }
        val stopPi = PendingIntent.getBroadcast(
            context,
            NOTIF_ID + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(sub)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setColor(V3Tokens.ColourHex.RED.toInt())
            .setContentIntent(openPi)
            .addAction(0, "Dismiss", stopPi)

        if (!isLive && kickoff != null && kickoff.isAfter(now)) {
            builder.setWhen(kickoff.toEpochMilli())
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { nm.notify(NOTIF_ID, builder.build()) }
    }

    fun stop(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIF_ID)
    }

    class StopReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            stop(context)
        }
    }
}
