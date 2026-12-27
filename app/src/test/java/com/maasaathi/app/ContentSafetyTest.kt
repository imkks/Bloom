package com.maasaathi.app

import com.maasaathi.app.content.RichResourceCatalogs
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Content-safety lint for the imported JSON corpora (daily articles,
 * practical guides, meal plan, week extras).
 *
 * These texts were imported wholesale and once contained fetal-sex
 * determination encouragement (prohibited in India under PCPNDT),
 * reduced-movement reassurance, ungated supplement dosages and
 * thresholds, a blanket aspirin/ibuprofen claim, and a rating
 * solicitation inside health content. This test keeps those classes
 * out. Patterns target determination/selection phrasing specifically,
 * so legitimate sexual-health content ("sex" in the Sex guides) and
 * recipe quantities (g, ml, tsp) stay fine.
 */
class ContentSafetyTest {

    private fun assetsRoot(): File = listOf(
        File("src/main/assets"),
        File("app/src/main/assets"),
    ).first { it.isDirectory }

    /** location -> every user-visible text field in the four corpora. */
    private fun corpusTexts(): Map<String, String> {
        val texts = linkedMapOf<String, String>()
        val daily = RichResourceCatalogs.parseDailyArticles(
            File(assetsRoot(), "data/daily_articles.json").readText(Charsets.UTF_8),
        )
        daily.forEach { texts["daily day ${it.day}"] = "${it.title}\n${it.body}\n${it.todo}" }

        val guides = RichResourceCatalogs.parsePracticalGuides(
            File(assetsRoot(), "data/practical_guides.json").readText(Charsets.UTF_8),
        )
        guides.forEach { cat ->
            texts["guide category ${cat.key}"] = "${cat.title}\n${cat.summary}"
            cat.articles.forEach { texts["guide ${it.id}"] = "${it.title}\n${it.body}" }
        }

        val weeks = RichResourceCatalogs.parseWeekMediaExtras(
            File(assetsRoot(), "data/week_media_extras.json").readText(Charsets.UTF_8),
        )
        weeks.forEach { texts["week ${it.week}"] = "${it.twins}\n${it.analyses}" }

        val meals = RichResourceCatalogs.parseMealPlan25(
            File(assetsRoot(), "data/meal_plan_25d.json").readText(Charsets.UTF_8),
        )
        meals.forEach {
            texts["meal ${it.id}"] =
                (listOf(it.title) + it.ingredients + it.steps).joinToString("\n")
        }
        return texts
    }

    private fun assertAbsent(label: String, patterns: List<Regex>) {
        val hits = mutableListOf<String>()
        corpusTexts().forEach { (where, text) ->
            patterns.forEach { pattern ->
                pattern.find(text)?.let { hits += "$where: \"${it.value}\"" }
            }
        }
        assertTrue("$label found in content corpora:\n" + hits.joinToString("\n"), hits.isEmpty())
    }

    @Test
    fun corpora_haveNoFetalSexDeterminationOrSelection() {
        assertAbsent(
            "Fetal-sex determination/selection",
            listOf(
                Regex("""(?i)\bgender\b"""),
                Regex("""(?i)\bsex of (the|your|a) baby\b"""),
                Regex("""(?i)\bboy or (a )?girl\b"""),
                Regex("""(?i)\bconceive a (boy|girl)\b"""),
                Regex("""(?i)\bdetermin\w* the sex\b"""),
                Regex("""(?i)\b(find out|reveal\w*|know|tell\w*)[^.]{0,40}\b(boy|girl|sex)\b"""),
                Regex("""(?i)\bsex[- ]selection\b"""),
            ),
        )
    }

    @Test
    fun corpora_haveNoRatingSolicitation() {
        assertAbsent(
            "Rating solicitation",
            listOf(
                Regex("""(?i)\brate (this|the) app\b"""),
                Regex("""(?i)\b[1-5] stars\b"""),
                Regex("""(?i)\bfive stars\b"""),
            ),
        )
    }

    @Test
    fun corpora_haveNoUngatedDosagesOrThresholds() {
        assertAbsent(
            "Ungated dosage/threshold",
            listOf(
                // Supplement doses; recipe quantities use g/ml/tsp and stay legal.
                Regex("""(?i)\b\d+\s?(mg|mcg|µg)\b"""),
                Regex("""(?i)\b140\s?(bpm|beats per minute)\b"""),
                // Self-managed blood-pressure cut-offs without clinician framing.
                Regex("""\b1\d{2}/\d{2}\b"""),
                // Blanket claims deter prescribed low-dose aspirin; any future
                // mention must be clinician-qualified and reviewed here first.
                Regex("""(?i)\b(aspirin|ibuprofen)\b"""),
            ),
        )
    }

    @Test
    fun corpora_haveNoReducedMovementReassurance() {
        assertAbsent(
            "Reduced-movement reassurance",
            listOf(
                Regex("""(?i)\b(shouldn'?t|don'?t|do not|no need to) worry\b[^.]{0,80}\b(move|movement|kick)"""),
                Regex("""(?i)\bmovements? (become|get|are) less[^.]{0,60}\b(normal|fine|okay|nothing)\b"""),
                Regex("""(?i)\bless active\b[^.]{0,60}\b(normal|fine|nothing to worry)\b"""),
            ),
        )
        // The safe guidance itself must stay: less movement than usual
        // means contact a clinician today, with no invented count.
        val day196 = corpusTexts()["daily day 196"].orEmpty()
        assertTrue(
            "Day 196 must keep same-day movement guidance",
            day196.contains("Less movement than usual", ignoreCase = true) &&
                day196.contains("contact your doctor or midwife today", ignoreCase = true),
        )
    }

    @Test
    fun corpora_haveNoPapayaPineappleBan() {
        // Aligns with the FAQ: ripe papaya/pineapple in food amounts are
        // generally fine; unripe/green papaya is the caution.
        assertAbsent(
            "Papaya/pineapple ban",
            listOf(Regex("""(?i)especially papaya and pineapple""")),
        )
    }
}
