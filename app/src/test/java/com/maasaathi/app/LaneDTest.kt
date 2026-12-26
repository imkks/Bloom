package com.maasaathi.app

import com.maasaathi.app.content.CardCategory
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.allRecipes58
import com.maasaathi.app.content.cardBandForWeek
import com.maasaathi.app.content.cmToInches
import com.maasaathi.app.content.dailyCardFor
import com.maasaathi.app.content.dailyCardForDate
import com.maasaathi.app.content.fruitPhraseEn
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.fruitSizes
import com.maasaathi.app.content.gramsToKg
import com.maasaathi.app.content.gramsToOunces
import com.maasaathi.app.content.gramsToPounds
import com.maasaathi.app.content.lengthKindEn
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.mealRotation17
import com.maasaathi.app.content.metaFor
import com.maasaathi.app.content.recipeById
import com.maasaathi.app.content.recipeTiming
import com.maasaathi.app.content.recipesFor
import com.maasaathi.app.content.rotationDayForEpochDay
import com.maasaathi.app.content.timingFor
import com.maasaathi.app.content.weekCardsFor
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.feature.DoctorSummaryInput
import com.maasaathi.app.feature.doctorSummaryText
import com.maasaathi.app.feature.weekShareText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Lane D: date-math parity, fruit/dimensions exact tables, categorized
 * cards + daily selection, 58-recipe corpus + 17x5 rotation coverage,
 * share-text builders. Pure JVM.
 */
class LaneDTest {

    // ---- 1. Date math parity ----

    @Test fun trimester_boundaries13_14_27_28() {
        assertEquals(1, PregnancyCalendar.trimesterForWeek(1))
        assertEquals(1, PregnancyCalendar.trimesterForWeek(13))
        assertEquals(2, PregnancyCalendar.trimesterForWeek(14))
        assertEquals(2, PregnancyCalendar.trimesterForWeek(27))
        assertEquals(3, PregnancyCalendar.trimesterForWeek(28))
        assertEquals(3, PregnancyCalendar.trimesterForWeek(42))
    }

    @Test fun month_mappingAndReverse() {
        val expected = mapOf(
            1 to 1, 4 to 1, 5 to 2, 8 to 2, 9 to 3, 13 to 3, 14 to 4, 17 to 4,
            18 to 5, 21 to 5, 22 to 6, 26 to 6, 27 to 7, 30 to 7, 31 to 8,
            35 to 8, 36 to 9, 42 to 9,
        )
        expected.forEach { (week, month) ->
            assertEquals("week $week", month, PregnancyCalendar.monthForWeek(week))
        }
        assertEquals(1, PregnancyCalendar.defaultWeekForMonth(1))
        assertEquals(5, PregnancyCalendar.defaultWeekForMonth(2))
        assertEquals(9, PregnancyCalendar.defaultWeekForMonth(3))
        assertEquals(14, PregnancyCalendar.defaultWeekForMonth(4))
        assertEquals(18, PregnancyCalendar.defaultWeekForMonth(5))
        assertEquals(23, PregnancyCalendar.defaultWeekForMonth(6))
        assertEquals(28, PregnancyCalendar.defaultWeekForMonth(7))
        assertEquals(32, PregnancyCalendar.defaultWeekForMonth(8))
        assertEquals(36, PregnancyCalendar.defaultWeekForMonth(9))
        // Reverse default always lands inside its month.
        for (month in 1..9) {
            assertEquals(month, PregnancyCalendar.monthForWeek(
                PregnancyCalendar.defaultWeekForMonth(month)))
            assertTrue(PregnancyCalendar.defaultWeekForMonth(month) in
                PregnancyCalendar.weeksInMonth(month))
        }
    }

    @Test fun weekClamp_parityAndDisplay() {
        val lmp = LocalDate.of(2026, 1, 1)
        // Reference: days/7 clamped 1..42 (day 0..13 both "week 1").
        assertEquals(1, PregnancyCalendar.parityWeek(lmp, lmp))
        assertEquals(1, PregnancyCalendar.parityWeek(lmp, lmp.plusDays(13)))
        assertEquals(2, PregnancyCalendar.parityWeek(lmp, lmp.plusDays(14)))
        assertEquals(42, PregnancyCalendar.parityWeek(lmp, lmp.plusDays(400)))
        assertEquals(1, PregnancyCalendar.parityWeek(lmp, lmp.minusDays(30)))
        // Bloom display week (completed + 1) clamped to the same range.
        val due = PregnancyMath.dueDateFromLmp(lmp)
        assertEquals(1, PregnancyCalendar.displayWeekClamped(due, lmp))
        assertEquals(42, PregnancyCalendar.displayWeekClamped(due, due.plusDays(60)))
    }

    @Test fun dueLmp_roundTripAndDaysLeftProgressOverdue() {
        val lmp = LocalDate.of(2025, 6, 5)
        val due = PregnancyMath.dueDateFromLmp(lmp)
        assertEquals(lmp, PregnancyMath.lmpFromDueDate(due))
        assertEquals(due, PregnancyMath.dueDateFromLmp(PregnancyMath.lmpFromDueDate(due)))
        assertEquals(280L, PregnancyCalendar.daysLeft(lmp, lmp))
        assertEquals(0L, PregnancyCalendar.daysLeft(lmp, due))
        assertEquals(-5L, PregnancyCalendar.daysLeft(lmp, due.plusDays(5)))
        assertEquals(280L - 24 * 7, PregnancyCalendar.daysLeftForSelectedWeek(24))
        assertEquals(0f, PregnancyCalendar.progressFraction(lmp, lmp), 0.001f)
        assertEquals(0.5f, PregnancyCalendar.progressFraction(lmp, lmp.plusDays(140)), 0.001f)
        assertEquals(1f, PregnancyCalendar.progressFraction(lmp, due.plusDays(30)), 0.001f)
        assertEquals(0.01f, PregnancyCalendar.ringFraction(lmp, lmp), 0.001f)
        assertFalse(PregnancyCalendar.isOverdue(lmp, due.minusDays(1)))
        assertTrue(PregnancyCalendar.isOverdue(lmp, due))
        assertTrue(PregnancyCalendar.isOverdue(lmp, due.plusDays(3)))
        assertEquals(3L, PregnancyCalendar.daysOverdue(lmp, due.plusDays(3)))
        assertEquals(0L, PregnancyCalendar.daysOverdue(lmp, due.minusDays(3)))
    }

    @Test fun headerParts_referenceStyle() {
        assertEquals(24 to 3, PregnancyCalendar.headerParts(24, 24, 3))
        assertEquals(24 to null, PregnancyCalendar.headerParts(24, 24, 0))
        assertEquals(20 to null, PregnancyCalendar.headerParts(20, 24, 3))
        assertEquals(42 to null, PregnancyCalendar.headerParts(42, 42, 3))
    }

    // ---- 2. Fruit + dimensions exact ----

    @Test fun fruitTable_weeks4To42Exact() {
        assertEquals((4..42).toList(), fruitSizes.map { it.week })
        assertEquals("poppy seed", fruitSizeForWeek(4)?.fruitEn)
        assertEquals("blueberry", fruitSizeForWeek(7)?.fruitEn)
        assertEquals("peach", fruitSizeForWeek(13)?.fruitEn)
        assertEquals("papaya", fruitSizeForWeek(24)?.fruitEn)
        assertEquals("watermelon", fruitSizeForWeek(40)?.fruitEn)
        assertEquals("big watermelon", fruitSizeForWeek(42)?.fruitEn)
        assertNull(fruitSizeForWeek(3))
        assertEquals(42, fruitSizeForWeek(99)?.week)
        fruitSizes.forEach {
            assertTrue(it.fruitEn.isNotBlank() && it.fruitHi.isNotBlank())
        }
    }

    @Test fun dimensions_exactTablesAndLabels() {
        // Length weeks 5..42, weight weeks 7..42 (map §3.3).
        assertNull(fruitSizeForWeek(4)?.lengthCm)
        assertEquals(0.3, fruitSizeForWeek(5)?.lengthCm!!, 0.0)
        // Week 7 = 1.0 cm code value (dead JSON said 1.2 — documented).
        assertEquals(1.0, fruitSizeForWeek(7)?.lengthCm!!, 0.0)
        assertEquals(15.3, fruitSizeForWeek(19)?.lengthCm!!, 0.0)
        assertEquals(25.6, fruitSizeForWeek(20)?.lengthCm!!, 0.0)
        assertEquals(46.3, fruitSizeForWeek(35)?.lengthCm!!, 0.0)
        assertEquals(52.6, fruitSizeForWeek(42)?.lengthCm!!, 0.0)
        assertNull(fruitSizeForWeek(6)?.weightG)
        assertEquals(1.0, fruitSizeForWeek(7)?.weightG!!, 0.0)
        assertEquals(1.3, fruitSizeForWeek(8)?.weightG!!, 0.0)
        assertEquals(3597.0, fruitSizeForWeek(41)?.weightG!!, 0.0)
        assertEquals(3700.0, fruitSizeForWeek(42)?.weightG!!, 0.0)
        // Monotonic non-decreasing wherever present.
        val lengths = fruitSizes.mapNotNull { it.lengthCm }
        assertEquals(lengths.sorted(), lengths)
        val weights = fruitSizes.mapNotNull { it.weightG }
        assertEquals(weights.sorted(), weights)
        // Crown-rump <= 19, head-toe >= 20; size-of < 18, weighs-like >= 18.
        assertEquals("crown to rump", lengthKindEn(fruitSizeForWeek(19)!!))
        assertEquals("head to toe", lengthKindEn(fruitSizeForWeek(20)!!))
        assertTrue(fruitPhraseEn(fruitSizeForWeek(17)!!).startsWith("About the size of"))
        assertTrue(fruitPhraseEn(fruitSizeForWeek(18)!!).startsWith("Weighs about"))
    }

    @Test fun conversions_referenceDivisors() {
        assertEquals(10.0, cmToInches(25.4), 0.001)
        assertEquals(1.0, gramsToOunces(28.3495), 0.001)
        assertEquals(1.0, gramsToPounds(453.592), 0.001)
        assertEquals(1.5, gramsToKg(1500.0), 0.001)
        assertEquals("7.4 cm", lengthLabel(fruitSizeForWeek(13)!!, inches = false))
        assertEquals("2.9 in", lengthLabel(fruitSizeForWeek(13)!!, inches = true))
        assertEquals("240 g", weightLabel(fruitSizeForWeek(19)!!, imperial = false))
        assertEquals("1.5 kg", weightLabel(fruitSizeForWeek(31)!!, imperial = false))
        assertEquals("8.5 oz", weightLabel(fruitSizeForWeek(19)!!, imperial = true))
        assertTrue(weightLabel(fruitSizeForWeek(40)!!, imperial = true)!!.contains("lb"))
        assertNull(lengthLabel(fruitSizeForWeek(4)!!, inches = false))
        assertNull(weightLabel(fruitSizeForWeek(5)!!, imperial = false))
    }

    // ---- 3. Categorized cards + daily selection ----

    @Test fun weekCards_allSevenCategoriesEveryWeek() {
        for (week in 4..42) {
            val cards = weekCardsFor(week)
            assertEquals(7, cards.size)
            assertEquals(CardCategory.entries.toSet(), cards.map { it.category }.toSet())
            cards.forEach {
                assertEquals(week, it.week)
                assertTrue(it.bodyEn.isNotBlank() && it.bodyHi.isNotBlank())
            }
            assertEquals(cards.size, cards.map { it.id }.toSet().size)
        }
        assertEquals(0, cardBandForWeek(4))
        assertEquals(9, cardBandForWeek(42))
    }

    @Test fun dailyCard_weekDaySelection() {
        // Same key, same card; category rotates across the week.
        assertEquals(dailyCardFor(24, 3), dailyCardFor(24, 3))
        val categories = (0..6).map { dailyCardFor(24, it).category }.toSet()
        assertEquals(7, categories.size)
        // Clamps: early weeks to 4, past-40 reuses week 40 set.
        assertEquals(4, dailyCardFor(1, 0).week)
        assertEquals(40, dailyCardFor(42, 0).week)
        // Date-based selection is stable within a day and advances.
        val due = LocalDate.of(2026, 9, 1)
        val today = due.minusWeeks(16)
        assertEquals(dailyCardForDate(due, today), dailyCardForDate(due, today))
        assertTrue(dailyCardForDate(due, today).id != dailyCardForDate(due, today.plusDays(1)).id)
    }

    // ---- 4. Recipes 58 + rotation ----

    @Test fun recipes58_corpusComplete() {
        assertEquals(58, allRecipes58.size)
        assertEquals(58, allRecipes58.map { it.id }.toSet().size)
        assertEquals(14, recipesFor(MealKind.Breakfast).size)
        assertEquals(14, recipesFor(MealKind.Lunch).size)
        assertEquals(14, recipesFor(MealKind.Dinner).size)
        assertEquals(16, recipesFor(MealKind.Snack).size)
        allRecipes58.forEach { r ->
            assertTrue(r.id, r.titleHi.isNotBlank() && r.titleEn.isNotBlank())
            assertTrue(r.id, r.stepsHi.isNotBlank() && r.stepsEn.isNotBlank())
            assertEquals(r.id, r.ingredientsHi.size, r.ingredientsEn.size)
            assertTrue(r.id, r.ingredientsHi.isNotEmpty())
            assertTrue(r.id, r.serves in 1..8)
            // Prep/cook split exists and sums to the total.
            val timing = timingFor(r)
            assertEquals(r.id, r.minutes, timing.prepMinutes + timing.cookMinutes)
            assertTrue(metaFor(r).trimesters.all { it in 1..3 })
        }
        assertEquals(allRecipes58.map { it.id }.toSet(), recipeTiming.keys)
    }

    @Test fun rotation17x5_all58ReachableSlotKindsMatch() {
        assertEquals(17, mealRotation17.size)
        assertEquals((0..16).toList(), mealRotation17.map { it.dayIndex })
        val used = mealRotation17.flatMap { it.recipeIds }
        assertEquals(85, used.size)
        assertEquals(allRecipes58.map { it.id }.toSet(), used.toSet())
        mealRotation17.forEach { day ->
            assertEquals(MealKind.Breakfast, recipeById(day.breakfastId)?.meal)
            assertEquals(MealKind.Snack, recipeById(day.snackAmId)?.meal)
            assertEquals(MealKind.Lunch, recipeById(day.lunchId)?.meal)
            assertEquals(MealKind.Snack, recipeById(day.snackPmId)?.meal)
            assertEquals(MealKind.Dinner, recipeById(day.dinnerId)?.meal)
            assertEquals(5, day.recipes.size)
        }
        // epochDay % 17 selection, including negative epoch days.
        assertEquals(0, rotationDayForEpochDay(0).dayIndex)
        assertEquals(0, rotationDayForEpochDay(17).dayIndex)
        assertEquals(16, rotationDayForEpochDay(-1).dayIndex)
        val base = LocalDate.of(2026, 12, 26).toEpochDay()
        assertEquals(
            Math.floorMod(base, 17L).toInt(),
            rotationDayForEpochDay(base).dayIndex,
        )
    }

    // ---- 6. Share text builders ----

    @Test fun weekShareText_contents() {
        val text = weekShareText(24, fruitSizeForWeek(24), 112, hindi = false)
        assertTrue(text.contains("Week 24"))
        assertTrue(text.contains("papaya"))
        assertTrue(text.contains("112 days"))
        val overdue = weekShareText(41, fruitSizeForWeek(41), -3, hindi = false)
        assertTrue(overdue.contains("Waiting for baby"))
        val hindi = weekShareText(24, fruitSizeForWeek(24), 112, hindi = true)
        assertTrue(hindi.contains("सप्ताह 24"))
    }

    @Test fun doctorSummary_omitsEmptySections() {
        val full = doctorSummaryText(
            DoctorSummaryInput(
                name = "Test", week = 24, trimester = 2,
                dueDateText = "1 Sep 2026", bloodGroup = "O+",
                facilityName = "Clinic", recentBp = listOf("1 Jan: 110/70"),
                recentWeights = listOf("1 Jan: 60.0 kg"),
                recentSymptoms = listOf("1 Jan — headache"),
                nextAppointmentText = "15 Jan 2026",
                questions = listOf("When is the next scan?"),
                hindi = false,
            )
        )
        assertTrue(full.contains("Week 24"))
        assertTrue(full.contains("110/70"))
        assertTrue(full.contains("When is the next scan?"))
        assertTrue(full.contains("not medical advice"))
        val sparse = doctorSummaryText(
            DoctorSummaryInput(
                name = "", week = 10, trimester = 1, dueDateText = "1 Sep 2026",
                bloodGroup = "", facilityName = "", recentBp = emptyList(),
                recentWeights = emptyList(), recentSymptoms = emptyList(),
                nextAppointmentText = null, questions = emptyList(), hindi = false,
            )
        )
        assertFalse(sparse.contains("blood pressure"))
        assertFalse(sparse.contains("Questions"))
    }
}
