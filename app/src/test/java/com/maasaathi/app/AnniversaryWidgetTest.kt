package com.maasaathi.app

import com.maasaathi.app.data.AnniversaryGuard
import com.maasaathi.app.widget.WidgetState
import com.maasaathi.app.widget.WidgetStateLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnniversaryWidgetTest {

    private val lmp = 20_000L

    private fun guard(
        enabled: Boolean = true,
        hour: Int = 9,
        today: Long = lmp + 7 * 10, // exactly 10 weeks after LMP
        last: Long? = null,
        reference: Long? = lmp - 30,
        lmpDay: Long? = lmp,
        born: Boolean = false
    ): Int? = AnniversaryGuard.displayWeekOrNull(
        enabled, hour, today, last, reference, lmpDay, born
    )

    @Test
    fun anniversaryGuardMatrix() {
        // Happy path: week 11 begins at elapsed 70 days.
        assertEquals(11, guard())
        // Elapsed 0 (LMP day) is week 1, when not the reference day.
        assertEquals(1, guard(today = lmp))
        // Last anniversary boundary: elapsed 287 (week 42 begins) fires,
        // elapsed 294 does not.
        assertEquals(42, guard(today = lmp + 287))
        assertNull(guard(today = lmp + 294))
        // Each guard independently blocks.
        assertNull(guard(enabled = false))
        assertNull(guard(hour = 7))
        assertNull(guard(hour = 0))
        assertEquals(11, guard(hour = 8))
        assertEquals(11, guard(hour = 23))
        assertNull(guard(last = lmp + 70)) // already notified today
        assertNull(guard(reference = lmp + 70)) // first-run/reference day
        assertNull(guard(lmpDay = null))
        assertNull(guard(born = true))
        assertNull(guard(today = lmp + 71)) // not an exact anniversary
        assertNull(guard(today = lmp - 7)) // before LMP
        // Yesterday's stamp does not block today.
        assertEquals(11, guard(last = lmp + 63))
    }

    @Test
    fun widgetStates() {
        val due = lmp + 280
        assertEquals(WidgetState.NoDate, WidgetStateLogic.compute(null, false, lmp))
        assertEquals(WidgetState.Born, WidgetStateLogic.compute(due, true, lmp + 100))
        assertEquals(WidgetState.NoDate, WidgetStateLogic.compute(due, false, lmp - 1))

        val active = WidgetStateLogic.compute(due, false, lmp + 70)
            as WidgetState.Active
        assertEquals(11, active.displayWeek)
        assertEquals(1, active.dayInWeek)
        assertEquals(210L, active.daysLeft)
        assertEquals(0.25f, active.progress, 0.001f)

        val dueToday = WidgetStateLogic.compute(due, false, due)
            as WidgetState.Active
        assertEquals(0L, dueToday.daysLeft)
        assertEquals(1f, dueToday.progress, 0.001f)

        val overdue = WidgetStateLogic.compute(due, false, due + 5)
            as WidgetState.Overdue
        assertEquals(5L, overdue.daysOverdue)
        assertTrue(overdue.displayWeek >= 41)
        assertEquals(1f, overdue.progress, 0.001f)
    }
}
