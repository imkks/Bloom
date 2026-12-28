package com.maasaathi.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Unified local-first media loader backed by APK core assets + Cloudflare R2 CDN.
 *
 *  - [MediaTier.Core] -> bundled in `app/src/main/assets/media/core/<relPath>`
 *      weeks/, ultrasound_2d/, flags/
 *  - [MediaTier.Cdn]  -> downloaded once from [CDN_BASE_URL] (Cloudflare R2
 *      `bloom-media`), then served from the on-device disk cache so viewed
 *      and prefetched images work offline. v2/heroes/, v2/belly/, v2/fruit/,
 *      v2/meals/, v2/guides/
 *
 * Hardening (policy in [BloomMediaPolicy], unit-tested): validated catalog
 * paths only, in-flight request coalescing, at most
 * [BloomMediaPolicy.MAX_CONCURRENT_DOWNLOADS] concurrent downloads,
 * per-response size + content-type caps, total disk-cache cap with
 * oldest-first eviction, short negative-cache after failures, redirects
 * must stay on the media host, canonical cache-path containment, orphan
 * tmp sweep. The disk cache lives in `cacheDir`, so the OS may evict it
 * under storage pressure — offline availability is best-effort, and the
 * composable fallback is a designed placeholder, never a blank hole.
 *
 * Privacy: downloads are unauthenticated read-only GETs of static
 * illustrations. No records, cookies or auth are sent. The request path
 * names the illustration (a gestational day/week image), which the CDN
 * necessarily sees along with IP/timing — copy must not claim otherwise.
 */
enum class MediaTier(val assetPrefix: String) {
    /** Small essential visuals bundled inside the APK for first-launch offline use. */
    Core("media/core"),
    /** Heavy visuals served from Cloudflare R2 with on-device disk caching. */
    Cdn("media/cdn"),
}

object BloomMedia {
    const val CDN_BASE_URL: String = "https://bloom-media.evertraillabs.in"

    // Versioned: v2 image set lives here; any poisoned/partial entries an
    // earlier build cached under bloom_cdn are abandoned to OS eviction.
    private const val DISK_CACHE_DIR = "bloom_cdn_v2"
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_REDIRECTS = 3

    private val cacheKb: Int = ((Runtime.getRuntime().maxMemory() / 1024L) / 8L)
        .coerceIn(4 * 1024L, 24 * 1024L)
        .toInt()

    private val memoryCache = object : LruCache<String, Bitmap>(cacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    /** Fire-and-forget scope for prefetch; downloads are semaphore-bounded. */
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadSemaphore = Semaphore(BloomMediaPolicy.MAX_CONCURRENT_DOWNLOADS)

    /** One in-flight download per path; duplicate callers join it. */
    private val inFlight = ConcurrentHashMap<String, Deferred<File?>>()

    /** path -> last failure time; suppresses retry storms while offline. */
    private val negativeCache = ConcurrentHashMap<String, Long>()

    @Volatile
    private var tmpSwept = false

    /** Full asset path inside APK when bundled locally. */
    fun assetPath(tier: MediaTier, relativePath: String): String =
        "${tier.assetPrefix}/${relativePath.trimStart('/')}"

    /** Public Cloudflare R2 URL for a CDN-tier relative path; "" if invalid. */
    fun remoteUrl(relativePath: String): String {
        val clean = BloomMediaPolicy.normalizeRelativePath(relativePath) ?: return ""
        return "${CDN_BASE_URL.trimEnd('/')}/$clean"
    }

    fun getCached(tier: MediaTier, relativePath: String, maxDimensionPx: Int): Bitmap? {
        val clean = BloomMediaPolicy.normalizeRelativePath(relativePath) ?: return null
        return memoryCache.get(cacheKey(tier, clean, maxDimensionPx))
    }

    suspend fun loadBitmap(
        context: Context,
        tier: MediaTier,
        relativePath: String,
        maxDimensionPx: Int = 960,
        forceRetry: Boolean = false,
    ): Bitmap? {
        val clean = BloomMediaPolicy.normalizeRelativePath(relativePath) ?: return null
        val key = cacheKey(tier, clean, maxDimensionPx)
        memoryCache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val decoded = when (tier) {
                MediaTier.Core ->
                    decodeSampledFromAssets(context, assetPath(tier, clean), maxDimensionPx)
                MediaTier.Cdn -> loadCdnBitmap(context, clean, maxDimensionPx, forceRetry)
            }
            if (decoded != null) {
                memoryCache.put(key, decoded)
            }
            decoded
        }
    }

    /**
     * Auto-download ahead, fire-and-forget: warms the same disk cache the
     * image composables read, deduped and concurrency-bounded, never
     * blocking composition. Invalid/duplicate paths are dropped; failures
     * land in the negative cache instead of retrying on every revisit.
     */
    fun prefetch(context: Context, relativePaths: Collection<String?>) {
        val clean = BloomMediaPolicy.thumbnailPrefetchPaths(
            relativePaths,
            limit = BloomMediaPolicy.MAX_PREFETCH_BATCH,
        )
        if (clean.isEmpty()) return
        val appContext = context.applicationContext
        clean.forEach { path ->
            prefetchScope.launch { ensureDownloaded(appContext, path) }
        }
    }

    private suspend fun loadCdnBitmap(
        context: Context,
        cleanPath: String,
        maxDimensionPx: Int,
        forceRetry: Boolean = false,
    ): Bitmap? {
        val file = ensureDownloaded(context, cleanPath, forceRetry) ?: return null
        decodeSampledFromFile(file, maxDimensionPx)?.let { return it }
        // Downloaded/cached bytes do not decode (e.g. an HTML error page
        // that slipped past content-type): drop the entry and negative-cache
        // the path so revisits do not re-download it in a loop.
        runCatching { file.delete() }
        negativeCache[cleanPath] = System.currentTimeMillis()
        return null
    }

    /**
     * Returns the cached file for [cleanPath], downloading it once if
     * needed. Concurrent callers for the same path join one download.
     */
    private suspend fun ensureDownloaded(context: Context, cleanPath: String, forceRetry: Boolean = false): File? {
        val target = diskCacheFile(context, cleanPath) ?: return null
        sweepOrphanTmpOnce(context)
        if (target.isFile && target.length() > 0L) {
            touch(target)
            return target
        }
        if (!forceRetry && BloomMediaPolicy.isNegativeCacheFresh(
                negativeCache[cleanPath], System.currentTimeMillis(),
            )
        ) return null
        if (forceRetry) negativeCache.remove(cleanPath)

        val deferred = inFlight.computeIfAbsent(cleanPath) { path ->
            prefetchScope.async {
                downloadSemaphore.withPermit {
                    // Another path's trim or a racing writer may have landed it.
                    if (target.isFile && target.length() > 0L) {
                        target
                    } else if (downloadToCache(remoteUrl(path), target)) {
                        negativeCache.remove(path)
                        trimDiskCache(context, protectPath = path)
                        target
                    } else {
                        negativeCache[path] = System.currentTimeMillis()
                        null
                    }
                }
            }.also { created ->
                created.invokeOnCompletion { inFlight.remove(path, created) }
            }
        }
        return runCatching { deferred.await() }.getOrNull()
    }

    private fun touch(file: File) {
        // Oldest-first eviction doubles as LRU when hits refresh mtime.
        runCatching { file.setLastModified(System.currentTimeMillis()) }
    }

    /** Deletes leftover dl_*.tmp files from a previous process, once. */
    private fun sweepOrphanTmpOnce(context: Context) {
        if (tmpSwept) return
        synchronized(this) {
            if (tmpSwept) return
            runCatching {
                File(context.cacheDir, DISK_CACHE_DIR)
                    .walkTopDown()
                    .filter { it.isFile && it.name.startsWith("dl_") && it.name.endsWith(".tmp") }
                    .forEach { runCatching { it.delete() } }
            }
            tmpSwept = true
        }
    }

    /** Enforces the total disk-cache cap, oldest (least recently used) first. */
    private fun trimDiskCache(context: Context, protectPath: String) {
        runCatching {
            val root = File(context.cacheDir, DISK_CACHE_DIR)
            if (!root.isDirectory) return
            val files = root.walkTopDown()
                .filter { it.isFile && !it.name.endsWith(".tmp") }
                .toList()
            val entries = files.map { file ->
                BloomMediaPolicy.CacheEntryInfo(
                    relativePath = file.relativeTo(root).invariantSeparatorsPath,
                    sizeBytes = file.length(),
                    lastModifiedMs = file.lastModified(),
                )
            }
            val doomed = BloomMediaPolicy.evictionPlan(entries, protectPath = protectPath)
                .toSet()
            files.filter { it.relativeTo(root).invariantSeparatorsPath in doomed }
                .forEach { runCatching { it.delete() } }
        }
    }

    /** Cache file for a validated path, or null if it would escape the cache root. */
    private fun diskCacheFile(context: Context, cleanPath: String): File? {
        val root = File(context.cacheDir, DISK_CACHE_DIR)
        val target = File(root, cleanPath)
        val rootCanonical = runCatching { root.canonicalPath }.getOrNull() ?: return null
        val targetCanonical = runCatching { target.canonicalPath }.getOrNull() ?: return null
        if (!targetCanonical.startsWith(rootCanonical + File.separator)) return null
        return target
    }

    private fun downloadToCache(initialUrl: String, target: File): Boolean {
        var urlStr = initialUrl
        repeat(MAX_REDIRECTS + 1) { hop ->
            if (!BloomMediaPolicy.isAllowedDownloadUrl(urlStr)) return false
            var conn: HttpURLConnection? = null
            var tmpFile: File? = null
            try {
                target.parentFile?.mkdirs()
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    // Redirects are followed manually so every hop's final
                    // host is checked against the media host allowlist.
                    instanceFollowRedirects = false
                    useCaches = true
                    setRequestProperty("Accept", "image/webp,image/*")
                }
                when (val code = conn.responseCode) {
                    HttpURLConnection.HTTP_OK -> {
                        if (!BloomMediaPolicy.isAcceptableContentType(conn.contentType)) {
                            return false
                        }
                        if (BloomMediaPolicy.responseTooLarge(conn.contentLengthLong)) {
                            return false
                        }
                        tmpFile = File.createTempFile("dl_", ".tmp", target.parentFile)
                        var total = 0L
                        conn.inputStream.use { input ->
                            tmpFile.outputStream().use { output ->
                                val buffer = ByteArray(32 * 1024)
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read < 0) break
                                    total += read
                                    if (total > BloomMediaPolicy.MAX_RESPONSE_BYTES) {
                                        return false
                                    }
                                    output.write(buffer, 0, read)
                                }
                            }
                        }
                        if (total <= 0L) return false
                        // Same-directory rename is atomic; never truncate a
                        // file another coroutine may be decoding.
                        if (!tmpFile.renameTo(target)) {
                            runCatching { target.delete() }
                            if (!tmpFile.renameTo(target)) return false
                        }
                        tmpFile = null
                        return true
                    }
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307, 308 -> {
                        if (hop == MAX_REDIRECTS) return false
                        val location = conn.getHeaderField("Location") ?: return false
                        urlStr = runCatching {
                            URI(urlStr).resolve(location).toString()
                        }.getOrNull() ?: return false
                    }
                    else -> return false
                }
            } catch (_: Exception) {
                return false
            } finally {
                runCatching { tmpFile?.delete() }
                conn?.disconnect()
            }
        }
        return false
    }

    private fun cacheKey(tier: MediaTier, relativePath: String, maxDim: Int): String =
        "${tier.assetPrefix}/$relativePath@$maxDim"

    private fun computeSampleSize(width: Int, height: Int, maxDimensionPx: Int): Int {
        var sample = 1
        val longest = maxOf(width, height)
        while (longest / (sample * 2) >= maxDimensionPx) {
            sample *= 2
        }
        return sample
    }

    private fun decodeSampledFromAssets(
        context: Context,
        assetPath: String,
        maxDimensionPx: Int,
    ): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeSampledFromFile(file: File, maxDimensionPx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Calm designed placeholder shown while an illustration downloads and when
 * it cannot (first run offline, CDN down): soft surface, petal ring, centre
 * disc. No text — the surrounding screen carries the words. Never a blank
 * aspect-ratio hole.
 */
@Composable
fun BloomMediaPlaceholder(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.background(scheme.surfaceContainerLow)) {
        Canvas(Modifier.fillMaxSize()) {
            val centre = Offset(size.width / 2f, size.height / 2f)
            val ringR = min(size.width, size.height) / 2f
            if (ringR <= 0f) return@Canvas
            val petals = 12
            for (i in 0 until petals) {
                val angle = (i * 360f / petals - 90f) * Math.PI.toFloat() / 180f
                drawCircle(
                    color = scheme.primaryContainer,
                    radius = ringR * 0.085f,
                    center = Offset(
                        centre.x + cos(angle) * ringR * 0.72f,
                        centre.y + sin(angle) * ringR * 0.72f,
                    ),
                )
            }
            drawCircle(
                color = scheme.surfaceContainerLowest,
                radius = ringR * 0.52f,
                center = centre,
            )
            drawCircle(
                color = scheme.primary.copy(alpha = 0.35f),
                radius = ringR * 0.16f,
                center = centre,
            )
        }
    }
}

/**
 * Renders an image from [BloomMedia] (APK core assets or Cloudflare R2 + disk
 * cache) without blocking the UI thread. The caller's [modifier] (size,
 * aspect ratio, clip) always applies — loading and fallback states fill the
 * same frame as the image, so no surface collapses to a blank hole.
 */
@Composable
fun BloomMediaImage(
    relativePath: String,
    tier: MediaTier,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDimensionPx: Int = 960,
    fallback: @Composable () -> Unit = { BloomMediaPlaceholder(Modifier.fillMaxSize()) },
) {
    val context = LocalContext.current
    var bitmap by remember(tier, relativePath, maxDimensionPx) {
        mutableStateOf(BloomMedia.getCached(tier, relativePath, maxDimensionPx))
    }
    var loaded by remember(tier, relativePath, maxDimensionPx) {
        mutableStateOf(bitmap != null || relativePath.isBlank())
    }

    LaunchedEffect(tier, relativePath, maxDimensionPx) {
        if (relativePath.isBlank()) {
            bitmap = null
            loaded = true
            return@LaunchedEffect
        }
        if (bitmap == null) {
            bitmap = BloomMedia.loadBitmap(context, tier, relativePath, maxDimensionPx)
            loaded = true
            // One failed download must not pin the fallback all session
            // (device report 2026-12-28: Today hero never appeared).
            // Retry on the policy schedule, bypassing the negative cache;
            // fallback stays visible meanwhile, image swaps in on success.
            if (bitmap == null && tier == MediaTier.Cdn) {
                for (delayMs in BloomMediaPolicy.VISIBLE_RETRY_DELAYS_MS) {
                    kotlinx.coroutines.delay(delayMs)
                    bitmap = BloomMedia.loadBitmap(
                        context, tier, relativePath, maxDimensionPx, forceRetry = true,
                    )
                    if (bitmap != null) break
                }
            }
        }
    }

    Box(modifier) {
        val bmp = bitmap
        when {
            bmp != null -> Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
            loaded -> Box(Modifier.fillMaxSize()) { fallback() }
            else -> BloomMediaPlaceholder(Modifier.fillMaxSize())
        }
    }
}
