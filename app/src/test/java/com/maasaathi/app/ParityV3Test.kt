package com.maasaathi.app

import com.maasaathi.app.content.BabyNamesCatalog
import com.maasaathi.app.content.FaqCategory
import com.maasaathi.app.content.GuideDeckKind
import com.maasaathi.app.content.NameGroup
import com.maasaathi.app.content.QuickTipTheme
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.actualSizeForWeek
import com.maasaathi.app.content.anatomyPointsForWeek
import com.maasaathi.app.content.babyStudioPoints
import com.maasaathi.app.content.birthPlanCategories
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.guideStepsFor
import com.maasaathi.app.content.hospitalBagTemplates
import com.maasaathi.app.content.pregnancyFaqs
import com.maasaathi.app.content.questionCategories
import com.maasaathi.app.content.quickTipsForWeek
import com.maasaathi.app.content.shoppingCategories
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.sizeLensEntries
import com.maasaathi.app.content.weeklyTodoItems
import com.maasaathi.app.content.weeklyTodosForWeek
import com.maasaathi.app.data.AppLockUtil
import com.maasaathi.app.data.BackupJson
import com.maasaathi.app.data.BirthPlanSelection
import com.maasaathi.app.data.BirthPlanStatus
import com.maasaathi.app.data.BloomSnapshot
import com.maasaathi.app.data.HospitalBagItem
import com.maasaathi.app.data.HospitalBagKind
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.Profile
import com.maasaathi.app.data.Question
import com.maasaathi.app.data.VisitRecord
import com.maasaathi.app.data.applyPlan
import com.maasaathi.app.data.buildNamedMilestonesForTimeline
import com.maasaathi.app.data.namedPregnancyMilestones
import com.maasaathi.app.data.planImport
import com.maasaathi.app.feature.DoctorSummaryInput
import com.maasaathi.app.feature.doctorSummaryText
import com.maasaathi.app.feature.formatBirthPlanText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/**
 * Unit tests for Bloom Pregnancy+ 7.6 offline parity & UX elevation:
 *  - 3-lens size guide, Baby Studio POIs & actual-size scale
 *  - 14-category Birth Plan & 4-bag Hospital Bag templates
 *  - 80 categorized Doctor Questions, 148 week-anchored To-Dos, 10-cat Shopping
 *  - Weekly Quick Tips, 36 Pregnancy FAQs, Illustrated Guide placeholders
 *  - 5,650+ curated Baby Names JSON catalog & filters
 *  - Cycle-adjusted LMP, conception due date, PIN lock hashing
 *  - Backup v5 round-trip + idempotency + v4 backward compatibility
 */
class ParityV3Test {

    @Test
    fun sizeGuideLenses_coverWeeks4To42Bilingual() {
        assertEquals((4..42).toList(), sizeLensEntries.map { it.week })
        for (w in 4..42) {
            val size = fruitSizeForWeek(w)!!
            SizeLens.entries.forEach { lens ->
                assertTrue(sizeComparisonPhraseEn(size, lens).isNotBlank())
                assertTrue(sizeComparisonPhraseHi(size, lens).isNotBlank())
            }
        }
    }

    @Test
    fun babyStudio_hasThreePoisPerWeekAndValidActualSize() {
        assertEquals(37 * 3, babyStudioPoints.size)
        assertEquals(babyStudioPoints.size, babyStudioPoints.map { it.id }.toSet().size)
        for (w in 4..40) {
            val pts = anatomyPointsForWeek(w)
            assertEquals("Week $w should have 3 POIs", 3, pts.size)
            pts.forEach { pt ->
                assertTrue(pt.titleEn.isNotBlank() && pt.titleHi.isNotBlank())
                assertTrue(pt.bodyEn.isNotBlank() && pt.bodyHi.isNotBlank())
                assertTrue(pt.xFrac in 0.05f..0.95f && pt.yFrac in 0.05f..0.95f)
            }
            val actual = actualSizeForWeek(w)
            assertTrue(actual.lengthCm > 0.0)
            assertEquals(w >= 17, actual.isFootScale)
        }
    }

    @Test
    fun birthPlanAndHospitalBag_templatesUniqueAndComplete() {
        assertEquals(14, birthPlanCategories.size)
        val bpItems = birthPlanCategories.flatMap { it.items }
        assertTrue("Expected >= 70 birth plan preferences", bpItems.size >= 70)
        assertEquals(bpItems.size, bpItems.map { it.key }.toSet().size)
        bpItems.forEach { assertTrue(it.labelEn.isNotBlank() && it.labelHi.isNotBlank()) }

        assertEquals(4, hospitalBagTemplates.size)
        assertEquals(HospitalBagKind.SET, hospitalBagTemplates.map { it.bag }.toSet())
        val hbItems = hospitalBagTemplates.flatMap { it.items }
        assertTrue("Expected >= 60 hospital bag items", hbItems.size >= 60)
        assertEquals(hbItems.size, hbItems.map { it.key }.toSet().size)
        hbItems.forEach { assertTrue(it.labelEn.isNotBlank() && it.labelHi.isNotBlank()) }

        val text = formatBirthPlanText(
            listOf(
                BirthPlanSelection("env_dim_light", "environment", status = BirthPlanStatus.PREFER),
                BirthPlanSelection("pain_epidural", "pain_relief", status = BirthPlanStatus.DISCUSS),
                BirthPlanSelection("custom:1", "custom", customText = "Quiet prayer", status = BirthPlanStatus.PREFER),
            ),
            hindi = false,
        )
        assertTrue(text.contains("soft and dim"))
        assertTrue(text.contains("Quiet prayer"))
        assertTrue(text.contains("To discuss"))
    }

    @Test
    fun questionsTodosAndShopping_uniqueKeysAndBilingual() {
        assertEquals(8, questionCategories.size)
        val qs = questionCategories.flatMap { it.questions }
        assertTrue("Expected >= 75 suggested questions", qs.size >= 75)
        assertEquals(qs.size, qs.map { it.key }.toSet().size)
        qs.forEach { assertTrue(it.textEn.isNotBlank() && it.textHi.isNotBlank()) }

        assertEquals(37 * 4, weeklyTodoItems.size)
        assertEquals(weeklyTodoItems.size, weeklyTodoItems.map { it.key }.toSet().size)
        for (w in 4..40) assertEquals(4, weeklyTodosForWeek(w).size)

        assertEquals(10, shoppingCategories.size)
        val shopItems = shoppingCategories.flatMap { it.items }
        assertTrue("Expected >= 65 shopping items", shopItems.size >= 65)
        assertEquals(shopItems.size, shopItems.map { it.key }.toSet().size)
    }

    @Test
    fun quickTipsFaqsAndIllustratedGuides_complete() {
        for (w in 4..40) {
            val tips = quickTipsForWeek(w)
            assertEquals(QuickTipTheme.entries.size, tips.size)
            tips.forEach { assertTrue(it.textEn.isNotBlank() && it.textHi.isNotBlank()) }
        }
        assertEquals(36, pregnancyFaqs.size)
        assertEquals(pregnancyFaqs.size, pregnancyFaqs.map { it.id }.toSet().size)
        FaqCategory.entries.forEach { cat ->
            assertTrue(pregnancyFaqs.count { it.category == cat } >= 6)
        }
        assertEquals(8, guideStepsFor(GuideDeckKind.LabourPositions).size)
        assertEquals(6, guideStepsFor(GuideDeckKind.BreastfeedingHolds).size)
        GuideDeckKind.entries.flatMap { guideStepsFor(it) }.forEach { step ->
            assertTrue(step.titleEn.isNotBlank() && step.howToEn.isNotBlank() && step.howToHi.isNotBlank())
        }
    }

    @Test
    fun babyNamesJsonAsset_loadsAndFiltersCorrectly() {
        val assetFile = listOf(
            File("src/main/assets/data/baby_names.json"),
            File("app/src/main/assets/data/baby_names.json"),
        ).firstOrNull { it.isFile }
        assertTrue("baby_names.json asset must exist", assetFile != null)
        val parsed = BabyNamesCatalog.parseBabyNamesJson(assetFile!!.readText(Charsets.UTF_8))
        assertTrue("Expected >= 2000 curated names, got ${parsed.size}", parsed.size >= 2000)
        val origins = BabyNamesCatalog.origins(parsed)
        assertTrue("Expected >= 12 cultural origins", origins.size >= 12)
        assertEquals("Indian", origins.first())

        val indianGirls = BabyNamesCatalog.filter(parsed, group = NameGroup.Girl, origin = "Indian")
        assertTrue(indianGirls.size >= 100)
        val aNames = BabyNamesCatalog.filter(parsed, letter = 'A')
        assertTrue(aNames.isNotEmpty() && aNames.all { it.firstLetter == 'A' })
        val searched = BabyNamesCatalog.filter(parsed, query = "Aarav")
        assertTrue(searched.any { it.name.equals("Aarav", ignoreCase = true) })
    }

    @Test
    fun pregnancyMath_cycleLengthAndConception() {
        val lmp = LocalDate.of(2026, 1, 1)
        assertEquals(PregnancyMath.dueDateFromLmp(lmp), PregnancyMath.dueDateFromLmp(lmp, 28))
        assertEquals(PregnancyMath.dueDateFromLmp(lmp).plusDays(4), PregnancyMath.dueDateFromLmp(lmp, 32))
        assertEquals(PregnancyMath.dueDateFromLmp(lmp).minusDays(3), PregnancyMath.dueDateFromLmp(lmp, 25))
        // Clamped to 21..35
        assertEquals(PregnancyMath.dueDateFromLmp(lmp, 21), PregnancyMath.dueDateFromLmp(lmp, 14))
        assertEquals(PregnancyMath.dueDateFromLmp(lmp, 35), PregnancyMath.dueDateFromLmp(lmp, 50))

        val conception = LocalDate.of(2026, 1, 15)
        assertEquals(conception.plusDays(266), PregnancyMath.dueDateFromConception(conception))
        assertTrue(PregnancyMath.isPlausibleConception(conception, conception.plusWeeks(10)))
        assertFalse(PregnancyMath.isPlausibleConception(conception.plusDays(1), conception))
    }

    @Test
    fun appLockPin_hashesAndVerifiesSafely() {
        assertTrue(AppLockUtil.isValidPin("2580"))
        assertFalse(AppLockUtil.isValidPin("258"))
        assertFalse(AppLockUtil.isValidPin("abcd"))
        val hash = AppLockUtil.hashPin("2580")
        assertNotEquals("2580", hash)
        assertTrue(hash.length == 64)
        assertTrue(AppLockUtil.verifyPin("2580", hash))
        assertFalse(AppLockUtil.verifyPin("0000", hash))
    }

    @Test
    fun backupV5RoundTripAndLegacyV4Compat() {
        val snap = BloomSnapshot(
            profile = Profile(
                onboarded = true,
                language = "en",
                name = "Asha",
                dueDateEpochDay = 21000,
                cycleLengthDays = 30,
                sizeGuideLens = "animal",
                heroSkinTone = 2,
                appLockEnabled = true,
                appLockPinHash = AppLockUtil.hashPin("1234"),
            ),
            visits = listOf(VisitRecord(dateEpochDay = 20850, place = "Clinic", babyHeartRateBpm = 148)),
            questions = listOf(
                Question(
                    text = "Is my scan normal?",
                    asked = true,
                    createdEpochMs = 1000,
                    category = "baby_wellbeing",
                    templateKey = "q_baby_7",
                    answer = "Yes, measurements look on track.",
                )
            ),
            birthPlanSelections = listOf(
                BirthPlanSelection("env_dim_light", "environment", status = BirthPlanStatus.PREFER, updatedEpochMs = 500)
            ),
            hospitalBagItems = listOf(
                HospitalBagItem(bag = HospitalBagKind.MUM, templateKey = "hbag_m_gown", label = "Cotton gown", packed = true, createdEpochMs = 600)
            ),
        )
        val json = BackupJson.write(snap, exportedAtEpochMs = 999)
        assertFalse("PIN hash must never be exported in plaintext backup JSON", json.contains(snap.profile.appLockPinHash))
        val restored = BackupJson.read(json, Profile())
        assertEquals(30, restored.profile.cycleLengthDays)
        assertEquals("animal", restored.profile.sizeGuideLens)
        assertEquals(2, restored.profile.heroSkinTone)
        assertEquals(148, restored.visits.single().babyHeartRateBpm)
        assertEquals("Yes, measurements look on track.", restored.questions.single().answer)
        assertEquals(snap.birthPlanSelections, restored.birthPlanSelections)
        assertEquals(snap.hospitalBagItems, restored.hospitalBagItems)

        // Idempotent merge
        val p1 = planImport(BloomSnapshot(), restored)
        val state1 = applyPlan(BloomSnapshot(), p1)
        val p2 = planImport(state1, restored)
        assertEquals(0, p2.addedRows)

        // Legacy v4 backup still reads cleanly with empty v5 tables
        val v4 = """{"app":"bloom","version":4,"profile":{"language":"en","name":"Legacy"}}"""
        val legacySnap = BackupJson.read(v4, Profile())
        assertEquals("Legacy", legacySnap.profile.name)
        assertTrue(legacySnap.birthPlanSelections.isEmpty())
        assertTrue(legacySnap.hospitalBagItems.isEmpty())
    }

    @Test
    fun milestoneTimelineV2AndDoctorSummaryExtras() {
        val due = LocalDate.of(2026, 10, 1)
        val items = buildNamedMilestonesForTimeline(due)
        assertEquals(namedPregnancyMilestones.size, items.size)
        assertTrue(items.size >= 20)

        val summary = doctorSummaryText(
            DoctorSummaryInput(
                name = "Meera",
                week = 32,
                trimester = 3,
                dueDateText = "1 Oct 2026",
                bloodGroup = "B+",
                facilityName = "City Hospital",
                recentBp = listOf("118/76"),
                recentWeights = listOf("64 kg"),
                recentSymptoms = emptyList(),
                nextAppointmentText = "15 Aug 2026",
                questions = listOf("Can we review my birth plan?"),
                hindi = false,
                recentBabyHeartRates = listOf("146 bpm"),
                birthPlanWishes = listOf("Immediate skin-to-skin contact right after birth"),
            )
        )
        assertTrue(summary.contains("146 bpm"))
        assertTrue(summary.contains("skin-to-skin"))
    }
}
