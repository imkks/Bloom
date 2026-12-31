package com.maasaathi.app

import com.maasaathi.app.content.DailyArticle
import com.maasaathi.app.content.PracticalGuideArticle
import com.maasaathi.app.content.curatedStoryDecks
import com.maasaathi.app.content.storyDeckById
import com.maasaathi.app.content.storyDeckForWeek
import com.maasaathi.app.content.storyDeckFromDailyArticle
import com.maasaathi.app.content.storyDeckFromPracticalGuide
import com.maasaathi.app.content.storyDecksForStage
import com.maasaathi.app.content.storyShareText
import com.maasaathi.app.content.weekStoryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Bloom's tap-to-read story cards engine:
 *  - unique IDs, bilingual copy, concise slide lengths
 *  - dynamic week stories for weeks 4..42
 *  - practical guide and daily article card conversions
 *  - stage & postpartum filtering
 *  - clinical & content-safety rules across every curated card
 */
class StoryCardsTest {

    @Test
    fun curatedDecks_uniqueCompleteAndConcise() {
        assertEquals(12, curatedStoryDecks.size)
        assertEquals(curatedStoryDecks.size, curatedStoryDecks.map { it.id }.toSet().size)
        curatedStoryDecks.forEach { deck ->
            assertTrue("${deck.id} title blank", deck.titleEn.isNotBlank() && deck.titleHi.isNotBlank())
            assertTrue("${deck.id} hook blank", deck.hookEn.isNotBlank() && deck.hookHi.isNotBlank())
            assertTrue("${deck.id} slide count ${deck.slides.size}", deck.slides.size in 3..6)
            assertTrue("${deck.id} week range", deck.weekMin in 1..deck.weekMax && deck.weekMax <= 42)
            assertEquals(deck, storyDeckById(deck.id))
            deck.slides.forEach { s ->
                assertTrue("${deck.id} slide kicker blank", s.kickerEn.isNotBlank() && s.kickerHi.isNotBlank())
                assertTrue("${deck.id} slide headline blank", s.headlineEn.isNotBlank() && s.headlineHi.isNotBlank())
                assertTrue("${deck.id} slide body blank", s.bodyEn.isNotBlank() && s.bodyHi.isNotBlank())
                val wordCount = s.bodyEn.trim().split(Regex("\\s+")).size
                assertTrue("${deck.id} slide too long ($wordCount words)", wordCount <= 65)
                if (s.revealPromptEn.isNotBlank()) {
                    assertTrue(s.revealPromptHi.isNotBlank())
                    assertTrue(s.revealAnswerEn.isNotBlank() && s.revealAnswerHi.isNotBlank())
                }
            }
        }
    }

    @Test
    fun weekStoryDecks_coverWeeks4To42() {
        for (week in 4..42) {
            val deck = storyDeckForWeek(week)
            assertEquals(weekStoryId(week), deck.id)
            assertEquals(5, deck.slides.size)
            assertEquals(deck.id, storyDeckById(deck.id)?.id)
            deck.slides.forEach { slide ->
                assertTrue("week $week headline", slide.headlineEn.isNotBlank() && slide.headlineHi.isNotBlank())
                assertTrue("week $week body", slide.bodyEn.isNotBlank() && slide.bodyHi.isNotBlank())
            }
        }
    }

    @Test
    fun conversions_practicalGuideAndDailyArticle() {
        val guide = PracticalGuideArticle(
            id = "test_guide",
            title = "Travelling comfortably",
            body = "Short breaks help keep circulation steady.\n\n• Walk briefly every hour.\n• Sip water regularly.\n• Carry your pregnancy notes.\n• Wear your seatbelt low under the bump.",
            image = "v2/guides/travel.webp",
        )
        val guideDeck = storyDeckFromPracticalGuide(guide, "Everyday life")
        assertTrue(guideDeck.slides.size in 3..6)
        assertEquals("guide_story_test_guide", guideDeck.id)
        assertEquals("v2/guides/travel.webp", guideDeck.coverImage)

        val daily = DailyArticle(
            day = 165,
            title = "Baby starts recognising voices",
            body = "Soft low tones reach baby clearly now.\n\n• Read a paragraph aloud.\n• Hum softly when resting.",
            image = "v2/heroes/week24.webp",
            todo = "Take a ten-minute walk after lunch",
            todoWeek = 24,
        )
        val dailyDeck = storyDeckFromDailyArticle(daily, 24)
        assertTrue(dailyDeck.slides.size >= 3)
        assertTrue(dailyDeck.slides.last().headlineEn.contains("walk", ignoreCase = true))
    }

    @Test
    fun stageFiltering_respectsPostpartumAndIncludesWeekDeck() {
        val active = storyDecksForStage(week = 24, postpartum = false)
        assertEquals(weekStoryId(24), active.first().id)
        assertTrue(active.size == curatedStoryDecks.size + 1)

        val postpartum = storyDecksForStage(week = null, postpartum = true)
        assertTrue(postpartum.isNotEmpty())
        assertTrue(postpartum.all { it.postpartumOk })
        assertFalse(postpartum.any { it.id.startsWith("week_story_") })
    }

    @Test
    fun shareText_includesTitleAndBody() {
        val deck = curatedStoryDecks.first()
        val slide = deck.slides.first()
        val en = storyShareText(deck, slide, hindi = false)
        assertTrue(en.contains(deck.titleEn))
        assertTrue(en.contains(slide.headlineEn))
        assertTrue(en.contains(slide.revealAnswerEn))
        val hi = storyShareText(deck, slide, hindi = true)
        assertTrue(hi.contains(deck.titleHi))
        assertNotNull(hi)
    }

    @Test
    fun curatedDecks_passClinicalSafetyAndToneChecks() {
        val banned = listOf(
            Regex("""(?i)\bgender\b"""),
            Regex("""(?i)\bsex of (the|your|a) baby\b"""),
            Regex("""(?i)\bboy or (a )?girl\b"""),
            Regex("""(?i)\b\d+\s?(mg|mcg|µg)\b"""),
            Regex("""(?i)\b140\s?(bpm|beats per minute)\b"""),
            Regex("""\b1\d{2}/\d{2}\b"""),
            Regex("""(?i)\b(aspirin|ibuprofen)\b"""),
            Regex("""(?i)\b(shouldn'?t|don'?t|do not|no need to) worry\b[^.]{0,80}\b(move|movement|kick)"""),
            Regex("""!"""),
        )
        val hits = mutableListOf<String>()
        curatedStoryDecks.forEach { deck ->
            val allText = buildString {
                appendLine(deck.titleEn)
                appendLine(deck.titleHi)
                appendLine(deck.hookEn)
                appendLine(deck.hookHi)
                deck.slides.forEach { s ->
                    appendLine(s.kickerEn); appendLine(s.kickerHi)
                    appendLine(s.headlineEn); appendLine(s.headlineHi)
                    appendLine(s.bodyEn); appendLine(s.bodyHi)
                    appendLine(s.takeawayEn); appendLine(s.takeawayHi)
                    appendLine(s.revealPromptEn); appendLine(s.revealPromptHi)
                    appendLine(s.revealAnswerEn); appendLine(s.revealAnswerHi)
                }
            }
            banned.forEach { pattern ->
                pattern.find(allText)?.let { hits += "${deck.id}: \"${it.value}\"" }
            }
        }
        assertTrue("Safety/tone violations in curatedStoryDecks:\n" + hits.joinToString("\n"), hits.isEmpty())
    }
}
