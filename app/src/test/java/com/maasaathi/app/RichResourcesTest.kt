package com.maasaathi.app

import com.maasaathi.app.content.BabyNamesCatalog
import com.maasaathi.app.content.RichResourceCatalogs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifies integrity of all staged local JSON catalogs and media files
 * (core tier in `assets/media/core/` and Cloudflare-ready tier in `assets/media/cdn/`).
 */
class RichResourcesTest {

    private fun assetsRoot(): File = listOf(
        File("src/main/assets"),
        File("app/src/main/assets"),
    ).first { it.isDirectory }

    private fun assertAssetExists(tierDir: String, relativePath: String) {
        if (relativePath.isBlank()) return
        val file = File(assetsRoot(), "media/$tierDir/$relativePath")
        assertTrue("Missing $tierDir asset: $relativePath (${file.path})", file.isFile)
    }

    @Test
    fun weekMediaExtras_parseAll42WeeksAndResolveMedia() {
        val json = File(assetsRoot(), "data/week_media_extras.json").readText(Charsets.UTF_8)
        val weeks = RichResourceCatalogs.parseWeekMediaExtras(json)
        assertEquals(42, weeks.size)
        assertEquals((1..42).toList(), weeks.map { it.week })

        val cdnDirExists = File(assetsRoot(), "media/cdn").isDirectory
        weeks.forEach { w ->
            assertAssetExists("core", w.fetalImage)
            assertAssetExists("core", w.us2dImage)
            assertAssetExists("core", w.us3dImage)
            if (cdnDirExists) {
                assertAssetExists("cdn", w.bellyImage)
                assertAssetExists("cdn", w.babySizeImage)
            }
        }
        // Week 20 must have full media + twins + analyses
        val wk20 = weeks.first { it.week == 20 }
        assertTrue(wk20.fetalImage.isNotBlank())
        assertTrue(wk20.us2dImage.isNotBlank())
        assertTrue(wk20.us3dImage.isNotBlank())
        assertTrue(wk20.twins.isNotBlank())
        assertTrue(wk20.analyses.isNotBlank())
    }

    @Test
    fun dailyArticles_parse294DaysAndResolveImages() {
        val json = File(assetsRoot(), "data/daily_articles.json").readText(Charsets.UTF_8)
        val days = RichResourceCatalogs.parseDailyArticles(json)
        assertEquals(294, days.size)
        val cdnDirExists = File(assetsRoot(), "media/cdn").isDirectory
        days.forEach { d ->
            assertTrue("Day ${d.day} body blank", d.body.isNotBlank())
            if (cdnDirExists) assertAssetExists("cdn", d.image)
        }
    }

    @Test
    fun practicalGuides_parse7Categories51ArticlesAndResolveImages() {
        val json = File(assetsRoot(), "data/practical_guides.json").readText(Charsets.UTF_8)
        val cats = RichResourceCatalogs.parsePracticalGuides(json)
        assertEquals(7, cats.size)
        val all = cats.flatMap { it.articles }
        assertEquals(51, all.size)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        val cdnDirExists = File(assetsRoot(), "media/cdn").isDirectory
        all.forEach { a ->
            assertTrue("${a.id} title blank", a.title.isNotBlank())
            assertTrue("${a.id} body blank", a.body.isNotBlank())
            if (cdnDirExists) assertAssetExists("cdn", a.image)
        }
    }

    @Test
    fun mealPlan25_parse125RecipesAcross25DaysAndResolveImages() {
        val json = File(assetsRoot(), "data/meal_plan_25d.json").readText(Charsets.UTF_8)
        val meals = RichResourceCatalogs.parseMealPlan25(json)
        assertEquals(125, meals.size)
        assertEquals((1..25).toSet(), meals.map { it.day }.toSet())
        val cdnDirExists = File(assetsRoot(), "media/cdn").isDirectory
        meals.forEach { m ->
            assertTrue("${m.id} ingredients empty", m.ingredients.isNotEmpty())
            assertTrue("${m.id} steps empty", m.steps.isNotEmpty())
            if (cdnDirExists) assertAssetExists("cdn", m.image)
        }
    }

    @Test
    fun developmentMonthsFruitsAndOriginFlags_resolveOnDisk() {
        for (w in 1..42) {
            assertAssetExists("core", RichResourceCatalogs.developmentMonthAsset(w))
        }
        val cdnDirExists = File(assetsRoot(), "media/cdn").isDirectory
        if (cdnDirExists) {
            for (w in 4..42) {
                val fruitPath = RichResourceCatalogs.fruitPhotoAssetForWeek(w)
                assertNotNull("Week $w should map to a fruit photo", fruitPath)
                assertAssetExists("cdn", fruitPath!!)
            }
        }
        val bnJson = File(assetsRoot(), "data/baby_names.json").readText(Charsets.UTF_8)
        val names = BabyNamesCatalog.parseBabyNamesJson(bnJson)
        assertTrue("Expected >= 10000 merged baby names, got ${names.size}", names.size >= 10_000)
        BabyNamesCatalog.origins(names).forEach { origin ->
            RichResourceCatalogs.originFlagAsset(origin)?.let { flagPath ->
                assertAssetExists("core", flagPath)
            }
        }
    }

    @Test
    fun cloudflareCdnUrls_areConfiguredAndWellFormed() {
        assertEquals(
            "https://bloom-media.evertraillabs.in/v1/days/day1.webp",
            com.maasaathi.app.ui.components.BloomMedia.remoteUrl("days/day1.webp"),
        )
        assertEquals(
            "https://bloom-media.evertraillabs.in/v1/meal_plan/mp_bf_01.webp",
            com.maasaathi.app.ui.components.BloomMedia.remoteUrl("/meal_plan/mp_bf_01.webp"),
        )
    }
}
