package com.maasaathi.app.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.maasaathi.app.MainActivity
import com.maasaathi.app.R
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * On-device appointment reminders via one-time WorkManager work.
 * WorkManager timing is approximate (the system may defer it to save
 * battery), so the UI says "around" the chosen time — never exact.
 * Discreet mode keeps pregnancy details off the lock screen, matching
 * the daily reminder in Services.kt. No network, no exact-alarm
 * permission.
 */
class AppointmentReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val discreet = inputData.getBoolean(KEY_DISCREET, true)
        val hindi = inputData.getBoolean(KEY_HINDI, false)
        val apptTitle = inputData.getString(KEY_TITLE).orEmpty()
        val place = inputData.getString(KEY_PLACE).orEmpty()
        val timeText = inputData.getString(KEY_TIME).orEmpty()
        val id = inputData.getLong(KEY_ID, 0L)

        val title: String
        val body: String
        if (discreet) {
            title = "Bloom"
            body = if (hindi) "आपकी एक मुलाक़ात आने वाली है। ऐप खोलकर देखें।"
                else "You have something coming up. Open Bloom to see."
        } else {
            title = apptTitle.ifBlank { if (hindi) "मुलाक़ात" else "Appointment" }
            body = listOf(timeText, place).filter { it.isNotBlank() }.joinToString(" · ")
                .ifBlank {
                    if (hindi) "आपकी मुलाक़ात आने वाली है।"
                    else "Your appointment is coming up."
                }
        }
        showNotification(applicationContext, title, body, id)
        return Result.success()
    }

    companion object {
        private const val CHANNEL = "appointments"
        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_PLACE = "place"
        private const val KEY_TIME = "time"
        private const val KEY_DISCREET = "discreet"
        private const val KEY_HINDI = "hindi"

        private fun workName(appointmentId: Long) = "appointment_$appointmentId"

        /**
         * (Re)schedule the reminder for [appointment]; cancels any
         * previous one. No-ops (after cancelling) when reminders are
         * off, none was chosen, or the moment has already passed.
         */
        fun schedule(
            context: Context,
            appointment: UserAppointment,
            remindersEnabled: Boolean,
            discreet: Boolean,
            hindi: Boolean
        ) {
            val wm = WorkManager.getInstance(context)
            if (!remindersEnabled || appointment.done) {
                wm.cancelUniqueWork(workName(appointment.id))
                return
            }
            val delayMs = appointmentReminderDelayMs(
                appointment, LocalDateTime.now(), ZoneId.systemDefault()
            )
            if (delayMs == null) {
                wm.cancelUniqueWork(workName(appointment.id))
                return
            }
            val minutes = appointment.timeMinutes ?: (9 * 60)
            val timeText = "%d:%02d".format(minutes / 60, minutes % 60)
            val request = OneTimeWorkRequestBuilder<AppointmentReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        KEY_ID to appointment.id,
                        KEY_TITLE to appointment.title,
                        KEY_PLACE to appointment.place,
                        KEY_TIME to timeText,
                        KEY_DISCREET to discreet,
                        KEY_HINDI to hindi
                    )
                )
                .build()
            wm.enqueueUniqueWork(
                workName(appointment.id), ExistingWorkPolicy.REPLACE, request
            )
        }

        fun cancel(context: Context, appointmentId: Long) {
            WorkManager.getInstance(context).cancelUniqueWork(workName(appointmentId))
        }

        /** Cancel every appointment reminder (stop / pause / delete-all). */
        fun cancelAll(context: Context, appointmentIds: List<Long>) {
            val wm = WorkManager.getInstance(context)
            appointmentIds.forEach { wm.cancelUniqueWork(workName(it)) }
        }

        private fun showNotification(
            context: Context, title: String, body: String, appointmentId: Long
        ) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL, "Appointment reminders", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Reminders for appointments you added in Bloom" }
            manager.createNotificationChannel(channel)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("route", "Appointments")
            }
            val pending = PendingIntent.getActivity(
                context, (2000 + (appointmentId % 1000)).toInt(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()
            try {
                manager.notify((2000 + (appointmentId % 1000)).toInt(), notification)
            } catch (_: SecurityException) {
                // POST_NOTIFICATIONS not granted; reminder simply does not show.
            }
        }
    }
}
