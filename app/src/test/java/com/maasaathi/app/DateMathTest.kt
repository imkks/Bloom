package com.maasaathi.app

import com.maasaathi.app.data.PregnancyMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Unit tests for pregnancy date math (pure JVM, java.time only). */
class DateMathTest {

    private val lmp: LocalDate = LocalDate.of(2025, 6, 5)
    private val due: LocalDate = LocalDate.of(2026, 3, 12)

    @Test fun dueDateFromLmp_adds280Days() {
        assertEquals(due, PregnancyMath.dueDateFromLmp(lmp))
    }

    @Test fun lmpFromDueDate_subtracts280Days() {
        assertEquals(lmp, PregnancyMath.lmpFromDueDate(due))
    }

    @Test fun roundTrip_lmpDueLmp() {
        assertEquals(lmp, PregnancyMath.lmpFromDueDate(PregnancyMath.dueDateFromLmp(lmp)))
    }

    @Test fun gestationalAge_at24Weeks3Days() {
        val today = lmp.plusWeeks(24).plusDays(3)
        assertEquals(24 to 3, PregnancyMath.gestationalAge(due, today))
    }

    @Test fun gestationalAge_onLmpDay_isZero() {
        assertEquals(0 to 0, PregnancyMath.gestationalAge(due, lmp))
    }

    @Test fun gestationalAge_beforeLmp_clampsToZero() {
        assertEquals(0 to 0, PregnancyMath.gestationalAge(due, lmp.minusDays(30)))
    }

    @Test fun gestationalAge_farPastDue_clampsTo45Weeks() {
        assertEquals(45 to 0, PregnancyMath.gestationalAge(due, due.plusDays(200)))
    }

    @Test fun weekForDisplay_isCurrentWeek() {
        val today = lmp.plusWeeks(23).plusDays(3)
        assertEquals(24, PregnancyMath.weekForDisplay(due, today))
    }

    @Test fun contentWeek_clampsTo4To42() {
        assertEquals(4, PregnancyMath.contentWeek(due, lmp))
        assertEquals(42, PregnancyMath.contentWeek(due, due.plusDays(60)))
        assertEquals(24, PregnancyMath.contentWeek(due, lmp.plusWeeks(23).plusDays(3)))
    }

    @Test fun daysUntilDue_positiveBeforeDue_negativeAfter() {
        assertEquals(10L, PregnancyMath.daysUntilDue(due, due.minusDays(10)))
        assertEquals(-3L, PregnancyMath.daysUntilDue(due, due.plusDays(3)))
        assertEquals(0L, PregnancyMath.daysUntilDue(due, due))
    }

    @Test fun ancSchedule_eightContactsAtExpectedWeeks() {
        val schedule = PregnancyMath.ancSchedule(due)
        assertEquals(8, schedule.size)
        assertEquals(lmp.plusWeeks(12), schedule.first())
        assertEquals(lmp.plusWeeks(40), schedule.last())
        assertEquals(schedule.sorted(), schedule)
    }

    @Test fun nextAncContact_picksFirstNotBeforeToday() {
        val today = lmp.plusWeeks(24)
        assertEquals(lmp.plusWeeks(26), PregnancyMath.nextAncContact(due, today))
        assertEquals(lmp.plusWeeks(26), PregnancyMath.nextAncContact(due, lmp.plusWeeks(26)))
    }

    @Test fun nextAncContact_afterLast_isNull() {
        assertNull(PregnancyMath.nextAncContact(due, due.plusDays(1)))
    }

    @Test fun dueDateFromMonthsPregnant_isInFutureAndPlausible() {
        val today = LocalDate.of(2025, 12, 9)
        val estimate = PregnancyMath.dueDateFromMonthsPregnant(6, today)
        assertTrue(estimate.isAfter(today))
        assertTrue(PregnancyMath.isPlausibleDueDate(estimate, today))
    }

    @Test fun dueDateFromMonthsPregnant_clampsMonths() {
        val today = LocalDate.of(2025, 12, 9)
        assertEquals(
            PregnancyMath.dueDateFromMonthsPregnant(1, today),
            PregnancyMath.dueDateFromMonthsPregnant(0, today)
        )
        assertEquals(
            PregnancyMath.dueDateFromMonthsPregnant(9, today),
            PregnancyMath.dueDateFromMonthsPregnant(15, today)
        )
    }

    @Test fun isPlausibleLmp_rejectsFutureAndTooOld() {
        val today = LocalDate.of(2025, 12, 9)
        assertTrue(PregnancyMath.isPlausibleLmp(today.minusWeeks(24), today))
        assertFalse(PregnancyMath.isPlausibleLmp(today.plusDays(1), today))
        assertFalse(PregnancyMath.isPlausibleLmp(today.minusWeeks(60), today))
    }

    @Test fun isPlausibleDueDate_bounds() {
        val today = LocalDate.of(2025, 12, 9)
        assertTrue(PregnancyMath.isPlausibleDueDate(today.plusDays(90), today))
        assertTrue(PregnancyMath.isPlausibleDueDate(today.minusDays(21), today))
        assertFalse(PregnancyMath.isPlausibleDueDate(today.minusDays(22), today))
        assertFalse(PregnancyMath.isPlausibleDueDate(today.plusDays(301), today))
    }
}
