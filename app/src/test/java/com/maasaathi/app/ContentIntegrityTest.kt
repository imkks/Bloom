package com.maasaathi.app

import com.maasaathi.app.content.MealKind
import com.maasaathi.app.content.NameGroup
import com.maasaathi.app.content.babyNames
import com.maasaathi.app.content.dailyFocusFor
import com.maasaathi.app.content.dailyFocuses
import com.maasaathi.app.content.learnTopics
import com.maasaathi.app.content.recipes
import com.maasaathi.app.content.recipesFor
import com.maasaathi.app.content.weekGuides
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Offline content library integrity: complete, bilingual, no duplicate ids. */
class ContentIntegrityTest {

    @Test fun weekGuides_cover4To42Once() {
        assertEquals((4..42).toList(), weekGuides.map { it.week })
        weekGuides.forEach { g ->
            listOf(g.babySizeHi, g.babySizeEn, g.babyHi, g.babyEn, g.bodyHi, g.bodyEn,
                g.nutritionHi, g.nutritionEn, g.careActionHi, g.careActionEn,
                g.dangerHi, g.dangerEn, g.questionHi, g.questionEn,
                g.familyTaskHi, g.familyTaskEn).forEach { assertTrue(it.isNotBlank()) }
        }
    }

    @Test fun topics_uniqueIdsAndBilingual() {
        assertTrue(learnTopics.size >= 25)
        assertEquals(learnTopics.size, learnTopics.map { it.id }.toSet().size)
        learnTopics.forEach { t ->
            listOf(t.titleHi, t.titleEn, t.summaryHi, t.summaryEn, t.bodyHi, t.bodyEn)
                .forEach { assertTrue("${t.id} has blank text", it.isNotBlank()) }
            assertTrue(t.minutes in 1..10)
        }
    }

    @Test fun recipes_eachMealCoveredAndBilingual() {
        assertEquals(recipes.size, recipes.map { it.id }.toSet().size)
        MealKind.entries.forEach { meal ->
            assertTrue("$meal needs recipes", recipesFor(meal).size >= 6)
        }
        recipes.forEach { r ->
            assertTrue(r.titleHi.isNotBlank() && r.titleEn.isNotBlank())
            assertTrue(r.ingredientsHi.isNotEmpty() && r.ingredientsEn.isNotEmpty())
            assertEquals(r.ingredientsHi.size, r.ingredientsEn.size)
            assertTrue(r.stepsHi.isNotBlank() && r.stepsEn.isNotBlank())
            assertTrue(r.minutes in 5..90 && r.serves in 1..8)
        }
    }

    @Test fun babyNames_groupsCoveredAndUnique() {
        assertTrue(babyNames.size >= 48)
        assertEquals(babyNames.size, babyNames.map { it.name.lowercase() }.toSet().size)
        NameGroup.entries.forEach { group ->
            assertTrue("$group needs names", babyNames.count { it.group == group } >= 10)
        }
        babyNames.forEach { n ->
            listOf(n.name, n.nameHi, n.meaningHi, n.meaningEn, n.originHi, n.originEn)
                .forEach { assertTrue(it.isNotBlank()) }
        }
    }

    @Test fun dailyFocus_rotatesAndIsStableWithinDay() {
        assertTrue(dailyFocuses.size >= 14)
        val due = LocalDate.of(2026, 9, 1)
        val today = LocalDate.of(2026, 3, 1)
        assertEquals(dailyFocusFor(due, today), dailyFocusFor(due, today))
        val seen = (0 until dailyFocuses.size)
            .map { dailyFocusFor(due, today.plusDays(it.toLong())) }.toSet()
        assertEquals(dailyFocuses.size, seen.size)
        dailyFocuses.forEach { f ->
            listOf(f.titleHi, f.titleEn, f.bodyHi, f.bodyEn)
                .forEach { assertTrue(it.isNotBlank()) }
        }
    }
}
