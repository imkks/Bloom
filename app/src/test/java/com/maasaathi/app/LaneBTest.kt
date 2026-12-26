package com.maasaathi.app

import com.maasaathi.app.data.BUMP_SLOTS
import com.maasaathi.app.data.CalendarMarker
import com.maasaathi.app.data.JournalEntry
import com.maasaathi.app.data.JournalSubtype
import com.maasaathi.app.data.JournalType
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.data.Profile
import com.maasaathi.app.data.UserAppointment
import com.maasaathi.app.data.appointmentReminderAt
import com.maasaathi.app.data.appointmentReminderDelayMs
import com.maasaathi.app.data.birthWeek
import com.maasaathi.app.data.bumpCollageEligible
import com.maasaathi.app.data.bumpCollageGrid
import com.maasaathi.app.data.bumpSlotForWeek
import com.maasaathi.app.data.bumpWeekForSlot
import com.maasaathi.app.data.calendarMarkers
import com.maasaathi.app.data.clampCropOffset
import com.maasaathi.app.data.coverScale
import com.maasaathi.app.data.cropRectFromTransform
import com.maasaathi.app.data.currentBumpSlot
import com.maasaathi.app.data.filterJournalEntries
import com.maasaathi.app.data.highlightRanges
import com.maasaathi.app.data.isOverdue
import com.maasaathi.app.data.isTrackingActive
import com.maasaathi.app.data.isValidBumpSlot
import com.maasaathi.app.data.monthGrid
import com.maasaathi.app.data.pauseTracking
import com.maasaathi.app.data.postpartumDays
import com.maasaathi.app.data.registerBirth
import com.maasaathi.app.data.relativeDayLabel
import com.maasaathi.app.data.resumeTracking
import com.maasaathi.app.data.searchJournalNotes
import com.maasaathi.app.data.startNewPregnancy
import com.maasaathi.app.data.stopTrackingProfile
import com.maasaathi.app.data.toggleJournalFilter
import com.maasaathi.app.data.upcomingAppointments
import com.maasaathi.app.data.validateAppointment
import com.maasaathi.app.data.validateBirth
import com.maasaathi.app.data.validateJournalEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

/** Lane B pure-logic tests: journal, bump, lifecycle, appointments. */
class LaneBTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 26)

    private fun entry(
        id: Long,
        date: LocalDate,
        type: String,
        subtype: String = JournalSubtype.NONE,
        name: String = "",
        details: String = "",
        time: Int? = null
    ) = JournalEntry(
        id = id, dateEpochDay = date.toEpochDay(), timeMinutes = time,
        name = name, details = details, type = type, subtype = subtype
    )

    // ------------------------------------------------------------- journal

    @Test fun journalValidation_rules() {
        assertTrue(validateJournalEntry("", "", JournalType.NOTE,
            JournalSubtype.NONE, null).contains("note_empty"))
        assertTrue(validateJournalEntry("", "felt kicks", JournalType.NOTE,
            JournalSubtype.NONE, null).isEmpty())
        assertTrue(validateJournalEntry("", "", JournalType.APPOINTMENT,
            JournalSubtype.NONE, null).contains("appointment_name_required"))
        assertTrue(validateJournalEntry("", "", JournalType.MOOD,
            JournalSubtype.NONE, null).contains("mood_required"))
        assertTrue(validateJournalEntry("", "", JournalType.MOOD,
            JournalSubtype.HAPPY, null).isEmpty())
        assertTrue(validateJournalEntry("", "", JournalType.SYMPTOM,
            JournalSubtype.HAPPY, null).contains("symptom_required"))
        assertTrue(validateJournalEntry("", "", JournalType.SYMPTOM,
            JournalSubtype.NAUSEA, null).isEmpty())
        assertTrue(validateJournalEntry("x", "", JournalType.NOTE,
            JournalSubtype.HAPPY, null).contains("subtype_not_allowed"))
        assertTrue(validateJournalEntry("x", "", JournalType.NOTE,
            JournalSubtype.NONE, 1500).contains("time_invalid"))
    }

    @Test fun journalFilter_emptyMeansAll_andMultiSelect() {
        val entries = listOf(
            entry(1, today, JournalType.NOTE, details = "a"),
            entry(2, today, JournalType.MOOD, JournalSubtype.HAPPY),
            entry(3, today, JournalType.MOOD, JournalSubtype.SAD),
            entry(4, today, JournalType.SYMPTOM, JournalSubtype.NAUSEA),
            entry(5, today, JournalType.APPOINTMENT, name = "clinic")
        )
        assertEquals(5, filterJournalEntries(entries, emptySet()).size)
        assertEquals(listOf(1L), filterJournalEntries(entries,
            setOf("type:NOTE")).map { it.id })
        assertEquals(listOf(2L, 3L), filterJournalEntries(entries,
            setOf("type:MOOD")).map { it.id })
        assertEquals(listOf(1L, 2L), filterJournalEntries(entries,
            setOf("type:NOTE", "sub:HAPPY")).map { it.id })
        assertEquals(listOf(4L, 5L), filterJournalEntries(entries,
            setOf("type:SYMPTOM", "type:APPOINTMENT")).map { it.id })
    }

    @Test fun journalFilter_allVsIndividualToggle() {
        var selected = toggleJournalFilter(emptySet(), "sub:HAPPY")
        selected = toggleJournalFilter(selected, "type:MOOD")
        assertEquals(setOf("type:MOOD"), selected)
        selected = toggleJournalFilter(selected, "sub:CALM")
        assertEquals(setOf("sub:CALM"), selected)
        selected = toggleJournalFilter(selected, "sub:CALM")
        assertTrue(selected.isEmpty())
        // Symptom group is independent of mood group.
        selected = toggleJournalFilter(setOf("type:MOOD"), "type:SYMPTOM")
        assertEquals(setOf("type:MOOD", "type:SYMPTOM"), selected)
    }

    @Test fun journalSearch_notesOnlyCaseInsensitiveNewestFirst() {
        val entries = listOf(
            entry(1, today.minusDays(2), JournalType.NOTE,
                details = "First KICKS today"),
            entry(2, today, JournalType.NOTE, details = "kicks again"),
            entry(3, today, JournalType.MOOD, JournalSubtype.HAPPY,
                details = "kicks"),
            entry(4, today, JournalType.NOTE, name = "Shopping list")
        )
        val results = searchJournalNotes(entries, "kicks",
            formattedDate = { "December ${it.date.dayOfMonth}" },
            relativeLabel = { relativeDayLabel(it.date, today, hindi = false) })
        assertEquals(listOf(2L, 1L), results.map { it.id })
        // Date + relative label are searchable too.
        assertEquals(listOf(1L, 2L, 4L), searchJournalNotes(entries, "today",
            formattedDate = { "December ${it.date.dayOfMonth}" },
            relativeLabel = { relativeDayLabel(it.date, today, hindi = false) }
        ).map { it.id }.sorted())
        assertTrue(searchJournalNotes(entries, "  ",
            { "" }, { "" }).isEmpty())
    }

    @Test fun highlightRanges_allOccurrences() {
        assertEquals(listOf(0..4, 10..14), highlightRanges("Kicks and kicks!", "kicks"))
        assertTrue(highlightRanges("nothing here", "kicks").isEmpty())
        assertTrue(highlightRanges("text", "").isEmpty())
        assertEquals(listOf(0..1), highlightRanges("aaa", "aa"))
    }

    @Test fun calendarMarkers_notesLmpDueBirth() {
        val lmp = today.minusWeeks(20)
        val due = today.plusWeeks(20)
        val markers = calendarMarkers(
            listOf(
                entry(1, today, JournalType.NOTE, details = "x"),
                entry(2, today, JournalType.MOOD, JournalSubtype.CALM),
                entry(3, today.plusDays(1), JournalType.APPOINTMENT, name = "scan")
            ),
            lmp = lmp, due = due, birth = null
        )
        assertEquals(setOf(CalendarMarker.Note, CalendarMarker.Mood), markers[today])
        assertEquals(setOf(CalendarMarker.Appointment), markers[today.plusDays(1)])
        assertEquals(setOf(CalendarMarker.Lmp), markers[lmp])
        assertEquals(setOf(CalendarMarker.Due), markers[due])
    }

    @Test fun monthGrid_shapeAndPadding() {
        val grid = monthGrid(YearMonth.of(2026, 12), DayOfWeek.MONDAY)
        assertTrue(grid.all { it.size == 7 })
        val days = grid.flatten().filterNotNull()
        assertEquals(31, days.size)
        assertEquals(LocalDate.of(2026, 12, 1), days.first())
        assertEquals(LocalDate.of(2026, 12, 31), days.last())
        // 1 Dec 2026 is a Tuesday, so Monday-first has one leading pad.
        assertNull(grid[0][0])
        assertEquals(LocalDate.of(2026, 12, 1), grid[0][1])
    }

    // ---------------------------------------------------------------- bump

    @Test fun bumpSlots_37InOrder() {
        assertEquals(37, BUMP_SLOTS.size)
        assertEquals("week5", BUMP_SLOTS.first())
        assertEquals("week40", BUMP_SLOTS[35])
        assertEquals("baby_born", BUMP_SLOTS.last())
        assertEquals("week12", bumpSlotForWeek(12))
        assertNull(bumpSlotForWeek(4))
        assertNull(bumpSlotForWeek(41))
        assertEquals(12, bumpWeekForSlot("week12"))
        assertNull(bumpWeekForSlot("baby_born"))
        assertNull(bumpWeekForSlot("week4"))
        assertNull(bumpWeekForSlot("week05"))
        assertTrue(isValidBumpSlot("baby_born"))
        assertFalse(isValidBumpSlot("../etc"))
    }

    @Test fun bumpCurrentSlot_clamped() {
        assertEquals("week5", currentBumpSlot(3, babyBorn = false))
        assertEquals("week24", currentBumpSlot(24, babyBorn = false))
        assertEquals("week40", currentBumpSlot(42, babyBorn = false))
        assertEquals("baby_born", currentBumpSlot(39, babyBorn = true))
    }

    @Test fun bumpCollage_thresholdAndGrid() {
        assertFalse(bumpCollageEligible(3))
        assertTrue(bumpCollageEligible(4))
        assertEquals(2 to 2, bumpCollageGrid(4))
        assertEquals(3 to 2, bumpCollageGrid(6))
        assertEquals(3 to 3, bumpCollageGrid(9))
        assertEquals(0 to 0, bumpCollageGrid(0))
    }

    @Test fun bumpCropMath_coverAndClamp() {
        // 1000x1000 bitmap into a 500x650 (10:13) frame: cover scale 0.65.
        val scale = coverScale(1000, 1000, 500f, 650f)
        assertEquals(0.65f, scale, 0.001f)
        // Centred horizontally: offset x = (500 - 650) / 2 = -75.
        val rect = cropRectFromTransform(1000, 1000, 500f, 650f, scale, -75f, 0f)
        assertEquals(115, rect.left)
        assertEquals(0, rect.top)
        assertEquals(769, rect.width)
        assertEquals(1000, rect.height)
        // Offsets clamp so the bitmap always covers the frame.
        assertEquals(0f, clampCropOffset(50f, 500f, 1000, scale), 0.001f)
        assertEquals(-150f, clampCropOffset(-500f, 500f, 1000, scale), 0.001f)
        // Zoomed in 2x from the top-left corner.
        val zoomed = cropRectFromTransform(1000, 1000, 500f, 650f, scale * 2, 0f, 0f)
        assertEquals(0, zoomed.left)
        assertEquals(385, zoomed.width)
        assertEquals(500, zoomed.height)
    }

    // ------------------------------------------------------------ lifecycle

    private fun activeProfile(due: LocalDate = today.plusWeeks(10)) = Profile(
        onboarded = true, language = "hi", name = "Test",
        dueDateEpochDay = due.toEpochDay(), dateMethod = "lmp",
        weightUnit = "lb", lengthUnit = "in", textScale = 1.2f,
        country = "IN", emergencyNumber = "112"
    )

    @Test fun birthRegistration_transitionAndValidation() {
        val profile = activeProfile()
        assertTrue(isTrackingActive(profile))
        assertTrue(validateBirth(today.plusDays(1), today, "", null, null)
            .contains("birth_date_future"))
        assertTrue(validateBirth(null, today, "", null, null)
            .contains("birth_date_required"))
        assertTrue(validateBirth(today, today, "prefer_not_to_say", 3.2, 50.0).isEmpty())
        assertTrue(validateBirth(today, today, "", 25.0, null).contains("weight_range"))

        val after = registerBirth(profile, today, "  Baby  ",
            Lifecycle.GENDER_PREFER_NOT_TO_SAY, 3.2, 50.0)
        assertEquals(Lifecycle.POSTPARTUM, after.lifecycle)
        assertEquals("Baby", after.babyName)
        assertEquals(today.toEpochDay(), after.babyBirthEpochDay)
        assertFalse(after.remindersEnabled)
        assertFalse(isTrackingActive(after))
        assertEquals(0L, postpartumDays(after, today))
        assertEquals(10L, postpartumDays(after, today.plusDays(10)))
        // Due in 10 weeks, born today => week 30.
        assertEquals(30, birthWeek(after))
    }

    @Test fun pauseResumeStartNew_transitions() {
        val profile = activeProfile()
        val paused = pauseTracking(profile, Lifecycle.PAUSE_LOSS, today)
        assertEquals(Lifecycle.PAUSED, paused.lifecycle)
        assertEquals(Lifecycle.PAUSE_LOSS, paused.pausedReason)
        assertFalse(paused.remindersEnabled)
        assertEquals(profile.dueDateEpochDay, paused.dueDateEpochDay)

        val resumed = resumeTracking(paused)
        assertEquals(Lifecycle.ACTIVE, resumed.lifecycle)
        assertEquals("", resumed.pausedReason)
        assertTrue(resumed.remindersEnabled)
        assertEquals(profile.dueDateEpochDay, resumed.dueDateEpochDay)

        val fresh = startNewPregnancy(paused)
        assertEquals(Lifecycle.ACTIVE, fresh.lifecycle)
        assertNull(fresh.dueDateEpochDay)
        assertNull(fresh.babyBirthEpochDay)
        assertEquals("", fresh.pausedReason)
    }

    @Test fun stopTracking_keepsSettingsClearsPregnancy() {
        val stopped = stopTrackingProfile(
            registerBirth(activeProfile(), today, "Baby", Lifecycle.GENDER_GIRL, 3.0, 49.0)
                .copy(bloodGroup = "O+", facilityName = "Clinic")
        )
        assertFalse(stopped.onboarded)
        assertNull(stopped.dueDateEpochDay)
        assertNull(stopped.babyBirthEpochDay)
        assertEquals("", stopped.name)
        assertEquals("", stopped.bloodGroup)
        assertEquals("", stopped.facilityName)
        // Settings survive.
        assertEquals("hi", stopped.language)
        assertEquals("lb", stopped.weightUnit)
        assertEquals("in", stopped.lengthUnit)
        assertEquals(1.2f, stopped.textScale)
        assertEquals("112", stopped.emergencyNumber)
    }

    @Test fun overdue_after42WeeksOnlyWhileTracking() {
        val due = today.minusDays(15)
        assertTrue(isOverdue(activeProfile(due), today))
        assertFalse(isOverdue(activeProfile(today.minusDays(14)), today))
        assertFalse(isOverdue(activeProfile(today.plusDays(1)), today))
        val born = registerBirth(activeProfile(due), today, "", "", null, null)
        assertFalse(isOverdue(born, today))
        val paused = pauseTracking(activeProfile(due), Lifecycle.PAUSE_OTHER, today)
        assertFalse(isOverdue(paused, today))
    }

    // ---------------------------------------------------------- appointments

    private fun appointment(
        date: LocalDate = today.plusDays(2),
        time: Int? = 10 * 60,
        reminder: Int? = 60,
        done: Boolean = false
    ) = UserAppointment(
        id = 7, title = "Clinic", dateEpochDay = date.toEpochDay(),
        timeMinutes = time, reminderMinutesBefore = reminder, done = done
    )

    @Test fun appointmentValidation_rules() {
        assertTrue(validateAppointment("", 600, 60).contains("title_required"))
        assertTrue(validateAppointment("Clinic", null, 60)
            .contains("reminder_needs_time"))
        assertTrue(validateAppointment("Clinic", null, null).isEmpty())
        assertTrue(validateAppointment("Clinic", 600, 60).isEmpty())
    }

    @Test fun appointmentReminder_timeCalc() {
        val appt = appointment()
        assertEquals(
            LocalDateTime.of(today.plusDays(2), java.time.LocalTime.of(9, 0)),
            appointmentReminderAt(appt)
        )
        assertNull(appointmentReminderAt(appointment(reminder = null)))
        assertNull(appointmentReminderAt(appointment(time = null)))

        val zone = ZoneId.of("Asia/Kolkata")
        val now = LocalDateTime.of(today, java.time.LocalTime.of(9, 0))
        // Reminder is exactly 48h after "now".
        assertEquals(48L * 60 * 60 * 1000,
            appointmentReminderDelayMs(appt, now, zone))
        // Past reminder => no scheduling.
        assertNull(appointmentReminderDelayMs(
            appointment(date = today.minusDays(1)), now, zone))
        assertNull(appointmentReminderDelayMs(
            appointment(reminder = null), now, zone))
        // One day before crosses midnight correctly.
        assertEquals(
            LocalDateTime.of(today.plusDays(1), java.time.LocalTime.of(10, 0)),
            appointmentReminderAt(appointment(reminder = 1440))
        )
    }

    @Test fun upcomingAppointments_sortedAndFiltered() {
        val list = listOf(
            appointment(date = today.plusDays(5)),
            appointment(date = today.minusDays(1)),
            appointment(date = today, done = true),
            appointment(date = today.plusDays(1), time = 9 * 60),
            appointment(date = today.plusDays(1), time = 8 * 60)
        )
        val upcoming = upcomingAppointments(list, today)
        assertEquals(3, upcoming.size)
        assertEquals(8 * 60, upcoming[0].timeMinutes)
        assertEquals(9 * 60, upcoming[1].timeMinutes)
        assertEquals(today.plusDays(5).toEpochDay(), upcoming[2].dateEpochDay)
    }
}
