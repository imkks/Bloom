package com.maasaathi.app

import com.maasaathi.app.content.nextUpcomingScan
import com.maasaathi.app.content.scanKindLabel
import com.maasaathi.app.content.suggestedScanWindow
import com.maasaathi.app.content.suggestedScanWindows
import com.maasaathi.app.content.ultrasoundDisclaimer
import com.maasaathi.app.content.ultrasoundSafetyNote
import com.maasaathi.app.content.ultrasoundScanKinds
import com.maasaathi.app.content.ultrasoundSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Ultrasound guide integrity and schedule math (pure JVM, java.time only). */
class UltrasoundTest {

    private val lmp: LocalDate = LocalDate.of(2025, 6, 5)
    private val due: LocalDate = LocalDate.of(2026, 3, 12) // lmp + 280 days

    @Test fun scanKinds_uniqueKeysAndBilingual() {
        assertEquals(
            listOf("dating", "nt", "anomaly", "growth", "late", "other"),
            ultrasoundScanKinds.map { it.key }
        )
        ultrasoundScanKinds.forEach { kind ->
            listOf(kind.titleHi, kind.titleEn, kind.shortHi, kind.shortEn)
                .forEach { assertTrue("${kind.key} has blank text", it.isNotBlank()) }
        }
    }

    @Test fun schedule_uniqueKeysBilingualAndKnownKinds() {
        assertEquals(
            listOf("dating", "nt", "anomaly", "growth", "late"),
            ultrasoundSchedule.map { it.key }
        )
        val known = ultrasoundScanKinds.map { it.key }.toSet()
        ultrasoundSchedule.forEach { info ->
            assertTrue(info.key in known)
            listOf(
                info.titleHi, info.titleEn, info.windowHi, info.windowEn,
                info.purposeHi, info.purposeEn, info.prepHi, info.prepEn,
            ).forEach { assertTrue("${info.key} has blank text", it.isNotBlank()) }
            assertTrue(info.windowStartGestationalDays <= info.windowEndGestationalDays)
        }
        // Windows run in chronological order.
        assertEquals(
            ultrasoundSchedule.map { it.windowStartGestationalDays }.sorted(),
            ultrasoundSchedule.map { it.windowStartGestationalDays }
        )
        assertTrue(ultrasoundSafetyNote.first.isNotBlank())
        assertTrue(ultrasoundSafetyNote.second.isNotBlank())
        assertTrue(ultrasoundDisclaimer.first.isNotBlank())
        assertTrue(ultrasoundDisclaimer.second.isNotBlank())
    }

    @Test fun scanKindLabel_lookupAndUnknownFallsBackToOther() {
        assertEquals(
            ultrasoundScanKinds.first { it.key == "nt" }.titleEn,
            scanKindLabel("nt").second
        )
        assertEquals(scanKindLabel("other"), scanKindLabel("something-new"))
        assertEquals(scanKindLabel("other"), scanKindLabel(""))
    }

    @Test fun suggestedWindows_fromFixedDueDate() {
        val windows = suggestedScanWindows(due)
        assertEquals(ultrasoundSchedule.size, windows.size)
        windows.forEach { window ->
            assertEquals(
                lmp.plusDays(window.info.windowStartGestationalDays.toLong()),
                window.start
            )
            assertEquals(
                lmp.plusDays(window.info.windowEndGestationalDays.toLong()),
                window.end
            )
            assertFalse(window.end.isBefore(window.start))
        }
        // Spot-check explicit calendar dates.
        val nt = windows.first { it.info.key == "nt" }
        assertEquals(LocalDate.of(2025, 8, 21), nt.start) // 11w0d
        assertEquals(LocalDate.of(2025, 9, 10), nt.end) // 13w6d
        val anomaly = windows.first { it.info.key == "anomaly" }
        assertEquals(LocalDate.of(2025, 10, 9), anomaly.start) // 18w0d
        assertEquals(LocalDate.of(2025, 11, 12), anomaly.end) // 22w6d
    }

    @Test fun suggestedWindow_singleItemMatchesList() {
        val info = ultrasoundSchedule.first { it.key == "growth" }
        assertEquals(
            suggestedScanWindows(due).first { it.info.key == "growth" },
            suggestedScanWindow(info, due)
        )
    }

    @Test fun nextUpcoming_recordedNextDateWinsOverSchedule() {
        val today = lmp.plusWeeks(8)
        val recorded = today.plusDays(10)
        val next = nextUpcomingScan(listOf(recorded), due, today)
        assertEquals(recorded, next?.date)
        assertTrue(next!!.fromRecord)
        assertNull(next.kindKey)
    }

    @Test fun nextUpcoming_earliestFutureRecordedDateAndPastIgnored() {
        val today = lmp.plusWeeks(20)
        val next = nextUpcomingScan(
            listOf(today.minusDays(3), null, today.plusDays(14), today.plusDays(7)),
            due, today,
        )
        assertEquals(today.plusDays(7), next?.date)
        assertTrue(next!!.fromRecord)
    }

    @Test fun nextUpcoming_scheduleSuggestionBeforeWindowOpens() {
        val today = lmp.plusWeeks(4)
        val next = nextUpcomingScan(emptyList(), due, today)
        assertEquals("dating", next?.kindKey)
        assertEquals(lmp.plusWeeks(6), next?.date)
        assertFalse(next!!.fromRecord)
    }

    @Test fun nextUpcoming_insideWindowIsTodayAndCompletedSkipped() {
        val today = lmp.plusWeeks(12) // inside NT window, dating window over
        val next = nextUpcomingScan(emptyList(), due, today)
        assertEquals("nt", next?.kindKey)
        assertEquals(today, next?.date)

        val afterNtDone = nextUpcomingScan(
            emptyList(), due, today, completedKinds = setOf("dating", "nt")
        )
        assertEquals("anomaly", afterNtDone?.kindKey)
        assertEquals(lmp.plusWeeks(18), afterNtDone?.date)
    }

    @Test fun nextUpcoming_nullWhenNothingUpcomingOrNoDueDate() {
        assertNull(nextUpcomingScan(emptyList(), null, lmp.plusWeeks(12)))
        assertNull(nextUpcomingScan(listOf(null), null, lmp.plusWeeks(12)))
        // Past every window (late window ends 40w6d) and no recorded date.
        assertNull(nextUpcomingScan(emptyList(), due, due.plusWeeks(2)))
        // Everything completed, even though windows remain.
        assertNull(
            nextUpcomingScan(
                emptyList(), due, lmp.plusWeeks(12),
                completedKinds = ultrasoundSchedule.map { it.key }.toSet(),
            )
        )
    }
}
