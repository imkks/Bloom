package com.maasaathi.app

import com.maasaathi.app.content.DietFilter
import com.maasaathi.app.content.DietKind
import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.groceryItemId
import com.maasaathi.app.content.groceryList
import com.maasaathi.app.content.metaFor
import com.maasaathi.app.content.normaliseIngredient
import com.maasaathi.app.content.allRecipes58
import com.maasaathi.app.content.extraRecipeMeta
import com.maasaathi.app.content.recipeMeta
import com.maasaathi.app.content.recipes
import com.maasaathi.app.content.trimesterForDueDate
import com.maasaathi.app.content.trimesterForWeek
import com.maasaathi.app.content.weeklyPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Weekly meal planner: metadata coverage, plan shape, filters, grocery. */
class MealPlannerTest {

    @Test fun metadata_coversExactlyThe58Recipes() {
        // Lane D: original 18 + 40 new = 58, all with metadata.
        assertEquals(18, recipes.size)
        assertEquals(58, allRecipes58.size)
        assertEquals(allRecipes58.map { it.id }.toSet(),
            recipeMeta.keys + extraRecipeMeta.keys)
        (recipeMeta.values + extraRecipeMeta.values).forEach { meta ->
            assertTrue(meta.trimesters.isNotEmpty())
            assertTrue(meta.trimesters.all { it in 1..3 })
        }
    }

    @Test fun metadata_dietTagsMatchIngredients() {
        assertEquals(DietKind.Egg, recipeMeta.getValue("egg_veg_toast").diet)
        assertEquals(DietKind.NonVeg, recipeMeta.getValue("fish_rice").diet)
        assertEquals(DietKind.NonVeg, recipeMeta.getValue("chicken_curry").diet)
        val vegIds = recipeMeta.filterValues { it.diet == DietKind.Veg }.keys
        assertEquals(15, vegIds.size)
        // Paneer / fish / chicken / oats are not tagged low-cost.
        listOf("paneer_veg", "fish_rice", "chicken_curry", "oats_milk_fruit")
            .forEach { assertTrue(it, !recipeMeta.getValue(it).lowCost) }
    }

    @Test fun plan_shape7x3ForEveryTrimesterDietAndCost() {
        for (trimester in 1..3) for (diet in DietFilter.entries)
            for (lowCost in listOf(false, true)) for (offset in listOf(0, 1, 5, -2)) {
                val plan = weeklyPlan(trimester, diet, lowCost, offset)
                assertEquals(7, plan.days.size)
                assertEquals((0..6).toList(), plan.days.map { it.dayIndex })
                plan.days.forEach { day ->
                    assertEquals(3, day.meals.size)
                    assertEquals(MealKind.Breakfast, day.breakfast.meal)
                    assertEquals(MealKind.Lunch, day.lunch.meal)
                    assertEquals(MealKind.Dinner, day.dinner.meal)
                    // No recipe twice in one day.
                    assertEquals(3, day.meals.map { it.id }.toSet().size)
                }
            }
    }

    @Test fun plan_vegContainsNoEggOrNonVeg_eggOkContainsNoNonVeg() {
        for (trimester in 1..3) for (offset in 0..3) {
            weeklyPlan(trimester, DietFilter.VegOnly, weekOffset = offset)
                .days.flatMap { it.meals }
                .forEach { assertEquals(it.id, DietKind.Veg, metaFor(it).diet) }
            weeklyPlan(trimester, DietFilter.EggOk, weekOffset = offset)
                .days.flatMap { it.meals }
                .forEach { assertTrue(it.id, metaFor(it).diet != DietKind.NonVeg) }
        }
    }

    @Test fun plan_lowCostOnlyUsesOnlyLowCostRecipes() {
        // With the current metadata every meal kind keeps a low-cost pool
        // in every trimester/diet, so the documented fallback never fires
        // and a low-cost plan must be strictly low-cost.
        for (trimester in 1..3) for (diet in DietFilter.entries) {
            weeklyPlan(trimester, diet, lowCostOnly = true, weekOffset = 2)
                .days.flatMap { it.meals }
                .forEach { assertTrue(it.id, metaFor(it).lowCost) }
        }
    }

    @Test fun plan_respectsTrimesterTags() {
        for (trimester in 1..3) {
            weeklyPlan(trimester, DietFilter.All, weekOffset = 1)
                .days.flatMap { it.meals }
                .forEach { assertTrue(it.id, trimester in metaFor(it).trimesters) }
        }
        // Heavier / strong-smelling meals are not suggested in trimester 1.
        val firstTrimesterIds = weeklyPlan(1).days.flatMap { it.meals }.map { it.id }.toSet()
        listOf("chickpea_curry", "fish_rice", "chicken_curry", "bean_stew")
            .forEach { assertTrue(it, it !in firstTrimesterIds) }
    }

    @Test fun plan_isDeterministicAndNextWeekDiffers() {
        assertEquals(weeklyPlan(2, DietFilter.VegOnly, true, 3),
            weeklyPlan(2, DietFilter.VegOnly, true, 3))
        val thisWeek = weeklyPlan(2).days.flatMap { it.meals }.map { it.id }
        val nextWeek = weeklyPlan(2, weekOffset = 1).days.flatMap { it.meals }.map { it.id }
        assertNotEquals(thisWeek, nextWeek)
    }

    @Test fun plan_spreadsRepeatsEvenlyAndNeverBackToBack() {
        for (trimester in 1..3) {
            val plan = weeklyPlan(trimester, DietFilter.All)
            listOf(MealKind.Breakfast, MealKind.Lunch, MealKind.Dinner).forEach { kind ->
                val ids = plan.days.map { day ->
                    day.meals.first { it.meal == kind }.id
                }
                val counts = ids.groupingBy { it }.eachCount().values
                assertTrue("$kind counts $counts", counts.max() - counts.min() <= 1)
                ids.zipWithNext().forEach { (a, b) -> assertNotEquals(a, b) }
            }
        }
    }

    @Test fun grocery_dedupesNormalisedAndKeepsStableOrder() {
        val plan = weeklyPlan(2, DietFilter.VegOnly)
        val english = groceryList(plan, hindi = false)
        val hindi = groceryList(plan, hindi = true)
        assertTrue(english.isNotEmpty() && hindi.isNotEmpty())
        // No duplicates under normalisation, in either language.
        assertEquals(english.size, english.map { normaliseIngredient(it) }.toSet().size)
        assertEquals(hindi.size, hindi.map { normaliseIngredient(it) }.toSet().size)
        // Stable: same plan, same list, same order.
        assertEquals(english, groceryList(plan, hindi = false))
        // Every line comes from the week's recipes; shared staples appear once.
        val allLines = plan.days.flatMap { it.meals }.flatMap { it.ingredientsEn }
        assertTrue(allLines.containsAll(english))
        assertTrue(english.size < allLines.size)
        assertTrue(english.count { normaliseIngredient(it) == "salt to taste" } <= 1)
    }

    @Test fun groceryItemId_isStableAndNormalised() {
        assertEquals(groceryItemId("Salt to taste"), groceryItemId("  salt   to taste "))
        assertTrue(groceryItemId("1 cup rice").startsWith("grocery:"))
        assertNotEquals(groceryItemId("1 cup rice"), groceryItemId("2 cups rice"))
    }

    @Test fun trimesterHelpers_boundaries() {
        assertEquals(1, trimesterForWeek(1))
        assertEquals(1, trimesterForWeek(13))
        assertEquals(2, trimesterForWeek(14))
        assertEquals(2, trimesterForWeek(27))
        assertEquals(3, trimesterForWeek(28))
        assertEquals(3, trimesterForWeek(42))

        val today = LocalDate.of(2026, 12, 26).toEpochDay()
        assertNull(trimesterForDueDate(null, today))
        // Due in 280 days -> week 1; due in 100 days -> week 26 (T2);
        // due in 30 days -> week 36 (T3).
        assertEquals(1, trimesterForDueDate(today + 280, today))
        assertEquals(2, trimesterForDueDate(today + 100, today))
        assertEquals(3, trimesterForDueDate(today + 30, today))
    }
}
