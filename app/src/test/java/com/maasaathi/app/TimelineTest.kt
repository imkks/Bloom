package com.maasaathi.app

import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.TIMELINE_MILESTONE_WEEKS
import com.maasaathi.app.data.TimelineItem
import com.maasaathi.app.data.TimelineKind
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.data.buildTimeline
import com.maasaathi.app.data.nextItem
import com.maasaathi.app.data.past
import com.maasaathi.app.data.upcoming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Unit tests for the calendar timeline (pure JVM, java.time only). */
class TimelineTest {

    private val lmp: LocalDate = LocalDate.of(2025, 6, 5)
    private val due: LocalDate = LocalDate.of(2026, 3, 12)

    private fun visit(
        id: Long,
        date: LocalDate,
        next: LocalDate? = null,
        place: String = "",
        notes: String = ""
    ) = VisitRecord(
        id = id,
        dateEpochDay = date.toEpochDay(),
        place = place,
        notes = notes,
        nextDateEpochDay = next?.toEpochDay()
    )

    @Test fun ancItems_matchPregnancyMathSchedule() {
        val items = buildTimeline(due, emptyList())
        val anc = items.filter { it.kind == TimelineKind.AncContact }
        assertEquals(PregnancyMath.ancSchedule(due), anc.map { it.date })
        assertEquals(
            PregnancyMath.ANC_CONTACT_WEEKS.map { "anc:$it" },
            anc.map { it.sourceId }
        )
    }

    @Test fun items_sortedByDate() {
        val items = buildTimeline(
            due,
            listOf(
                visit(2, lmp.plusWeeks(30), next = lmp.plusWeeks(34)),
                visit(1, lmp.plusWeeks(10))
            )
        )
        assertEquals(items.map { it.date }.sorted(), items.map { it.date })
    }

    @Test fun milestonesAndDueDate_present() {
        val items = buildTimeline(due, emptyList())
        val milestones = items.filter { it.kind == TimelineKind.WeekMilestone }
        assertEquals(
            TIMELINE_MILESTONE_WEEKS.map { lmp.plusWeeks(it.toLong()) },
            milestones.map { it.date }
        )
        val week28 = milestones.single { it.sourceId == "milestone:28" }
        assertTrue(week28.titleEn.contains("third trimester"))
        val dueItems = items.filter { it.kind == TimelineKind.DueDate }
        assertEquals(listOf(due), dueItems.map { it.date })
        // Week-40 ANC contact and the due date share a date; due date sorts last.
        assertEquals(TimelineKind.DueDate, items.last().kind)
    }

    @Test fun visitsAndNextVisit_mapped() {
        val visitDate = lmp.plusWeeks(20)
        val nextDate = lmp.plusWeeks(26)
        val items = buildTimeline(
            due,
            listOf(visit(7, visitDate, next = nextDate, place = "PHC", notes = "All well"))
        )
        val recorded = items.single { it.kind == TimelineKind.Visit }
        assertEquals(visitDate, recorded.date)
        assertEquals("visit:7", recorded.sourceId)
        assertTrue(recorded.detailEn.contains("PHC"))
        assertTrue(recorded.detailEn.contains("All well"))
        val next = items.single { it.kind == TimelineKind.NextVisit }
        assertEquals(nextDate, next.date)
        assertEquals("visit-next:7", next.sourceId)
    }

    @Test fun nullDueDate_visitsAndExtrasOnly() {
        val scan = TimelineItem(
            date = LocalDate.of(2025, 11, 1),
            kind = TimelineKind.Scan,
            titleHi = "स्कैन",
            titleEn = "Scan",
            sourceId = "scan:1"
        )
        val items = buildTimeline(
            null,
            listOf(visit(1, LocalDate.of(2025, 10, 1), next = LocalDate.of(2025, 11, 15))),
            extraItems = listOf(scan)
        )
        assertEquals(
            listOf(TimelineKind.Visit, TimelineKind.Scan, TimelineKind.NextVisit),
            items.map { it.kind }
        )
        assertTrue(items.none { it.kind == TimelineKind.AncContact })
        assertTrue(items.none { it.kind == TimelineKind.WeekMilestone })
        assertTrue(items.none { it.kind == TimelineKind.DueDate })
    }

    @Test fun extraItems_mergedAndExactDuplicatesRemoved() {
        val scan = TimelineItem(
            date = lmp.plusWeeks(20),
            kind = TimelineKind.Scan,
            titleHi = "अल्ट्रासाउंड स्कैन",
            titleEn = "Ultrasound scan",
            detailHi = "विवरण",
            detailEn = "Details",
            sourceId = "scan:9"
        )
        val items = buildTimeline(due, emptyList(), extraItems = listOf(scan, scan))
        assertEquals(listOf(scan), items.filter { it.kind == TimelineKind.Scan })
        assertEquals(items.map { it.date }.sorted(), items.map { it.date })
    }

    @Test fun upcomingPastSplit_andNextItem() {
        val items = buildTimeline(due, emptyList())
        val today = lmp.plusWeeks(24)
        val up = upcoming(items, today)
        val earlier = past(items, today)
        assertTrue(up.all { !it.date.isBefore(today) })
        assertTrue(earlier.all { it.date.isBefore(today) })
        assertEquals(items.size, up.size + earlier.size)
        // Upcoming soonest-first, past most-recent-first.
        assertEquals(up.map { it.date }.sorted(), up.map { it.date })
        assertEquals(earlier.map { it.date }.sortedDescending(), earlier.map { it.date })
        // Week-24 milestone is today, so it is the next item.
        assertEquals(today, nextItem(items, today)?.date)
        assertEquals(up.first(), nextItem(items, today))
        assertNull(nextItem(items, due.plusDays(1)))
        assertTrue(upcoming(items, due.plusDays(1)).isEmpty())
    }

    @Test fun bilingualTitlesAndDetails_nonBlank() {
        val items = buildTimeline(
            due,
            listOf(visit(1, lmp.plusWeeks(12), next = lmp.plusWeeks(20)))
        )
        assertTrue(items.isNotEmpty())
        items.forEach { item ->
            assertTrue("${item.sourceId} titleHi blank", item.titleHi.isNotBlank())
            assertTrue("${item.sourceId} titleEn blank", item.titleEn.isNotBlank())
            assertTrue("${item.sourceId} detailHi blank", item.detailHi.isNotBlank())
            assertTrue("${item.sourceId} detailEn blank", item.detailEn.isNotBlank())
        }
    }

    @Test fun emptyInputs_emptyTimeline() {
        assertTrue(buildTimeline(null, emptyList()).isEmpty())
        assertNull(nextItem(emptyList(), LocalDate.of(2026, 1, 1)))
    }
}
