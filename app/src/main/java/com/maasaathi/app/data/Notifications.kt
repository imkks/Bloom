package com.maasaathi.app.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.maasaathi.app.MainActivity
import com.maasaathi.app.R
import com.maasaathi.app.widget.WidgetRefreshWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Notifications: permission flow, weekly-anniversary guard + worker,
 * boot re-arm, and the posting helper other lanes should use.
 *
 * POST_NOTIFICATIONS is a runtime permission on Android 13+; Bloom
 * previously declared it but never requested it, so reminders silently
 * never appeared. The request now happens at the moment the user turns
 * reminders on (Settings toggle / "Allow notifications" row, and the end
 * of onboarding) with discreet copy, and denial is graceful: the toggle
 * stays as the user set it, Settings explains notifications are off in
 * system settings, and posting simply no-ops until permission exists.
 *
 * API for other lanes (appointment / supplement reminders):
 * ```
 * BloomNotifications.postAppointmentReminder(context, title, body,
 *     discreet = profile.discreetNotifications, hindi = profile.hindi,
 *     stableId = appointment.id)   // returns true if actually posted
 * BloomNotifications.postSupplementReminder(context, discreet, hindi)
 * BloomNotifications.hasPermission(context)
 * ```
 * Both respect discreet mode (generic lock-screen text) and never throw
 * when permission is missing. Scheduling those reminders (exact time,
 * WorkManager) belongs to the owning lane; this helper only posts.
 */
object BloomNotifications {
    const val CHANNEL_DAILY = "daily_reminder"
    const val CHANNEL_ANNIVERSARY = "weekly_anniversary"
    const val CHANNEL_REMINDERS = "reminders"

    const val ID_DAILY = 1001
    const val ID_ANNIVERSARY = 1002
    private const val ID_APPOINTMENT_BASE = 2000
    private const val ID_SUPPLEMENT = 3001

    fun hasPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /** True only if the notification was actually handed to the system. */
    fun post(
        context: Context,
        channelId: String,
        channelName: String,
        notificationId: Int,
        title: String,
        body: String
    ): Boolean {
        if (!hasPermission(context)) return false
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("route", "Today")
        }
        val pending = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        return try {
            manager.notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postDailyReminder(context: Context, discreet: Boolean, hindi: Boolean): Boolean {
        val title: String
        val body: String
        if (discreet) {
            title = "Bloom"
            body = if (hindi) "आज का एक छोटा काम बाकी है। ऐप खोलकर देखें।"
            else "One small thing for today. Open Bloom to see."
        } else {
            title = if (hindi) "Bloom — आज का काम" else "Bloom — today"
            body = if (hindi) "अपनी गोली और अगली जाँच की तैयारी देखें।"
            else "Check your supplements and get ready for your next check-up."
        }
        return post(context, CHANNEL_DAILY, "Daily reminder", ID_DAILY, title, body)
    }

    /** Weekly anniversary: [displayWeek] is the week beginning today. */
    fun postAnniversary(
        context: Context, displayWeek: Int, discreet: Boolean, hindi: Boolean
    ): Boolean {
        val title: String
        val body: String
        if (discreet) {
            title = "Bloom"
            body = if (hindi) "इस हफ़्ते की नई जानकारी तैयार है। ऐप खोलकर देखें।"
            else "Something new for this week. Open Bloom to see."
        } else {
            title = if (hindi) "Bloom — हफ़्ता $displayWeek शुरू"
            else "Bloom — week $displayWeek begins"
            body = if (hindi)
                "आपका हफ़्ता $displayWeek आज से शुरू होता है। देखें इस हफ़्ते शिशु और आपमें क्या नया है।"
            else
                "Week $displayWeek begins today. See what is new for your baby and you this week."
        }
        return post(
            context, CHANNEL_ANNIVERSARY, "Weekly update",
            ID_ANNIVERSARY, title, body
        )
    }

    /** For the appointments lane. [stableId] keeps one notification per
     *  appointment (re-posting replaces, never stacks). */
    fun postAppointmentReminder(
        context: Context,
        title: String,
        body: String,
        discreet: Boolean,
        hindi: Boolean,
        stableId: Long = 0
    ): Boolean {
        val safeTitle = if (discreet) "Bloom" else title
        val safeBody = if (discreet) {
            if (hindi) "कल का एक काम याद रखें। ऐप खोलकर देखें।"
            else "A reminder for tomorrow. Open Bloom to see."
        } else body
        val id = ID_APPOINTMENT_BASE + (stableId and 0x3FF).toInt()
        return post(context, CHANNEL_REMINDERS, "Reminders", id, safeTitle, safeBody)
    }

    /** For the supplements lane. */
    fun postSupplementReminder(
        context: Context, discreet: Boolean, hindi: Boolean
    ): Boolean {
        val title = if (discreet) "Bloom"
        else if (hindi) "Bloom — गोली का समय" else "Bloom — supplement time"
        val body = when {
            discreet && hindi -> "आज का एक छोटा काम बाकी है। ऐप खोलकर देखें।"
            discreet -> "One small thing for today. Open Bloom to see."
            hindi -> "आज की आयरन/फोलिक एसिड गोली लेना याद रखें।"
            else -> "Remember today's iron / folic acid supplement."
        }
        return post(context, CHANNEL_REMINDERS, "Reminders", ID_SUPPLEMENT, title, body)
    }

    /** Deep link to Bloom's system notification settings (denial recovery). */
    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) { }
        }
    }
}

/**
 * Compose helper: returns a lambda that requests POST_NOTIFICATIONS
 * (no-op reporting `true` below Android 13, where it is install-time).
 * Call it at the reminder-enable moment, never cold on launch.
 */
@Composable
fun rememberNotificationPermissionRequester(
    onResult: (granted: Boolean) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onResult(granted) }
    return remember(launcher) {
        {
            if (Build.VERSION.SDK_INT >= 33) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onResult(true)
            }
        }
    }
}

/**
 * Weekly-anniversary guard matrix (legacy spec, map §5). All must hold:
 * enabled; local hour 8–23; not already notified today; not the
 * reference (first-run) day; LMP set; baby not born; elapsed days since
 * LMP is an exact week anniversary with 0 ≤ elapsed < 294 (weeks 0–41).
 */
object AnniversaryGuard {
    fun displayWeekOrNull(
        enabled: Boolean,
        hourOfDay: Int,
        todayEpochDay: Long,
        lastNotificationEpochDay: Long?,
        referenceEpochDay: Long?,
        lmpEpochDay: Long?,
        babyBorn: Boolean
    ): Int? {
        if (!enabled) return null
        if (hourOfDay !in 8..23) return null
        if (lastNotificationEpochDay == todayEpochDay) return null
        if (referenceEpochDay != null && referenceEpochDay == todayEpochDay) return null
        if (lmpEpochDay == null) return null
        if (babyBorn) return null
        val elapsed = todayEpochDay - lmpEpochDay
        if (elapsed < 0 || elapsed >= 294) return null
        if (elapsed % 7L != 0L) return null
        return (elapsed / 7).toInt() + 1 // display week beginning today
    }
}

/**
 * Daily 09:00-local check; the guard decides whether today is an exact
 * week anniversary. WorkManager periodic work survives reboot on its
 * own; the boot receiver re-arms it anyway so the 09:00 anchor and the
 * widget midnight refresh are restored promptly after an update/boot.
 */
class AnniversaryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val store = ProfileStore(applicationContext)
        val profile = store.profile.first()
        val today = LocalDate.now()
        val lmp = profile.dueDateEpochDay?.let { it - PregnancyMath.FULL_TERM_DAYS }
        val week = AnniversaryGuard.displayWeekOrNull(
            enabled = profile.remindersEnabled && profile.anniversaryEnabled,
            hourOfDay = LocalTime.now().hour,
            todayEpochDay = today.toEpochDay(),
            lastNotificationEpochDay = profile.lastAnniversaryEpochDay,
            referenceEpochDay = profile.firstSeenEpochDay,
            lmpEpochDay = lmp,
            babyBorn = profile.babyBirthdayEpochMs != null
        )
        if (week != null) {
            val posted = BloomNotifications.postAnniversary(
                applicationContext, week,
                discreet = profile.discreetNotifications,
                hindi = profile.hindi
            )
            // Stamp only when actually shown, so granting permission
            // later the same anniversary day can still notify.
            if (posted) {
                store.update(
                    { it.copy(lastAnniversaryEpochDay = today.toEpochDay()) },
                    profile
                )
            }
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "weekly_anniversary"

        fun schedule(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(UNIQUE_NAME)
                return
            }
            val now = LocalDateTime.now()
            var next = now.toLocalDate().atTime(9, 0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val delayMinutes = java.time.Duration.between(now, next).toMinutes()
                .coerceAtLeast(1)
            val request = PeriodicWorkRequestBuilder<AnniversaryWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .build()
            wm.enqueueUniquePeriodicWork(
                UNIQUE_NAME, ExistingPeriodicWorkPolicy.UPDATE, request
            )
        }
    }
}

/**
 * Re-arms reminder/anniversary/widget work after reboot.
 * RECEIVE_BOOT_COMPLETED is the standard, Play-allowed permission for
 * exactly this; Bloom requests nothing else for it and the receiver
 * only reschedules local work (no data leaves the device).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val profile = ProfileStore(context).profile.first()
                if (profile.onboarded) {
                    ReminderWorker.schedule(
                        context, profile.remindersEnabled,
                        profile.discreetNotifications, profile.hindi
                    )
                    AnniversaryWorker.schedule(
                        context,
                        profile.remindersEnabled && profile.anniversaryEnabled
                    )
                }
                WidgetRefreshWorker.schedule(context)
            } catch (_: Exception) {
                // WorkManager periodic work persists across reboot anyway.
            } finally {
                pending.finish()
            }
        }
    }
}
