package com.maasaathi.app.ui.components

import java.net.URI

/**
 * Pure policy for the BloomMedia download/cache lane — no Android types, so
 * every rule is unit-testable on the JVM. BloomMedia (the loader) enforces
 * these; screens only hand it relative paths.
 *
 * Privacy shape: downloads are unauthenticated read-only GETs of static
 * illustrations. No records, cookies or auth are sent; the request path
 * itself names the illustration (e.g. a gestational day/week image), which
 * the CDN necessarily sees. Copy must not claim more than that.
 */
object BloomMediaPolicy {

    const val CDN_HOST: String = "bloom-media.evertraillabs.in"

    /** At most this many illustration downloads in flight at once. */
    const val MAX_CONCURRENT_DOWNLOADS: Int = 3

    /** Hard cap on one downloaded illustration (real files are ~20–80 KB). */
    const val MAX_RESPONSE_BYTES: Long = 4L * 1024 * 1024

    /** Total on-disk CDN cache cap; oldest entries evict first. */
    const val DISK_CACHE_MAX_BYTES: Long = 32L * 1024 * 1024

    /** After a failed download, do not retry the same path for this long. */
    const val NEGATIVE_CACHE_MS: Long = 3L * 60 * 1000

    /** One prefetch call never queues more than this many paths. */
    const val MAX_PREFETCH_BATCH: Int = 16

    /** Visible-list thumbnail prefetch window. */
    const val THUMBNAIL_PREFETCH_LIMIT: Int = 12

    private val segmentPattern = Regex("[A-Za-z0-9][A-Za-z0-9._-]*")

    /**
     * Normalizes a catalog relative path, or returns null when it is not a
     * plain bundled-catalog WebP path. Rejects traversal, schemes, query /
     * fragment, percent-encoding, backslashes, empty or dot segments and
     * anything that is not a `.webp` file — no caller input should ever
     * reach the network or the cache directory unvalidated.
     */
    fun normalizeRelativePath(raw: String?): String? {
        val trimmed = raw?.trim()?.trimStart('/') ?: return null
        if (trimmed.isEmpty()) return null
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return null
        if (trimmed.contains('\\') || trimmed.contains('%') ||
            trimmed.contains('?') || trimmed.contains('#') || trimmed.contains(':')
        ) return null
        val segments = trimmed.split('/')
        if (segments.size < 2) return null
        if (segments.any { it.isEmpty() || it == "." || it == ".." }) return null
        if (segments.any { !segmentPattern.matches(it) }) return null
        if (!segments.last().endsWith(".webp")) return null
        return segments.joinToString("/")
    }

    /**
     * A download (initial or after any redirect) may only ever talk HTTPS
     * to the Bloom media host — no userinfo, no odd ports, no other host.
     */
    fun isAllowedDownloadUrl(url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (!uri.host.equals(CDN_HOST, ignoreCase = true)) return false
        if (uri.userInfo != null) return false
        if (uri.port != -1 && uri.port != 443) return false
        return true
    }

    /** Content-Type sanity: images (or a bare octet-stream) only. */
    fun isAcceptableContentType(contentType: String?): Boolean {
        val type = contentType?.substringBefore(';')?.trim()?.lowercase()
        if (type.isNullOrEmpty()) return true // header absent; size+decode still gate
        return type.startsWith("image/") || type == "application/octet-stream"
    }

    fun responseTooLarge(contentLength: Long): Boolean =
        contentLength > MAX_RESPONSE_BYTES

    data class CacheEntryInfo(
        val relativePath: String,
        val sizeBytes: Long,
        val lastModifiedMs: Long,
    )

    /**
     * Oldest-first eviction plan: which entries to delete so the cache fits
     * [maxBytes]. The [protectPath] entry (just downloaded / in use) is
     * never evicted, even if it alone exceeds the cap.
     */
    fun evictionPlan(
        entries: List<CacheEntryInfo>,
        maxBytes: Long = DISK_CACHE_MAX_BYTES,
        protectPath: String? = null,
    ): List<String> {
        var total = entries.sumOf { it.sizeBytes }
        if (total <= maxBytes) return emptyList()
        val plan = mutableListOf<String>()
        for (entry in entries.sortedBy { it.lastModifiedMs }) {
            if (total <= maxBytes) break
            if (entry.relativePath == protectPath) continue
            plan += entry.relativePath
            total -= entry.sizeBytes
        }
        return plan
    }

    /** True while a recorded failure should still suppress retries. */
    fun isNegativeCacheFresh(
        failedAtMs: Long?,
        nowMs: Long,
        ttlMs: Long = NEGATIVE_CACHE_MS,
    ): Boolean {
        if (failedAtMs == null) return false
        val age = nowMs - failedAtMs
        return age in 0 until ttlMs
    }

    /**
     * Prefetch set for the current pregnancy moment: today's and tomorrow's
     * day illustration plus current/next week belly and baby-size images.
     * Callers pass nulls for anything unknown (no due date, paused/loss) —
     * this never invents a day or week.
     */
    fun gestationalPrefetchPaths(
        currentDay: Int?,
        bellyCurrentWeek: String?,
        bellyNextWeek: String?,
        babySizeCurrentWeek: String?,
        babySizeNextWeek: String?,
    ): List<String> {
        val paths = mutableListOf<String>()
        if (currentDay != null && currentDay in 1..294) {
            paths += "days/day$currentDay.webp"
            if (currentDay + 1 <= 294) paths += "days/day${currentDay + 1}.webp"
        }
        listOf(bellyCurrentWeek, bellyNextWeek, babySizeCurrentWeek, babySizeNextWeek)
            .forEach { raw -> normalizeRelativePath(raw)?.let { paths += it } }
        return paths.distinct().take(MAX_PREFETCH_BATCH)
    }

    /** Normalized, de-duplicated, capped prefetch list for visible rows. */
    fun thumbnailPrefetchPaths(
        rawPaths: Collection<String?>,
        limit: Int = THUMBNAIL_PREFETCH_LIMIT,
    ): List<String> =
        rawPaths.mapNotNull { normalizeRelativePath(it) }
            .distinct()
            .take(limit.coerceIn(0, MAX_PREFETCH_BATCH))
}
