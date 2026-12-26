package com.maasaathi.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Lane D — date-math parity with the reference app's proven logic
 * (Pregnancy-Feature-Logic-Map §3.1), as pure functions.
 *
 * Reference rules reproduced exactly:
 *  - Due date = LMP + 280 days; only one anchor is ever stored.
 *  - Trimester: week <= 13 -> 1st, 14..27 -> 2nd, >= 28 -> 3rd.
 *  - Month: week <=4->1, <=8->2, <=13->3, <=17->4, <=21->5, <=26->6,
 *    <=30->7, <=35->8, else 9. Reverse defaults: month 2->week 5,
 *    3->9, 4->14, 5->18, 6->23, 7->28, 8->32, 9->36 (month 1 -> 1).
 *  - Days left = 280 - days(LMP -> today); browsing a selected week:
 *    280 - selectedWeek * 7.
 *  - Progress = elapsed / 280 clamped 0..1 (linear); the circular ring
 *    uses 0.01..1 of a full turn.
 *  - Overdue: daysLeft <= 0. The reference hides the number and says
 *    "a few days left"; Bloom keeps the honest count available to the
 *    UI but pairs it with a calm "stay in touch with your clinician"
 *    message — no red alarm, no guilt (see Today).
 *
 * Display-week alignment (documented divergence, deliberate):
 * the reference's "current week" is completed weeks, days/7, clamped
 * 1..42 — so LMP day 0..13 both display "week 1". Bloom's
 * [PregnancyMath.weekForDisplay] is completed weeks + 1 (the week she
 * is *in*), which is what Bloom's week content (weeks 4..42) is keyed
 * to. [parityWeek] reproduces the reference number for parity checks;
 * the UI keeps Bloom's display week and shows "Week N · Day D" so the
 * two never silently disagree inside Bloom.
 */
object PregnancyCalendar {

    const val FULL_TERM_DAYS = 280L
    const val MIN_WEEK = 1
    const val MAX_WEEK = 42

    /** Trimester 1..3 for a week number (reference boundaries 13/14, 27/28). */
    fun trimesterForWeek(week: Int): Int = when {
        week <= 13 -> 1
        week <= 27 -> 2
        else -> 3
    }

    /** Pregnancy month 1..9 for a week number (reference mapping). */
    fun monthForWeek(week: Int): Int = when {
        week <= 4 -> 1
        week <= 8 -> 2
        week <= 13 -> 3
        week <= 17 -> 4
        week <= 21 -> 5
        week <= 26 -> 6
        week <= 30 -> 7
        week <= 35 -> 8
        else -> 9
    }

    /**
     * Default week to open when the user picks a month (reference reverse
     * mapping). Month is coerced to 1..9; month 1 opens week 1.
     */
    fun defaultWeekForMonth(month: Int): Int = when (month.coerceIn(1, 9)) {
        1 -> 1
        2 -> 5
        3 -> 9
        4 -> 14
        5 -> 18
        6 -> 23
        7 -> 28
        8 -> 32
        else -> 36
    }

    /** Weeks that fall in [month] (coerced 1..9), e.g. month 3 -> 9..13. */
    fun weeksInMonth(month: Int): IntRange {
        val m = month.coerceIn(1, 9)
        val weeks = (MIN_WEEK..MAX_WEEK).filter { monthForWeek(it) == m }
        return weeks.first()..weeks.last()
    }

    /** Reference current week: days(LMP->today)/7 clamped 1..42. */
    fun parityWeek(lmp: LocalDate, today: LocalDate): Int {
        val days = ChronoUnit.DAYS.between(lmp, today)
        return (days / 7).toInt().coerceIn(MIN_WEEK, MAX_WEEK)
    }

    /** Day within the parity week: days % 7 (0..6), negative before LMP. */
    fun parityDayInWeek(lmp: LocalDate, today: LocalDate): Int {
        val days = ChronoUnit.DAYS.between(lmp, today)
        return (days % 7).toInt()
    }

    /** Bloom display week clamped to the parity range 1..42. */
    fun displayWeekClamped(dueDate: LocalDate, today: LocalDate): Int =
        PregnancyMath.weekForDisplay(dueDate, today).coerceIn(MIN_WEEK, MAX_WEEK)

    /** Days left until the due date: 280 - days(LMP -> today). May be <= 0. */
    fun daysLeft(lmp: LocalDate, today: LocalDate): Long =
        FULL_TERM_DAYS - ChronoUnit.DAYS.between(lmp, today)

    /** Days left as shown while browsing [selectedWeek]: 280 - week*7. */
    fun daysLeftForSelectedWeek(selectedWeek: Int): Long =
        FULL_TERM_DAYS - selectedWeek.coerceIn(MIN_WEEK, MAX_WEEK) * 7L

    /** Linear progress 0..1 (elapsed / 280, clamped). */
    fun progressFraction(lmp: LocalDate, today: LocalDate): Float {
        val elapsed = ChronoUnit.DAYS.between(lmp, today)
        return (elapsed.toFloat() / FULL_TERM_DAYS).coerceIn(0f, 1f)
    }

    /** Circular-ring progress: same fraction clamped to 0.01..1 of a turn. */
    fun ringFraction(lmp: LocalDate, today: LocalDate): Float =
        progressFraction(lmp, today).coerceIn(0.01f, 1f)

    /** Past the estimated due date (daysLeft <= 0). Calm state, not an alarm. */
    fun isOverdue(lmp: LocalDate, today: LocalDate): Boolean = daysLeft(lmp, today) <= 0

    /** Whole days past the due date, 0 when not overdue. */
    fun daysOverdue(lmp: LocalDate, today: LocalDate): Long =
        (-daysLeft(lmp, today)).coerceAtLeast(0)

    /**
     * Header label parts, reference style: browsing another week shows
     * just "N weeks"; the current week shows "N weeks, D days" unless the
     * remainder is 0 or the week is >= 42. Returns (weeks, extraDays?)
     * where extraDays is null when it should be hidden.
     */
    fun headerParts(
        selectedWeek: Int,
        currentWeek: Int,
        dayInWeek: Int,
    ): Pair<Int, Int?> {
        val showDays = selectedWeek == currentWeek && dayInWeek != 0 && selectedWeek < MAX_WEEK
        return selectedWeek to if (showDays) dayInWeek else null
    }
}
