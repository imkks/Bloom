package com.maasaathi.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Pure pregnancy date math. Due date is always an estimate
 * (संभावित प्रसव तारीख़), never a promise.
 */
object PregnancyMath {

    const val FULL_TERM_DAYS = 280L
    const val CONCEPTION_TERM_DAYS = 266L
    const val DEFAULT_CYCLE_DAYS = 28

    fun dueDateFromLmp(lmp: LocalDate): LocalDate = lmp.plusDays(FULL_TERM_DAYS)

    /** Adjusted Naegele's rule for cycle lengths between 21 and 35 days. */
    fun dueDateFromLmp(lmp: LocalDate, cycleLengthDays: Int): LocalDate {
        val delta = cycleLengthDays.coerceIn(21, 35) - DEFAULT_CYCLE_DAYS
        return lmp.plusDays(FULL_TERM_DAYS + delta)
    }

    /** Estimated due date from known conception / ovulation date (+266 days). */
    fun dueDateFromConception(conceptionDate: LocalDate): LocalDate =
        conceptionDate.plusDays(CONCEPTION_TERM_DAYS)

    fun isPlausibleConception(conceptionDate: LocalDate, today: LocalDate): Boolean =
        !conceptionDate.isAfter(today) && ChronoUnit.DAYS.between(conceptionDate, today) <= 43 * 7

    fun lmpFromDueDate(dueDate: LocalDate): LocalDate = dueDate.minusDays(FULL_TERM_DAYS)

    /** Gestational age as (completedWeeks, extraDays), clamped to 0..45 weeks. */
    fun gestationalAge(dueDate: LocalDate, today: LocalDate): Pair<Int, Int> {
        val lmp = lmpFromDueDate(dueDate)
        val days = ChronoUnit.DAYS.between(lmp, today).coerceIn(0, 45 * 7)
        return (days / 7).toInt() to (days % 7).toInt()
    }

    /** Week number shown to the user (the week she is currently in), 4..42 for content. */
    fun weekForDisplay(dueDate: LocalDate, today: LocalDate): Int {
        val (weeks, _) = gestationalAge(dueDate, today)
        return (weeks + 1).coerceIn(1, 45)
    }

    fun contentWeek(dueDate: LocalDate, today: LocalDate): Int =
        weekForDisplay(dueDate, today).coerceIn(4, 42)

    fun daysUntilDue(dueDate: LocalDate, today: LocalDate): Long =
        ChronoUnit.DAYS.between(today, dueDate)

    /**
     * Antenatal contact schedule (WHO 8-contact model adapted as guidance):
     * contacts around weeks 12, 20, 26, 30, 34, 36, 38, 40.
     * Returns dates; the local health worker's date always wins in the UI copy.
     */
    val ANC_CONTACT_WEEKS = listOf(12, 20, 26, 30, 34, 36, 38, 40)

    fun ancSchedule(dueDate: LocalDate): List<LocalDate> {
        val lmp = lmpFromDueDate(dueDate)
        return ANC_CONTACT_WEEKS.map { lmp.plusWeeks(it.toLong()) }
    }

    fun nextAncContact(dueDate: LocalDate, today: LocalDate): LocalDate? =
        ancSchedule(dueDate).firstOrNull { !it.isBefore(today) }

    /** Rough estimate when the user does not know dates: months pregnant -> due date. */
    fun dueDateFromMonthsPregnant(months: Int, today: LocalDate): LocalDate {
        val approxWeeks = (months.coerceIn(1, 9) * 4.345).toLong()
        val lmp = today.minusWeeks(approxWeeks)
        return dueDateFromLmp(lmp)
    }

    fun isPlausibleLmp(lmp: LocalDate, today: LocalDate): Boolean =
        !lmp.isAfter(today) && ChronoUnit.DAYS.between(lmp, today) <= 45 * 7

    fun isPlausibleDueDate(dueDate: LocalDate, today: LocalDate): Boolean =
        ChronoUnit.DAYS.between(today, dueDate) in -21..300
}

/** Pure session logic for movement counting and contraction timing. */
object SessionLogic {

    data class Contraction(val startEpochMs: Long, val endEpochMs: Long?) {
        val durationSec: Long get() = ((endEpochMs ?: startEpochMs) - startEpochMs) / 1000
    }

    /** Interval between starts of the last two contractions, in seconds, or null. */
    fun lastIntervalSec(contractions: List<Contraction>): Long? {
        if (contractions.size < 2) return null
        val sorted = contractions.sortedBy { it.startEpochMs }
        return (sorted.last().startEpochMs - sorted[sorted.size - 2].startEpochMs) / 1000
    }

    fun averageDurationSec(contractions: List<Contraction>): Long? {
        val done = contractions.filter { it.endEpochMs != null }
        if (done.isEmpty()) return null
        return done.sumOf { it.durationSec } / done.size
    }

    fun averageIntervalSec(contractions: List<Contraction>): Long? {
        if (contractions.size < 2) return null
        val sorted = contractions.sortedBy { it.startEpochMs }
        val gaps = sorted.zipWithNext { a, b -> (b.startEpochMs - a.startEpochMs) / 1000 }
        return gaps.average().toLong()
    }
}
