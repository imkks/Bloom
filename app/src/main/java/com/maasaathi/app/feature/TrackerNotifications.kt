package com.maasaathi.app.feature

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.maasaathi.app.MainActivity
import com.maasaathi.app.R

/**
 * Ongoing notifications for the live counters (Lane A parity).
 * Channel `inProgress` (low importance, like the original), notification
 * IDs 2 = contractions, 3 = kicks. Tap reopens Bloom on the counter
 * (MainActivity reads the "route" extra). When discreet notifications are
 * on, the text stays generic. If POST_NOTIFICATIONS is not granted the
 * notification simply does not show; counting is unaffected.
 */
object TrackerNotifications {
    const val CHANNEL = "inProgress"
    const val ID_CONTRACTIONS = 2
    const val ID_KICKS = 3
    const val EXTRA_ROUTE = "route"

    fun showKicks(context: Context, count: Int, hindi: Boolean, discreet: Boolean) {
        val title: String
        val body: String
        if (discreet) {
            title = "Bloom"
            body = if (hindi) "गिनती चल रही है। ऐप खोलकर देखें।"
            else "Counting is in progress. Open Bloom to see."
        } else {
            title = if (hindi) "शिशु की हलचल" else "Baby movements"
            body = if (hindi) "अब तक $count हलचल गिनी गईं।"
            else "$count movements counted so far."
        }
        show(context, ID_KICKS, title, body, Route.Movement)
    }

    fun showContractions(context: Context, hindi: Boolean, discreet: Boolean) {
        val title: String
        val body: String
        if (discreet) {
            title = "Bloom"
            body = if (hindi) "समय नोट हो रहा है। ऐप खोलकर देखें।"
            else "Timing is in progress. Open Bloom to see."
        } else {
            title = if (hindi) "प्रसव दर्द का समय" else "Contraction timer"
            body = if (hindi) "सत्र चल रहा है। ऐप खोलकर समय देखें।"
            else "Session in progress. Open Bloom to see the timing."
        }
        show(context, ID_CONTRACTIONS, title, body, Route.Contractions)
    }

    fun cancelKicks(context: Context) = cancel(context, ID_KICKS)
    fun cancelContractions(context: Context) = cancel(context, ID_CONTRACTIONS)

    private fun show(
        context: Context,
        id: Int,
        title: String,
        body: String,
        route: Route
    ) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL, "Counting in progress", NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Shows while a Bloom counter is running" }
        manager.createNotificationChannel(channel)
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_ROUTE, route.name)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted; counter keeps working silently.
        }
    }

    private fun cancel(context: Context, id: Int) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(id)
    }
}
