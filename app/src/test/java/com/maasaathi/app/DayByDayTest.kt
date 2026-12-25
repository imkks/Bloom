package com.maasaathi.app

import com.maasaathi.app.content.DAY_BY_DAY_MAX_DAY
import com.maasaathi.app.content.DAY_BY_DAY_MIN_DAY
import com.maasaathi.app.content.dateForDay
import com.maasaathi.app.content.dayByDaySizes
import com.maasaathi.app.content.dayOfPregnancy
import com.maasaathi.app.content.firstDayOfWeek
import com.maasaathi.app.content.guideForDay
import com.maasaathi.app.content.sizeForWeek
import com.maasaathi.app.content.tipForDay
import com.maasaathi.app.content.trimesterForWeek
import com.maasaathi.app.content.trimesterTips
import com.maasaathi.app.content.weekForDay
import com.maasaathi.app.content.weekGuideFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Day-by-day content: size table, tip pools, day/week/trimester math. */
class DayByDayTest {

    @Test fun sizeTable_covers4To42Once() {
        assertEquals((4..42).toList(), dayByDaySizes.map { it.week })
    }

    @Test fun sizeTable_monotonicWherePresent() {
        val lengths = dayByDaySizes.mapNotNull { it.lengthCm }
        assertEquals(lengths.sorted(), lengths)
        val weights = dayByDaySizes.mapNotNull { it.weightG }
        assertEquals(weights.sorted(), weights)
        // Once a measurement appears it never disappears again.
        val firstLength = dayByDaySizes.indexOfFirst { it.lengthCm != null }
        assertTrue(dayByDaySizes.drop(firstLength).all { it.lengthCm != null })
        val firstWeight = dayByDaySizes.indexOfFirst { it.weightG != null }
        assertTrue(dayByDaySizes.drop(firstWeight).all { it.weightG != null })
    }

    @Test fun sizeTable_earliestWeeksHaveTinyText() {
        dayByDaySizes.forEach { size ->
            if (size.lengthCm == null || size.weightG == null) {
                assertTrue("week ${size.week} needs tiny text",
                    size.tinyHi.isNotBlank() && size.tinyEn.isNotBlank())
            }
        }
        assertEquals(dayByDaySizes.first(), sizeForWeek(1))
        assertEquals(dayByDaySizes.last(), sizeForWeek(99))
    }

    @Test fun tips_atLeast14PerTrimesterAndBilingual() {
        assertEquals(setOf(1, 2, 3), trimesterTips.keys)
        trimesterTips.forEach { (trimester, tips) ->
            assertTrue("trimester $trimester needs 14+ tips", tips.size >= 14)
            tips.forEach { tip ->
                assertTrue(tip.hi.isNotBlank() && tip.en.isNotBlank())
            }
            assertEquals(tips.size, tips.map { it.en }.toSet().size)
        }
    }

    @Test fun guideForDay_clampsToDefinedRange() {
        assertEquals(DAY_BY_DAY_MIN_DAY, guideForDay(0).day)
        assertEquals(DAY_BY_DAY_MIN_DAY, guideForDay(-50).day)
        assertEquals(DAY_BY_DAY_MAX_DAY, guideForDay(DAY_BY_DAY_MAX_DAY + 1).day)
        assertEquals(DAY_BY_DAY_MAX_DAY, guideForDay(10_000).day)
        assertEquals(guideForDay(DAY_BY_DAY_MIN_DAY), guideForDay(-1))
        assertEquals(guideForDay(DAY_BY_DAY_MAX_DAY), guideForDay(999))
    }

    @Test fun guideForDay_isDeterministic() {
        listOf(1, 28, 100, 200, 281, 294).forEach { day ->
            assertEquals(guideForDay(day), guideForDay(day))
            assertEquals(tipForDay(day), guideForDay(day).tip)
        }
    }

    @Test fun guideForDay_weekAndContentWeek() {
        assertEquals(1, guideForDay(1).week)
        assertEquals(1, guideForDay(7).week)
        assertEquals(2, guideForDay(8).week)
        assertEquals(42, guideForDay(294).week)
        // Content week clamps to the 4..42 week-guide range.
        assertEquals(4, guideForDay(1).contentWeek)
        assertEquals(42, guideForDay(294).contentWeek)
        (DAY_BY_DAY_MIN_DAY..DAY_BY_DAY_MAX_DAY).forEach { day ->
            val guide = guideForDay(day)
            assertEquals(weekForDay(day), guide.week)
            assertEquals((day - 1) % 7 + 1, guide.dayInWeek)
            assertEquals(weekGuideFor(guide.contentWeek), guide.weekGuide)
            assertEquals(sizeForWeek(guide.contentWeek), guide.size)
            assertEquals(trimesterForWeek(guide.week), guide.trimester)
        }
    }

    @Test fun guideForDay_tipComesFromTrimesterPoolAndRotates() {
        (DAY_BY_DAY_MIN_DAY..DAY_BY_DAY_MAX_DAY).forEach { day ->
            val guide = guideForDay(day)
            assertTrue(guide.tip in trimesterTips.getValue(guide.trimester))
        }
        // Consecutive days within one trimester give different tips.
        val poolSize = trimesterTips.getValue(2).size
        val seen = (100 until 100 + poolSize).map { tipForDay(it) }.toSet()
        assertEquals(poolSize, seen.size)
    }

    @Test fun dayOfPregnancy_day1IsLmp() {
        val due = LocalDate.of(2026, 9, 1)
        val lmp = due.minusDays(280)
        assertEquals(1, dayOfPregnancy(due, lmp))
        assertEquals(2, dayOfPregnancy(due, lmp.plusDays(1)))
        assertEquals(281, dayOfPregnancy(due, due))
        assertEquals(294, dayOfPregnancy(due, due.plusDays(13)))
        // Raw and unclamped outside the range.
        assertEquals(0, dayOfPregnancy(due, lmp.minusDays(1)))
        assertTrue(dayOfPregnancy(due, due.plusDays(60)) > DAY_BY_DAY_MAX_DAY)
    }

    @Test fun dateForDay_roundTripsWithDayOfPregnancy() {
        val due = LocalDate.of(2026, 9, 1)
        listOf(1, 50, 140, 281, 294).forEach { day ->
            assertEquals(day, dayOfPregnancy(due, dateForDay(due, day)))
        }
        assertEquals(dateForDay(due, 1), dateForDay(due, -10))
        assertEquals(dateForDay(due, 294), dateForDay(due, 999))
    }

    @Test fun trimester_boundaries() {
        assertEquals(1, trimesterForWeek(1))
        assertEquals(1, trimesterForWeek(13))
        assertEquals(2, trimesterForWeek(14))
        assertEquals(2, trimesterForWeek(27))
        assertEquals(3, trimesterForWeek(28))
        assertEquals(3, trimesterForWeek(42))
        // Same boundaries reached through days: week 14 starts day 92,
        // week 28 starts day 190.
        assertEquals(1, guideForDay(91).trimester)
        assertEquals(2, guideForDay(92).trimester)
        assertEquals(2, guideForDay(189).trimester)
        assertEquals(3, guideForDay(190).trimester)
    }

    @Test fun firstDayOfWeek_matchesWeekForDay() {
        (1..42).forEach { week ->
            assertEquals(week, weekForDay(firstDayOfWeek(week)))
            assertEquals(1, guideForDay(firstDayOfWeek(week)).dayInWeek)
        }
        assertEquals(1, firstDayOfWeek(0))
        assertEquals(firstDayOfWeek(42), firstDayOfWeek(99))
    }
}
