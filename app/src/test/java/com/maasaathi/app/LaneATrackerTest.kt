package com.maasaathi.app

import com.maasaathi.app.data.ContractionEvent
import com.maasaathi.app.data.ContractionLogic
import com.maasaathi.app.data.ContractionSession
import com.maasaathi.app.data.HealthLog
import com.maasaathi.app.data.KegelLogic
import com.maasaathi.app.data.KegelStatistics
import com.maasaathi.app.data.KegelTraining
import com.maasaathi.app.data.KickLogic
import com.maasaathi.app.data.MovementSession
import com.maasaathi.app.data.WeightLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * Lane A parity tests: kegel programme/formulas/progression, BMI + gain
 * bands, kick/contraction state logic and stale rules. Pure JVM.
 */
class LaneATrackerTest {

    // ---- Kegel table ----

    @Test fun kegelTableShape() {
        assertEquals(20, KegelLogic.PROGRAMME.size)
        assertEquals(
            listOf(5, 5, 5, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 8, 8, 8, 9, 9, 9, 12),
            KegelLogic.PROGRAMME.map { it.size }
        )
        // Exact extracted table sums to 142 day-workouts (brief said 144;
        // we ship the exact constants, not invented days).
        assertEquals(142, KegelLogic.totalDays)
    }

    @Test fun kegelAnchors() {
        val l1d1 = KegelLogic.day(1, 1)
        assertEquals(3, l1d1.squeezeSec); assertEquals(3, l1d1.relaxSec)
        assertEquals(10, l1d1.repeats); assertEquals(listOf(10, 10, 10), l1d1.pulsesSec)
        val l1d5 = KegelLogic.day(1, 5)
        assertEquals(3, l1d5.squeezeSec); assertEquals(3, l1d5.relaxSec)
        assertEquals(12, l1d5.repeats); assertEquals(listOf(12, 12, 10), l1d5.pulsesSec)
        val last = KegelLogic.day(20, 12)
        assertEquals(20, last.squeezeSec); assertEquals(5, last.relaxSec)
        assertEquals(20, last.repeats); assertEquals(listOf(45, 45, 45), last.pulsesSec)
    }

    @Test fun kegelTableSane() {
        for (level in KegelLogic.PROGRAMME) for (day in level) {
            assertTrue(day.squeezeSec in 3..20)
            assertTrue(day.relaxSec in 3..5)
            assertTrue(day.repeats in 10..20)
            assertEquals(3, day.pulsesSec.size)
            assertTrue(day.pulsesSec.all { it in 10..45 })
        }
    }

    @Test fun kegelFormulas() {
        val day = KegelLogic.day(1, 1) // [3,3,10] pulses [10,10,10]
        // Statistics: (3+3)*10 + 30 = 90 (includes final relax, no rests).
        assertEquals(90L, KegelLogic.prescribedSeconds(day))
        // Classic wall-clock: (3+3)*10 - 3 = 57 (no final relax).
        assertEquals(57L, KegelLogic.classicSeconds(day))
        // Pulses wall-clock: 30 + 2*10 rests = 50.
        assertEquals(50L, KegelLogic.pulsesSeconds(day))
        // Total: 3 get-ready + 57 + 30 rest + 50 = 140.
        assertEquals(140L, KegelLogic.workoutSeconds(day))
    }

    @Test fun kegelProgression() {
        assertEquals(1 to 2, KegelLogic.next(1, 1))
        assertEquals(2 to 1, KegelLogic.next(1, 5))
        assertEquals(20 to 1, KegelLogic.next(19, 9))
        // Final day stays (re-finishing logs again).
        assertEquals(20 to 12, KegelLogic.next(20, 12))
    }

    @Test fun kegelPhaseSequence() {
        val day = KegelLogic.day(1, 1)
        val phases = KegelLogic.phases(day)
        assertEquals(KegelLogic.PhaseKind.GET_READY, phases.first().kind)
        assertEquals(3000L, phases.first().durationMs)
        assertEquals(KegelLogic.PhaseKind.FINISHED, phases.last().kind)
        assertEquals(
            KegelLogic.workoutSeconds(day) * 1000,
            phases.sumOf { it.durationMs }
        )
        // 10 squeezes, 9 relaxes, rests: 30s + two 10s between pulses.
        assertEquals(10, phases.count { it.kind == KegelLogic.PhaseKind.SQUEEZE })
        assertEquals(9, phases.count { it.kind == KegelLogic.PhaseKind.RELAX })
        assertEquals(3, phases.count { it.kind == KegelLogic.PhaseKind.PULSES })
        assertEquals(
            listOf(30_000L, 10_000L, 10_000L),
            phases.filter { it.kind == KegelLogic.PhaseKind.REST }.map { it.durationMs }
        )
        // Vibration cues: get-ready 200, classic start 500, finish 500.
        assertEquals(200L, phases.first().vibrateMs)
        assertEquals(500L, phases[1].vibrateMs)
        assertEquals(500L, phases.last().vibrateMs)
    }

    @Test fun kegelPhaseAt() {
        val phases = KegelLogic.phases(KegelLogic.day(1, 1))
        val start = KegelLogic.phaseAt(phases, 0)
        assertEquals(KegelLogic.PhaseKind.GET_READY, start.phase.kind)
        val squeeze = KegelLogic.phaseAt(phases, 3000)
        assertEquals(KegelLogic.PhaseKind.SQUEEZE, squeeze.phase.kind)
        assertEquals(1, squeeze.phase.index)
        val done = KegelLogic.phaseAt(phases, 140_000)
        assertTrue(done.finished)
        // Pulses toggle every 0.5s.
        val pulsesStart = 3000L + 57_000 + 30_000
        assertTrue(KegelLogic.phaseAt(phases, pulsesStart).pulseSqueezing)
        assertTrue(!KegelLogic.phaseAt(phases, pulsesStart + 500).pulseSqueezing)
        assertTrue(KegelLogic.phaseAt(phases, pulsesStart + 1000).pulseSqueezing)
    }

    @Test fun kegelLevelStatus() {
        assertEquals(
            KegelLogic.LevelStatus.NOT_STARTED,
            KegelLogic.levelStatus(1, emptyList())
        )
        val one = listOf(KegelTraining(level = 1, day = 1, dateEpochDay = java.time.LocalDate.parse("2026-12-26").toEpochDay()))
        assertEquals(KegelLogic.LevelStatus.IN_PROGRESS, KegelLogic.levelStatus(1, one))
        val all = (1..5).map { KegelTraining(level = 1, day = it, dateEpochDay = java.time.LocalDate.parse("2026-12-26").toEpochDay()) }
        assertEquals(KegelLogic.LevelStatus.COMPLETE, KegelLogic.levelStatus(1, all))
        // Repeats beyond the programme still read complete.
        val extra = all + one
        assertEquals(KegelLogic.LevelStatus.COMPLETE, KegelLogic.levelStatus(1, extra))
    }

    @Test fun kegelStatisticsAggregates() {
        val stats = listOf(
            KegelStatistics(java.time.LocalDate.parse("2026-12-25").toEpochDay(), 90),
            KegelStatistics(java.time.LocalDate.parse("2026-12-26").toEpochDay(), 120),
            KegelStatistics(java.time.LocalDate.parse("2026-12-20").toEpochDay(), 0)
        )
        assertEquals(210L, KegelLogic.lifetimeSeconds(stats))
        assertEquals(2, KegelLogic.workoutDays(stats))
        val last14 = KegelLogic.lastDays(stats, LocalDate.of(2026, 12, 26), 14)
        assertEquals(14, last14.size)
        assertEquals(LocalDate.of(2026, 12, 13), last14.first().first)
        assertEquals(120L, last14.last().second)
        assertEquals(90L, last14[last14.size - 2].second)
    }

    // ---- Weight / BMI ----

    @Test fun bmiAndOriginalCutoffs() {
        assertEquals(20.0, WeightLogic.bmi(51.2, 160.0)!!, 0.001)
        assertNull(WeightLogic.bmi(0.0, 160.0))
        assertNull(WeightLogic.bmi(60.0, 0.0))
        assertEquals(WeightLogic.BmiCategory.UNDER, WeightLogic.category(18.49))
        assertEquals(WeightLogic.BmiCategory.NORMAL, WeightLogic.category(18.5))
        // Original cutoffs are 24.9 / 29.9, not 25 / 30.
        assertEquals(WeightLogic.BmiCategory.NORMAL, WeightLogic.category(24.89))
        assertEquals(WeightLogic.BmiCategory.OVER, WeightLogic.category(24.9))
        assertEquals(WeightLogic.BmiCategory.OVER, WeightLogic.category(29.89))
        assertEquals(WeightLogic.BmiCategory.OBESE, WeightLogic.category(29.9))
    }

    @Test fun gainBandTables() {
        for (cat in WeightLogic.BmiCategory.entries) {
            assertEquals(43, WeightLogic.table(cat).size)
            // Weeks 0..13 identical for all categories; wk13 = 0.5-2.0.
            val wk13 = WeightLogic.bandForWeek(cat, 13)
            assertEquals(0.5, wk13.minKg, 0.001)
            assertEquals(2.0, wk13.maxKg, 0.001)
            assertEquals(0.0, WeightLogic.bandForWeek(cat, 0).maxKg, 0.001)
            // Weeks 41-42 equal week 40.
            assertEquals(
                WeightLogic.bandForWeek(cat, 40),
                WeightLogic.bandForWeek(cat, 41)
            )
            assertEquals(
                WeightLogic.bandForWeek(cat, 40),
                WeightLogic.bandForWeek(cat, 42)
            )
            // Monotonic non-decreasing.
            val table = WeightLogic.table(cat)
            for (w in 0 until 42) {
                assertTrue(table[w].minKg <= table[w + 1].minKg)
                assertTrue(table[w].maxKg <= table[w + 1].maxKg)
                assertTrue(table[w].minKg <= table[w].maxKg)
            }
        }
        // Week-40 totals.
        assertEquals(12.7, WeightLogic.totalBand(WeightLogic.BmiCategory.UNDER).minKg, 0.001)
        assertEquals(18.1, WeightLogic.totalBand(WeightLogic.BmiCategory.UNDER).maxKg, 0.001)
        assertEquals(11.3, WeightLogic.totalBand(WeightLogic.BmiCategory.NORMAL).minKg, 0.001)
        assertEquals(15.9, WeightLogic.totalBand(WeightLogic.BmiCategory.NORMAL).maxKg, 0.001)
        assertEquals(6.8, WeightLogic.totalBand(WeightLogic.BmiCategory.OVER).minKg, 0.001)
        assertEquals(11.3, WeightLogic.totalBand(WeightLogic.BmiCategory.OVER).maxKg, 0.001)
        assertEquals(5.0, WeightLogic.totalBand(WeightLogic.BmiCategory.OBESE).minKg, 0.001)
        assertEquals(9.1, WeightLogic.totalBand(WeightLogic.BmiCategory.OBESE).maxKg, 0.001)
        // Clamping outside 0..42.
        assertEquals(
            WeightLogic.bandForWeek(WeightLogic.BmiCategory.NORMAL, 0),
            WeightLogic.bandForWeek(WeightLogic.BmiCategory.NORMAL, -3)
        )
        assertEquals(
            WeightLogic.bandForWeek(WeightLogic.BmiCategory.NORMAL, 42),
            WeightLogic.bandForWeek(WeightLogic.BmiCategory.NORMAL, 99)
        )
    }

    @Test fun unitConversions() {
        assertEquals(2.20462, WeightLogic.kgToLb(1.0), 0.00001)
        assertEquals(1.0, WeightLogic.lbToKg(2.20462), 0.00001)
        assertEquals(60.0, WeightLogic.lbToKg(WeightLogic.kgToLb(60.0)), 0.0001)
        assertEquals(2.54, WeightLogic.inToCm(1.0), 0.0001)
        assertEquals(1.0, WeightLogic.cmToIn(2.54), 0.0001)
        assertEquals(1.0, WeightLogic.ftToM(3.28084), 0.00001)
    }

    @Test fun weightUpsertSelection() {
        val existing = listOf(
            HealthLog(id = 1, dateEpochDay = 100, kind = "weight", value1 = 60.0),
            HealthLog(id = 2, dateEpochDay = 100, kind = "bp", value1 = 120.0),
            HealthLog(id = 3, dateEpochDay = 101, kind = "weight", value1 = 61.0)
        )
        val replaced = WeightLogic.replacedOnUpsert(existing, 100)
        assertEquals(listOf(1L), replaced.map { it.id })
    }

    // ---- Kicks ----

    private fun kick(
        id: Long, startMs: Long, endMs: Long?, count: Int, inProgress: Boolean = false
    ) = MovementSession(id, startMs, endMs, count, inProgress)

    @Test fun kickGoalStateNoAutoComplete() {
        assertEquals(KickLogic.GoalState.IN_PROGRESS, KickLogic.goalState(0))
        assertEquals(KickLogic.GoalState.IN_PROGRESS, KickLogic.goalState(9))
        assertEquals(KickLogic.GoalState.GOAL_REACHED, KickLogic.goalState(10))
        assertEquals(KickLogic.GoalState.GOAL_REACHED, KickLogic.goalState(25))
        assertEquals(0.5f, KickLogic.progressFraction(5), 0.001f)
        assertEquals(1f, KickLogic.progressFraction(25), 0.001f)
    }

    @Test fun kickRecoveryResumeAndStaleCap() {
        val now = 1_000_000_000_000L
        val live = kick(1, now - 60_000, now - 1000, 4, inProgress = true)
        val resume = KickLogic.recover(listOf(live), now)
        assertTrue(resume is KickLogic.Recovery.Resume)
        assertEquals(1L, (resume as KickLogic.Recovery.Resume).session.id)

        val stale = kick(2, now - KickLogic.STALE_MS - 1, now - 1000, 7, inProgress = true)
        val capped = KickLogic.recover(listOf(stale), now)
        assertTrue(capped is KickLogic.Recovery.CapAndClose)
        val closed = (capped as KickLogic.Recovery.CapAndClose).session
        assertEquals(stale.startEpochMs + KickLogic.STALE_MS, closed.endEpochMs)
        assertTrue(!closed.inProgress)
        assertEquals(7, closed.count)

        assertTrue(KickLogic.recover(emptyList(), now) is KickLogic.Recovery.None)
        // Completed sessions are never resumed.
        val done = kick(3, now - 60_000, now, 10, inProgress = false)
        assertTrue(KickLogic.recover(listOf(done), now) is KickLogic.Recovery.None)
    }

    @Test fun kickStaleOrphansClosed() {
        val now = 1_000_000_000_000L
        val keep = kick(1, now - 60_000, now, 3, inProgress = true)
        val orphan = kick(2, now - 120_000, now - 60_000, 5, inProgress = true)
        val closed = KickLogic.staleOrphans(listOf(keep, orphan), keepId = 1, nowMs = now)
        assertEquals(1, closed.size)
        assertEquals(2L, closed.first().id)
        assertTrue(!closed.first().inProgress)
    }

    @Test fun kickTodaySummary() {
        val zone = ZoneId.of("UTC")
        val today = LocalDate.of(2026, 12, 26)
        fun ms(day: LocalDate, hour: Int): Long =
            day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()
        val sessions = listOf(
            kick(1, ms(today, 9), ms(today, 9) + 90_000, 10),   // 1 min truncated
            kick(2, ms(today, 15), ms(today, 15) + 125_000, 8), // 2 min truncated
            kick(3, ms(today.minusDays(1), 9), ms(today.minusDays(1), 9) + 600_000, 12)
        )
        val summary = KickLogic.todaySummary(sessions, today, zone, ms(today, 18))
        assertEquals(18, summary.kicks)
        assertEquals(3L, summary.minutes)
        assertEquals(2, summary.sessions)
    }

    @Test fun kickGroupByWeek() {
        val zone = ZoneId.of("UTC")
        val due = LocalDate.of(2027, 3, 1)
        val lmp = due.minusDays(280)
        fun atWeek(week: Int): Long =
            lmp.plusWeeks(week.toLong()).atTime(10, 0).atZone(zone)
                .toInstant().toEpochMilli()
        val sessions = listOf(
            kick(1, atWeek(28), atWeek(28) + 60_000, 10),
            kick(2, atWeek(30), atWeek(30) + 60_000, 9),
            kick(3, atWeek(30) + 3_600_000, atWeek(30) + 3_660_000, 11),
            kick(4, atWeek(30), null, 3, inProgress = true) // excluded
        )
        val grouped = KickLogic.groupByWeek(sessions, due, zone)
        assertEquals(listOf(30, 28), grouped.keys.toList())
        assertEquals(2, grouped[30]?.size)
        assertEquals(1, grouped[28]?.size)
        // No due date -> week 0 group.
        assertEquals(setOf(0), KickLogic.groupByWeek(sessions, null, zone).keys)
        assertEquals(1, KickLogic.gestationalWeek(atWeek(0), due, zone))
        assertEquals(42, KickLogic.gestationalWeek(atWeek(45), due, zone))
    }

    @Test fun kickManualValidation() {
        val now = 1_000_000_000_000L
        assertNull(KickLogic.validateManual(10, now - 3_600_000, now - 60_000, now))
        assertEquals(
            KickLogic.ManualError.COUNT,
            KickLogic.validateManual(0, now - 60_000, now, now)
        )
        assertEquals(
            KickLogic.ManualError.ORDER,
            KickLogic.validateManual(5, now, now - 60_000, now)
        )
        assertEquals(
            KickLogic.ManualError.FUTURE,
            KickLogic.validateManual(5, now + 60_000, now + 120_000, now)
        )
        assertEquals(
            KickLogic.ManualError.TOO_LONG,
            KickLogic.validateManual(5, now - KickLogic.STALE_MS - 1, now, now)
        )
        assertEquals("5:07", KickLogic.formatElapsed(307))
        assertEquals("1:05:07", KickLogic.formatElapsed(3907))
    }

    // ---- Contractions ----

    private fun event(id: Long, session: Long, startSec: Long, durSec: Long?) =
        ContractionEvent(
            id = id, sessionId = session,
            startEpochMs = startSec * 1000,
            endEpochMs = durSec?.let { (startSec + it) * 1000 }
        )

    @Test fun contractionRecovery() {
        val now = 1_000_000_000_000L
        val open = ContractionSession(id = 1, startEpochMs = now - 600_000)
        val events = mapOf(1L to listOf(
            ContractionEvent(1, 1, now - 600_000, now - 540_000),
            ContractionEvent(2, 1, now - 60_000, null)
        ))
        val (resume, orphans) = ContractionLogic.recover(listOf(open), events, now)
        assertTrue(resume is ContractionLogic.Recovery.Resume)
        assertTrue(orphans.isEmpty())

        // Latest start > 3h ago -> discard.
        val staleEvents = mapOf(1L to listOf(
            ContractionEvent(1, 1, now - ContractionLogic.STALE_MS - 1, null)
        ))
        val (discard, _) = ContractionLogic.recover(listOf(open), staleEvents, now)
        assertTrue(discard is ContractionLogic.Recovery.Discard)

        // No events -> discard; future start -> discard.
        val (noEvents, _) = ContractionLogic.recover(listOf(open), emptyMap(), now)
        assertTrue(noEvents is ContractionLogic.Recovery.Discard)
        val future = mapOf(1L to listOf(ContractionEvent(1, 1, now + 60_000, null)))
        val (futureResult, _) = ContractionLogic.recover(listOf(open), future, now)
        assertTrue(futureResult is ContractionLogic.Recovery.Discard)

        // Completed sessions are not recovered; duplicates are orphans.
        val done = ContractionSession(id = 2, startEpochMs = now - 600_000, endEpochMs = now)
        val (none, _) = ContractionLogic.recover(listOf(done), events, now)
        assertTrue(none is ContractionLogic.Recovery.None)
        val older = ContractionSession(id = 3, startEpochMs = now - 900_000)
        val (_, dupOrphans) = ContractionLogic.recover(listOf(open, older), events, now)
        assertEquals(listOf(3L), dupOrphans.map { it.id })
    }

    @Test fun contractionChartBars() {
        val events = listOf(
            event(1, 1, 0, 60),     // rest 240 until next start
            event(2, 1, 300, 45),   // rest 255
            event(3, 1, 600, null)  // open, now=660 -> duration 60, rest 0
        )
        val bars = ContractionLogic.chartBars(events, nowMs = 660_000)
        assertEquals(12, bars.size)
        assertEquals(9, bars.count { it.totalSec == 0L }) // zero padded
        assertEquals(60L, bars[9].durationSec)
        assertEquals(240L, bars[9].restSec)
        assertEquals(45L, bars[10].durationSec)
        assertEquals(255L, bars[10].restSec)
        assertEquals(60L, bars[11].durationSec)
        assertEquals(0L, bars[11].restSec)
        // y-max = tallest stack (300) * 1.2, min 30.
        assertEquals(360.0, ContractionLogic.chartYMaxSec(bars), 0.001)
        assertEquals(30.0, ContractionLogic.chartYMaxSec(emptyList()), 0.001)
        // Only last 12 shown.
        val many = (1..15).map { event(it.toLong(), 1, it * 300L, 30) }
        val manyBars = ContractionLogic.chartBars(many, nowMs = 15 * 300_000L)
        assertEquals(12, manyBars.count { it.durationSec == 30L })
    }

    @Test fun contractionGroupingAndRest() {
        val sessions = listOf(
            ContractionSession(id = 1, startEpochMs = 0, endEpochMs = 900_000),
            ContractionSession(id = 2, startEpochMs = 2_000_000, endEpochMs = 2_600_000),
            ContractionSession(id = 3, startEpochMs = 3_000_000, endEpochMs = 3_100_000)
        )
        val events = listOf(
            event(1, 1, 0, 60), event(2, 1, 300, 45),
            event(3, 2, 2000, 50)
            // session 3 has no events -> filtered out
        )
        val groups = ContractionLogic.groupSessions(sessions, events)
        assertEquals(listOf(2L, 1L), groups.map { it.session.id })
        // Events newest first within a session.
        assertEquals(listOf(2L, 1L), groups[1].events.map { it.id })
        assertEquals(240L, ContractionLogic.restAfterSec(events[0], events))
        assertNull(ContractionLogic.restAfterSec(events[1], events.filter { it.sessionId == 1L }))
        assertEquals("12:05", ContractionLogic.formatTimer(725))
    }
}
