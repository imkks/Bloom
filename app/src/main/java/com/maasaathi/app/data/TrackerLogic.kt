package com.maasaathi.app.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max

/**
 * Pure tracker logic for Lane A parity (kicks, contractions, weight).
 * No Android dependencies: every rule here is unit-tested on the JVM.
 *
 * Clinical honesty: this file encodes NO warning thresholds. The kick goal
 * of 10 is a counting milestone only (never proof of safety, never an
 * auto-complete), and there is deliberately no 5-1-1 / frequency rule for
 * contractions. Adding either would be a clinical decision, not parity.
 * Weight bands are draft content pending clinical review.
 */
object KickLogic {
    const val GOAL = 10
    const val STALE_MS = 23L * 60 * 60 * 1000

    enum class GoalState { IN_PROGRESS, GOAL_REACHED }

    /** Goal is a milestone, not a finish line: session stays open either way. */
    fun goalState(count: Int): GoalState =
        if (count >= GOAL) GoalState.GOAL_REACHED else GoalState.IN_PROGRESS

    fun progressFraction(count: Int): Float =
        (count.coerceIn(0, GOAL).toFloat() / GOAL)

    sealed interface Recovery {
        data class Resume(val session: MovementSession) : Recovery
        /** Elapsed past 23h: cap the end at start+23h and close, do not resume. */
        data class CapAndClose(val session: MovementSession) : Recovery
        data object None : Recovery
    }

    /**
     * Orphaned-session recovery (process death / forgotten counter).
     * Picks the latest in-progress session; older in-progress rows are
     * returned via [staleOrphans] so the caller can close them too.
     */
    fun recover(openSessions: List<MovementSession>, nowMs: Long): Recovery {
        val latest = openSessions.filter { it.inProgress }
            .maxByOrNull { it.startEpochMs } ?: return Recovery.None
        return if (nowMs - latest.startEpochMs > STALE_MS) {
            Recovery.CapAndClose(
                latest.copy(
                    endEpochMs = latest.startEpochMs + STALE_MS,
                    inProgress = false
                )
            )
        } else {
            Recovery.Resume(latest)
        }
    }

    /** In-progress rows that are not the one being resumed; close them capped. */
    fun staleOrphans(
        openSessions: List<MovementSession>,
        keepId: Long?,
        nowMs: Long
    ): List<MovementSession> = openSessions
        .filter { it.inProgress && it.id != keepId }
        .map { s ->
            val cap = s.startEpochMs + STALE_MS
            s.copy(
                endEpochMs = minOf(max(s.endEpochMs ?: s.startEpochMs, s.startEpochMs), cap),
                inProgress = false
            )
        }

    data class TodaySummary(val kicks: Int, val minutes: Long, val sessions: Int)

    /** Sum of kicks and whole minutes (truncated per session) starting today. */
    fun todaySummary(
        sessions: List<MovementSession>,
        today: LocalDate,
        zone: ZoneId,
        nowMs: Long
    ): TodaySummary {
        val todays = sessions.filter {
            java.time.Instant.ofEpochMilli(it.startEpochMs).atZone(zone).toLocalDate() == today
        }
        val minutes = todays.sumOf { s ->
            val end = if (s.inProgress) nowMs else (s.endEpochMs ?: s.startEpochMs)
            max(0L, end - s.startEpochMs) / 60_000
        }
        return TodaySummary(todays.sumOf { it.count }, minutes, todays.size)
    }

    /**
     * Gestational week of a session start, original rule:
     * clamp(days(LMP -> date) / 7, 1, 42); 0 when no due date is known.
     */
    fun gestationalWeek(startEpochMs: Long, dueDate: LocalDate?, zone: ZoneId): Int {
        if (dueDate == null) return 0
        val lmp = PregnancyMath.lmpFromDueDate(dueDate)
        val date = java.time.Instant.ofEpochMilli(startEpochMs).atZone(zone).toLocalDate()
        val days = java.time.temporal.ChronoUnit.DAYS.between(lmp, date)
        return (days / 7).toInt().coerceIn(1, 42)
    }

    /** Completed records grouped by gestational week, newest week first. */
    fun groupByWeek(
        sessions: List<MovementSession>,
        dueDate: LocalDate?,
        zone: ZoneId
    ): Map<Int, List<MovementSession>> = sessions
        .filter { !it.inProgress }
        .groupBy { gestationalWeek(it.startEpochMs, dueDate, zone) }
        .toSortedMap(compareByDescending { it })
        .mapValues { (_, v) -> v.sortedByDescending { it.startEpochMs } }

    enum class ManualError { COUNT, ORDER, FUTURE, TOO_LONG }

    /**
     * Manual add/edit validation. Original enforced first <= last; we also
     * reject implausible counts, future starts, and spans over the 23h cap.
     */
    fun validateManual(
        count: Int,
        fromMs: Long,
        toMs: Long,
        nowMs: Long
    ): ManualError? = when {
        count !in 1..999 -> ManualError.COUNT
        fromMs > toMs -> ManualError.ORDER
        fromMs > nowMs -> ManualError.FUTURE
        toMs - fromMs > STALE_MS -> ManualError.TOO_LONG
        else -> null
    }

    /** Elapsed label: MM:SS under an hour, else H:MM:SS. */
    fun formatElapsed(totalSec: Long): String {
        val s = max(0L, totalSec)
        return if (s < 3600) "%d:%02d".format(s / 60, s % 60)
        else "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
    }
}

object ContractionLogic {
    const val STALE_MS = 3L * 60 * 60 * 1000
    const val CHART_BARS = 12

    sealed interface Recovery {
        /** Session is live (contracting or resting); resume it. */
        data class Resume(val session: ContractionSession) : Recovery
        /** Latest activity missing / in the future / older than 3h: delete. */
        data class Discard(val session: ContractionSession) : Recovery
        data object None : Recovery
    }

    /**
     * Stale cleanup on entry, original rule: a persisted open session whose
     * latest contraction is missing, starts in the future, or started more
     * than 3h ago is deleted with its events. Otherwise it resumes, which
     * is also the process-death recovery path.
     */
    fun recover(
        openSessions: List<ContractionSession>,
        eventsBySession: Map<Long, List<ContractionEvent>>,
        nowMs: Long
    ): Pair<Recovery, List<ContractionSession>> {
        val open = openSessions.filter { it.endEpochMs == null }
            .sortedByDescending { it.startEpochMs }
        if (open.isEmpty()) return Recovery.None to emptyList()
        val latest = open.first()
        val others = open.drop(1) // orphaned duplicates: always discard
        val events = eventsBySession[latest.id].orEmpty()
        val lastStart = events.maxOfOrNull { it.startEpochMs }
        val stale = lastStart == null || lastStart > nowMs || nowMs - lastStart > STALE_MS
        return if (stale) Recovery.Discard(latest) to others
        else Recovery.Resume(latest) to others
    }

    data class Bar(val durationSec: Long, val restSec: Long) {
        val totalSec: Long get() = durationSec + restSec
    }

    /**
     * Last-12 chart data, zero-padded to 12 slots. Bar = contraction
     * duration; stacked segment = rest until the next start (for the last,
     * rest-so-far while resting, else 0). An open contraction counts its
     * duration up to [nowMs].
     */
    fun chartBars(events: List<ContractionEvent>, nowMs: Long): List<Bar> {
        val sorted = events.sortedBy { it.startEpochMs }.takeLast(CHART_BARS)
        val bars = sorted.mapIndexed { i, e ->
            val end = e.endEpochMs ?: nowMs
            val duration = max(0L, end - e.startEpochMs) / 1000
            val rest = when {
                i + 1 < sorted.size ->
                    max(0L, sorted[i + 1].startEpochMs - (e.endEpochMs ?: e.startEpochMs)) / 1000
                e.endEpochMs != null -> max(0L, nowMs - e.endEpochMs) / 1000
                else -> 0L
            }
            Bar(duration, rest)
        }
        return List(CHART_BARS - bars.size) { Bar(0, 0) } + bars
    }

    /** Chart y-axis maximum: tallest stack x 1.2, at least 30 seconds. */
    fun chartYMaxSec(bars: List<Bar>): Double =
        max(30.0, (bars.maxOfOrNull { it.totalSec } ?: 0L) * 1.2)

    data class SessionGroup(
        val session: ContractionSession,
        val events: List<ContractionEvent> // newest first, for display
    )

    /** History grouped by session, newest session first. */
    fun groupSessions(
        sessions: List<ContractionSession>,
        events: List<ContractionEvent>
    ): List<SessionGroup> {
        val bySession = events.groupBy { it.sessionId }
        return sessions
            .sortedByDescending { it.startEpochMs }
            .map { s ->
                SessionGroup(
                    s,
                    bySession[s.id].orEmpty().sortedByDescending { it.startEpochMs }
                )
            }
            .filter { it.events.isNotEmpty() }
    }

    /** Rest after [event] within its session (next start - this end), or null. */
    fun restAfterSec(event: ContractionEvent, sessionEvents: List<ContractionEvent>): Long? {
        val end = event.endEpochMs ?: return null
        val next = sessionEvents.filter { it.startEpochMs > event.startEpochMs }
            .minByOrNull { it.startEpochMs } ?: return null
        return max(0L, next.startEpochMs - end) / 1000
    }

    fun durationSec(event: ContractionEvent, nowMs: Long): Long =
        max(0L, (event.endEpochMs ?: nowMs) - event.startEpochMs) / 1000

    /** Timer label: minutes uncapped, M:SS. */
    fun formatTimer(totalSec: Long): String {
        val s = max(0L, totalSec)
        return "%d:%02d".format(s / 60, s % 60)
    }
}

/**
 * Weight intelligence. BMI categories use the original cutoffs exactly as
 * coded (18.5 / 24.9 / 29.9 — note 24.9 and 29.9, not the textbook
 * 25 / 30). Gain bands are the original per-week tables (weeks 0..42,
 * identical for all categories through week 13, weeks 41-42 = week 40),
 * extracted as constants. DRAFT content: pending clinical review.
 */
object WeightLogic {
    const val LB_PER_KG = 2.20462
    const val FT_PER_M = 3.28084

    fun kgToLb(kg: Double): Double = kg * LB_PER_KG
    fun lbToKg(lb: Double): Double = lb / LB_PER_KG
    fun cmToIn(cm: Double): Double = cm / 2.54
    fun inToCm(inches: Double): Double = inches * 2.54
    fun ftToM(ft: Double): Double = ft / FT_PER_M

    enum class BmiCategory { UNDER, NORMAL, OVER, OBESE }

    fun bmi(weightKg: Double, heightCm: Double): Double? {
        if (weightKg <= 0 || heightCm <= 0) return null
        val m = heightCm / 100.0
        return weightKg / (m * m)
    }

    fun category(bmi: Double): BmiCategory = when {
        bmi < 18.5 -> BmiCategory.UNDER
        bmi < 24.9 -> BmiCategory.NORMAL
        bmi < 29.9 -> BmiCategory.OVER
        else -> BmiCategory.OBESE
    }

    data class GainBand(val minKg: Double, val maxKg: Double) {
        val midpointKg: Double get() = (minKg + maxKg) / 2.0
    }

    // Weeks 0..13, identical for every category.
    private val EARLY: List<GainBand> = listOf(
        0.0 to 0.0, 0.0 to 0.0, 0.04 to 0.2, 0.08 to 0.3, 0.1 to 0.5,
        0.2 to 0.7, 0.2 to 0.8, 0.2 to 1.0, 0.3 to 1.2, 0.3 to 1.3,
        0.4 to 1.5, 0.4 to 1.7, 0.5 to 1.8, 0.5 to 2.0
    ).map { GainBand(it.first, it.second) }

    // Weeks 14..40 per category; weeks 41 and 42 repeat week 40.
    private val UNDER_LATE: List<GainBand> = listOf(
        1.0 to 2.6, 1.4 to 3.2, 1.9 to 3.8, 2.3 to 4.4, 2.8 to 5.0,
        3.2 to 5.6, 3.7 to 6.2, 4.1 to 6.8, 4.6 to 7.4, 5.0 to 8.0,
        5.5 to 8.6, 5.9 to 9.2, 6.4 to 9.8, 6.8 to 10.4, 7.3 to 11.0,
        7.7 to 11.6, 8.2 to 12.2, 8.6 to 12.8, 9.1 to 13.4, 9.5 to 14.0,
        10.0 to 14.6, 10.4 to 15.2, 10.9 to 15.8, 11.3 to 16.3,
        11.8 to 16.9, 12.2 to 17.5, 12.7 to 18.1
    ).map { GainBand(it.first, it.second) }

    private val NORMAL_LATE: List<GainBand> = listOf(
        0.9 to 2.5, 1.3 to 3.0, 1.7 to 3.5, 2.1 to 4.1, 2.5 to 4.6,
        2.9 to 5.1, 3.3 to 5.6, 3.7 to 6.1, 4.1 to 6.6, 4.5 to 7.1,
        4.9 to 7.7, 5.3 to 8.2, 5.7 to 8.7, 6.1 to 9.2, 6.5 to 9.7,
        6.9 to 10.2, 7.3 to 10.7, 7.7 to 11.2, 8.1 to 11.8, 8.5 to 12.3,
        8.9 to 12.8, 9.3 to 13.3, 9.7 to 13.8, 10.1 to 14.3,
        10.5 to 14.8, 10.9 to 15.4, 11.3 to 15.9
    ).map { GainBand(it.first, it.second) }

    private val OVER_LATE: List<GainBand> = listOf(
        0.7 to 2.3, 1.0 to 2.7, 1.2 to 3.0, 1.4 to 3.4, 1.7 to 3.7,
        1.9 to 4.1, 2.1 to 4.4, 2.4 to 4.8, 2.6 to 5.1, 2.8 to 5.5,
        3.1 to 5.8, 3.3 to 6.1, 3.5 to 6.5, 3.8 to 6.8, 4.0 to 7.2,
        4.2 to 7.5, 4.5 to 7.9, 4.7 to 8.2, 4.9 to 8.6, 5.2 to 8.9,
        5.4 to 9.3, 5.6 to 9.6, 5.9 to 10.0, 6.1 to 10.3, 6.3 to 10.6,
        6.6 to 11.0, 6.8 to 11.3
    ).map { GainBand(it.first, it.second) }

    private val OBESE_LATE: List<GainBand> = listOf(
        0.7 to 2.3, 0.8 to 2.5, 1.0 to 2.8, 1.2 to 3.0, 1.3 to 3.3,
        1.5 to 3.6, 1.7 to 3.8, 1.8 to 4.1, 2.0 to 4.4, 2.2 to 4.6,
        2.3 to 4.9, 2.5 to 5.1, 2.7 to 5.4, 2.8 to 5.7, 3.0 to 5.9,
        3.2 to 6.2, 3.3 to 6.5, 3.5 to 6.7, 3.7 to 7.0, 3.8 to 7.2,
        4.0 to 7.5, 4.2 to 7.8, 4.3 to 8.0, 4.5 to 8.3, 4.7 to 8.5,
        4.8 to 8.8, 5.0 to 9.1
    ).map { GainBand(it.first, it.second) }

    /** Full 0..42 table for a category (43 entries). */
    fun table(category: BmiCategory): List<GainBand> {
        val late = when (category) {
            BmiCategory.UNDER -> UNDER_LATE
            BmiCategory.NORMAL -> NORMAL_LATE
            BmiCategory.OVER -> OVER_LATE
            BmiCategory.OBESE -> OBESE_LATE
        }
        return EARLY + late + listOf(late.last(), late.last())
    }

    /** Recommended cumulative gain band for a gestational week (clamped 0..42). */
    fun bandForWeek(category: BmiCategory, week: Int): GainBand =
        table(category)[week.coerceIn(0, 42)]

    /** Expected total gain by week 40. */
    fun totalBand(category: BmiCategory): GainBand = bandForWeek(category, 40)

    /**
     * One record per date: returns the records to delete before inserting
     * [dateEpochDay] (any existing weight rows on that date).
     */
    fun replacedOnUpsert(
        existing: List<HealthLog>,
        dateEpochDay: Long
    ): List<HealthLog> = existing.filter { it.kind == "weight" && it.dateEpochDay == dateEpochDay }

    /** Plausible entry ranges (original slider bounds for pre-weight/height). */
    fun isPlausibleWeightKg(kg: Double): Boolean = kg in 25.0..300.0
    fun isPlausiblePreWeightKg(kg: Double): Boolean = kg in 30.0..250.0
    fun isPlausibleHeightCm(cm: Double): Boolean = cm in 50.0..250.0
}
