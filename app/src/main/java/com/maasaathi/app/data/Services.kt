package com.maasaathi.app.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.maasaathi.app.MainActivity
import com.maasaathi.app.R
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Text-to-speech with graceful fallback. Never crashes if no engine/voice exists. */
class Speaker(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
            }
        } catch (_: Exception) {
            tts = null
        }
    }

    /** English voice by default (device English locale if set); Hindi only
     *  when the user chose Hindi. */
    fun speak(text: String, hindi: Boolean): Boolean {
        val engine = tts ?: return false
        if (!ready) return false
        return try {
            val locale = if (hindi) Locale("hi")
                else Locale.getDefault().takeIf { it.language == "en" } ?: Locale.ENGLISH
            val result = engine.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                // Fall back to default voice rather than failing silently in UI.
                engine.setLanguage(Locale.getDefault())
            }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bloom")
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stop() {
        try { tts?.stop() } catch (_: Exception) { }
    }

    fun shutdown() {
        try { tts?.shutdown() } catch (_: Exception) { }
    }
}

/** Opens the dialler (ACTION_DIAL) so no CALL_PHONE permission is needed. */
fun dialIntent(phone: String): Intent =
    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}"))

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val discreet = inputData.getBoolean(KEY_DISCREET, true)
        val hindi = inputData.getBoolean(KEY_HINDI, false) // English-first default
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
        showNotification(applicationContext, title, body)
        return Result.success()
    }

    companion object {
        const val KEY_DISCREET = "discreet"
        const val KEY_HINDI = "hindi"
        private const val CHANNEL = "daily_reminder"

        fun schedule(context: Context, enabled: Boolean, discreet: Boolean, hindi: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork("daily_reminder")
                return
            }
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInputData(workDataOf(KEY_DISCREET to discreet, KEY_HINDI to hindi))
                .build()
            wm.enqueueUniquePeriodicWork(
                "daily_reminder", ExistingPeriodicWorkPolicy.UPDATE, request
            )
        }

        private fun showNotification(context: Context, title: String, body: String) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL, "Daily reminder", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Gentle daily reminder from Bloom" }
            manager.createNotificationChannel(channel)
            val intent = Intent(context, MainActivity::class.java)
            val pending = android.app.PendingIntent.getActivity(
                context, 0, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                    android.app.PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()
            try {
                manager.notify(1001, notification)
            } catch (_: SecurityException) {
                // POST_NOTIFICATIONS not granted; reminder simply does not show.
            }
        }
    }
}
