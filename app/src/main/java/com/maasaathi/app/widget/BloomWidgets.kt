package com.maasaathi.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.widget.RemoteViews
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.maasaathi.app.MainActivity
import com.maasaathi.app.R
import com.maasaathi.app.content.weekGuideFor
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.ProfileStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Home-screen widgets: Linear 2x1 + Circular 2x2.
 *
 * Implementation choice: classic AppWidgetProvider + RemoteViews, NOT
 * Glance. Glance would add a new dependency (glance-appwidget) whose
 * resolution through the build proxy is unverified, and RemoteViews
 * covers everything these two widgets show (text, linear progress, a
 * ring bitmap drawn in code) with zero new dependencies and API 26+
 * support (the legacy Glance widgets were API 31+ only). If a future
 * lane wants Glance, the state logic below is pure and reusable.
 *
 * Content: display week + day-in-week, baby-size (fruit) line from the
 * existing week guide, days left, progress through 280 days. States:
 * no date set, baby born, overdue (past due date, honest copy, no
 * alarm), and active. Click opens Bloom. A midnight (00:15) worker
 * refreshes placed widgets and re-arms itself; boot re-arms it too.
 * Widget text follows the in-app language choice (EN default, HI).
 */

/** Pure widget state (JVM-testable). */
sealed interface WidgetState {
    data object NoDate : WidgetState
    data object Born : WidgetState
    data class Active(
        val displayWeek: Int,
        val dayInWeek: Int, // 1..7 within the display week
        val daysLeft: Long,
        val progress: Float // 0..1 through 280 days
    ) : WidgetState
    data class Overdue(
        val displayWeek: Int,
        val daysOverdue: Long,
        val progress: Float
    ) : WidgetState
}

object WidgetStateLogic {
    fun compute(
        dueDateEpochDay: Long?,
        babyBorn: Boolean,
        todayEpochDay: Long
    ): WidgetState {
        if (babyBorn) return WidgetState.Born
        if (dueDateEpochDay == null) return WidgetState.NoDate
        val lmp = dueDateEpochDay - PregnancyMath.FULL_TERM_DAYS
        val elapsed = todayEpochDay - lmp
        if (elapsed < 0) return WidgetState.NoDate
        val progress = (elapsed.toFloat() / PregnancyMath.FULL_TERM_DAYS)
            .coerceIn(0f, 1f)
        val displayWeek = (elapsed / 7).toInt() + 1
        val daysLeft = dueDateEpochDay - todayEpochDay
        return if (daysLeft < 0) {
            WidgetState.Overdue(displayWeek, -daysLeft, progress)
        } else {
            WidgetState.Active(
                displayWeek = displayWeek,
                dayInWeek = (elapsed % 7).toInt() + 1,
                daysLeft = daysLeft,
                progress = progress
            )
        }
    }
}

private data class WidgetText(
    val title: String,
    val subtitle: String,
    val footer: String,
    val progressPercent: Int
)

private fun widgetText(state: WidgetState, hindi: Boolean): WidgetText =
    when (state) {
        is WidgetState.NoDate -> WidgetText(
            title = "Bloom",
            subtitle = if (hindi) "अपनी तारीख़ जोड़ें" else "Add your date",
            footer = if (hindi) "ऐप खोलकर शुरू करें" else "Open Bloom to begin",
            progressPercent = 0
        )
        is WidgetState.Born -> WidgetText(
            title = if (hindi) "शिशु आ गया 🌸" else "Baby is here 🌸",
            subtitle = if (hindi) "बधाई हो!" else "Congratulations!",
            footer = if (hindi) "Bloom खोलें" else "Open Bloom",
            progressPercent = 100
        )
        is WidgetState.Active -> {
            val guide = weekGuideFor(state.displayWeek)
            WidgetText(
                title = if (hindi) "हफ़्ता ${state.displayWeek} · दिन ${state.dayInWeek}"
                else "Week ${state.displayWeek} · Day ${state.dayInWeek}",
                subtitle = if (hindi) guide.babySizeHi else guide.babySizeEn,
                footer = when {
                    state.daysLeft == 0L ->
                        if (hindi) "संभावित तारीख़ आज है" else "Due date is today"
                    state.daysLeft == 1L ->
                        if (hindi) "1 दिन बाकी" else "1 day to go"
                    else ->
                        if (hindi) "${state.daysLeft} दिन बाकी"
                        else "${state.daysLeft} days to go"
                },
                progressPercent = (state.progress * 100).toInt().coerceIn(0, 100)
            )
        }
        is WidgetState.Overdue -> {
            val guide = weekGuideFor(state.displayWeek)
            WidgetText(
                title = if (hindi) "हफ़्ता ${state.displayWeek}" else "Week ${state.displayWeek}",
                subtitle = if (hindi) guide.babySizeHi else guide.babySizeEn,
                footer = if (hindi)
                    "संभावित तारीख़ बीत गई — अपनी दाई/डॉक्टर के संपर्क में रहें"
                else
                    "Past the due date — stay in touch with your midwife or doctor",
                progressPercent = 100
            )
        }
    }

/** Ring bitmap for the circular widget (progress arc + track). */
internal fun ringBitmap(progress: Float, sizePx: Int = 360): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val stroke = sizePx * 0.09f
    val inset = stroke / 2 + sizePx * 0.02f
    val rect = RectF(inset, inset, sizePx - inset, sizePx - inset)
    val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        color = 0xFFE7DCCB.toInt()
        strokeCap = Paint.Cap.ROUND
    }
    val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        color = 0xFF7A9B57.toInt() // Bloom sage
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawArc(rect, 0f, 360f, false, track)
    val sweep = 360f * progress.coerceIn(0f, 1f)
    if (sweep > 0f) canvas.drawArc(rect, -90f, sweep, false, arc)
    return bitmap
}

abstract class BloomWidgetProvider(private val circular: Boolean) :
    AppWidgetProvider() {

    override fun onUpdate(
        context: Context, manager: AppWidgetManager, ids: IntArray
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val profile = ProfileStore(context).profile.first()
                val state = WidgetStateLogic.compute(
                    dueDateEpochDay = profile.dueDateEpochDay,
                    babyBorn = profile.babyBirthdayEpochMs != null,
                    todayEpochDay = LocalDate.now().toEpochDay()
                )
                val text = widgetText(state, profile.hindi)
                for (id in ids) {
                    manager.updateAppWidget(id, buildViews(context, text, state))
                }
            } catch (_: Exception) {
                // A widget must never crash the launcher; next refresh retries.
            } finally {
                pending.finish()
            }
        }
    }

    override fun onEnabled(context: Context) {
        WidgetRefreshWorker.schedule(context)
    }

    private fun buildViews(
        context: Context, text: WidgetText, state: WidgetState
    ): RemoteViews {
        val layout = if (circular) R.layout.widget_circular else R.layout.widget_linear
        val views = RemoteViews(context.packageName, layout)
        views.setTextViewText(R.id.widget_title, text.title)
        views.setTextViewText(R.id.widget_subtitle, text.subtitle)
        views.setTextViewText(R.id.widget_footer, text.footer)
        if (circular) {
            val progress = when (state) {
                is WidgetState.Active -> state.progress
                is WidgetState.Overdue -> state.progress
                is WidgetState.Born -> 1f
                is WidgetState.NoDate -> 0f
            }
            views.setImageViewBitmap(R.id.widget_ring, ringBitmap(progress))
            val center = when (state) {
                is WidgetState.Active -> state.displayWeek.toString()
                is WidgetState.Overdue -> state.displayWeek.toString()
                is WidgetState.Born -> "🌸"
                is WidgetState.NoDate -> "🌱"
            }
            views.setTextViewText(R.id.widget_center, center)
        } else {
            views.setProgressBar(R.id.widget_progress, 100, text.progressPercent, false)
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("widget_source", if (circular) "circular" else "linear")
            // Widget shows today at a glance; land on Today, not wherever
            // the app was left. Extra key matches TrackerNotifications.
            putExtra("route", "Today")
        }
        val pending = PendingIntent.getActivity(
            context, if (circular) 2 else 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pending)
        return views
    }
}

class LinearWidgetProvider : BloomWidgetProvider(circular = false)
class CircularWidgetProvider : BloomWidgetProvider(circular = true)

/** Refreshes placed widgets shortly after midnight, then re-arms. */
class WidgetRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        refreshAll(applicationContext)
        schedule(applicationContext)
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "widget_midnight_update"

        fun schedule(context: Context) {
            val now = LocalDateTime.now()
            var next = now.toLocalDate().plusDays(1).atTime(0, 15)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val delay = Duration.between(now, next).toMinutes().coerceAtLeast(1)
            val request = OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
                .setInitialDelay(delay, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_NAME, ExistingWorkPolicy.REPLACE, request
            )
        }

        /** Ask both providers to redraw (no-op when none are placed). */
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            for (cls in listOf(
                LinearWidgetProvider::class.java,
                CircularWidgetProvider::class.java
            )) {
                val ids = manager.getAppWidgetIds(ComponentName(context, cls))
                if (ids.isEmpty()) continue
                val intent = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
