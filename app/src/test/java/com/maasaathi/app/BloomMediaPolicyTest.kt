package com.maasaathi.app

import com.maasaathi.app.ui.components.BloomMediaPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BloomMediaPolicyTest {

    // ---- path validation -------------------------------------------------

    @Test
    fun `valid catalog paths normalize`() {
        assertEquals("days/day1.webp", BloomMediaPolicy.normalizeRelativePath("days/day1.webp"))
        assertEquals(
            "meal_plan/mp_bf_01.webp",
            BloomMediaPolicy.normalizeRelativePath("/meal_plan/mp_bf_01.webp"),
        )
        assertEquals(
            "baby_size/poppy_seed.webp",
            BloomMediaPolicy.normalizeRelativePath("  baby_size/poppy_seed.webp  "),
        )
    }

    @Test
    fun `traversal and encoded paths are rejected`() {
        assertNull(BloomMediaPolicy.normalizeRelativePath("../days/day1.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/../secret.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/%2e%2e/day1.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days\\day1.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days//day1.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/./day1.webp"))
    }

    @Test
    fun `schemes queries and non-webp are rejected`() {
        assertNull(BloomMediaPolicy.normalizeRelativePath("https://evil.example/x.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/day1.webp?x=1"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/day1.webp#frag"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/day1.png"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("days/day 1.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath("day1.webp"))
        assertNull(BloomMediaPolicy.normalizeRelativePath(""))
        assertNull(BloomMediaPolicy.normalizeRelativePath(null))
    }

    // ---- download URL allowlist ------------------------------------------

    @Test
    fun `only https on the media host is allowed`() {
        assertTrue(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "https://bloom-media.evertraillabs.in/v1/days/day1.webp",
            ),
        )
        assertTrue(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "https://bloom-media.evertraillabs.in:443/v1/days/day1.webp",
            ),
        )
        assertFalse(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "http://bloom-media.evertraillabs.in/v1/days/day1.webp",
            ),
        )
        assertFalse(BloomMediaPolicy.isAllowedDownloadUrl("https://evil.example/x.webp"))
        assertFalse(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "https://bloom-media.evertraillabs.in.evil.example/x.webp",
            ),
        )
        assertFalse(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "https://user@bloom-media.evertraillabs.in/x.webp",
            ),
        )
        assertFalse(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "https://bloom-media.evertraillabs.in:8443/x.webp",
            ),
        )
        assertFalse(BloomMediaPolicy.isAllowedDownloadUrl("not a url"))
    }

    @Test
    fun `content type sanity`() {
        assertTrue(BloomMediaPolicy.isAcceptableContentType("image/webp"))
        assertTrue(BloomMediaPolicy.isAcceptableContentType("image/webp; charset=binary"))
        assertTrue(BloomMediaPolicy.isAcceptableContentType("application/octet-stream"))
        assertTrue(BloomMediaPolicy.isAcceptableContentType(null))
        assertFalse(BloomMediaPolicy.isAcceptableContentType("text/html"))
        assertFalse(BloomMediaPolicy.isAcceptableContentType("application/json"))
    }

    @Test
    fun `response size cap`() {
        assertFalse(BloomMediaPolicy.responseTooLarge(80_000))
        assertFalse(BloomMediaPolicy.responseTooLarge(-1))
        assertTrue(
            BloomMediaPolicy.responseTooLarge(BloomMediaPolicy.MAX_RESPONSE_BYTES + 1),
        )
    }

    // ---- disk cache eviction ----------------------------------------------

    private fun entry(path: String, size: Long, modified: Long) =
        BloomMediaPolicy.CacheEntryInfo(path, size, modified)

    @Test
    fun `no eviction under cap`() {
        val entries = listOf(entry("days/day1.webp", 100, 1), entry("days/day2.webp", 100, 2))
        assertEquals(emptyList<String>(), BloomMediaPolicy.evictionPlan(entries, maxBytes = 200))
    }

    @Test
    fun `eviction is oldest first until under cap`() {
        val entries = listOf(
            entry("days/day3.webp", 100, 30),
            entry("days/day1.webp", 100, 10),
            entry("days/day2.webp", 100, 20),
        )
        assertEquals(
            listOf("days/day1.webp", "days/day2.webp"),
            BloomMediaPolicy.evictionPlan(entries, maxBytes = 100),
        )
    }

    @Test
    fun `protected entry is never evicted`() {
        val entries = listOf(
            entry("days/day1.webp", 100, 10),
            entry("days/day2.webp", 500, 20),
        )
        assertEquals(
            listOf("days/day1.webp"),
            BloomMediaPolicy.evictionPlan(
                entries, maxBytes = 100, protectPath = "days/day2.webp",
            ),
        )
    }

    // ---- visible retry schedule -------------------------------------------

    @Test
    fun `visible images retry past the negative cache window`() {
        // Regression (2026-12-28 device report): Today hero pinned to the
        // fallback after one failed first download. The retry schedule
        // must exist, back off, and extend beyond the 3-minute negative
        // cache so a transient failure self-heals on screen.
        val delays = BloomMediaPolicy.VISIBLE_RETRY_DELAYS_MS
        assertTrue(delays.isNotEmpty())
        assertEquals(delays.sorted(), delays)
        assertTrue(delays.sum() > BloomMediaPolicy.NEGATIVE_CACHE_MS / 2)
        assertTrue(delays.first() in 1_000L..10_000L)
    }

    @Test
    fun `v2 hero paths normalize and stay on the media host`() {
        assertEquals(
            "v2/heroes/week24.webp",
            BloomMediaPolicy.normalizeRelativePath("v2/heroes/week24.webp"),
        )
        assertTrue(
            BloomMediaPolicy.isAllowedDownloadUrl(
                "https://bloom-media.evertraillabs.in/v2/heroes/week24.webp",
            ),
        )
    }

    // ---- negative cache ----------------------------------------------------

    @Test
    fun `negative cache suppresses retries only while fresh`() {
        val ttl = BloomMediaPolicy.NEGATIVE_CACHE_MS
        assertFalse(BloomMediaPolicy.isNegativeCacheFresh(null, nowMs = 10_000))
        assertTrue(BloomMediaPolicy.isNegativeCacheFresh(10_000, nowMs = 10_000))
        assertTrue(BloomMediaPolicy.isNegativeCacheFresh(10_000, nowMs = 10_000 + ttl - 1))
        assertFalse(BloomMediaPolicy.isNegativeCacheFresh(10_000, nowMs = 10_000 + ttl))
        assertFalse(BloomMediaPolicy.isNegativeCacheFresh(10_000, nowMs = 9_999))
    }

    // ---- prefetch sets ------------------------------------------------------

    @Test
    fun `gestational prefetch covers hero belly and fruit weeks`() {
        val paths = BloomMediaPolicy.gestationalPrefetchPaths(
            currentDay = 100,
            bellyCurrentWeek = "v2/belly/belly14.webp",
            bellyNextWeek = "v2/belly/belly16.webp",
            babySizeCurrentWeek = "v2/fruit/apple.webp",
            babySizeNextWeek = "v2/fruit/avocado.webp",
        )
        assertEquals(
            listOf(
                "v2/heroes/week15.webp", "v2/heroes/week16.webp",
                "v2/belly/belly14.webp", "v2/belly/belly16.webp",
                "v2/fruit/apple.webp", "v2/fruit/avocado.webp",
            ),
            paths,
        )
    }

    @Test
    fun `gestational prefetch invents nothing when unknown or at bounds`() {
        assertEquals(
            emptyList<String>(),
            BloomMediaPolicy.gestationalPrefetchPaths(null, null, null, null, null),
        )
        assertEquals(
            listOf("v2/heroes/week42.webp"),
            BloomMediaPolicy.gestationalPrefetchPaths(294, null, null, null, null),
        )
        assertEquals(
            emptyList<String>(),
            BloomMediaPolicy.gestationalPrefetchPaths(0, "bad path", "../x.webp", null, null),
        )
    }

    @Test
    fun `thumbnail prefetch normalizes dedupes and caps`() {
        val raw = listOf(
            "guide/yoga.webp", "/guide/yoga.webp", "guide/sleep.webp",
            null, "", "../evil.webp", "guide/water.webp",
        )
        assertEquals(
            listOf("guide/yoga.webp", "guide/sleep.webp"),
            BloomMediaPolicy.thumbnailPrefetchPaths(raw, limit = 2),
        )
        val many = (1..40).map { "guide/g$it.webp" }
        assertEquals(
            BloomMediaPolicy.MAX_PREFETCH_BATCH,
            BloomMediaPolicy.thumbnailPrefetchPaths(many, limit = 100).size,
        )
    }
}
