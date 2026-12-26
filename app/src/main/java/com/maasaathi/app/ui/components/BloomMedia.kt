package com.maasaathi.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Unified local-first media loader backed by APK core assets + Cloudflare R2 CDN.
 *
 *  - [MediaTier.Core] -> bundled in `app/src/main/assets/media/core/<relPath>` (~2.1 MB)
 *      weeks/, ultrasound_2d/, ultrasound_3d/, development/, flags/
 *  - [MediaTier.Cdn]  -> fetched on-demand from [CDN_BASE_URL] (Cloudflare R2 `bloom-media`)
 *      days/, guide/, belly/, baby_size/, meal_plan/
 *      Cached permanently in `context.cacheDir/bloom_cdn/` so viewed images work offline;
 *      falls back silently to local `assets/media/cdn/` (if present) or composable fallback.
 *
 * Privacy guarantee: only unauthenticated, read-only GET requests to static WebP files;
 * zero cookies, zero analytics, zero user health data ever leaves the device.
 */
enum class MediaTier(val assetPrefix: String) {
    /** Small essential visuals (~2.1 MB) bundled inside the APK for first-launch offline use. */
    Core("media/core"),
    /** Heavy visuals (~21 MB) served from Cloudflare R2 with on-device disk caching. */
    Cdn("media/cdn"),
}

object BloomMedia {
    const val CDN_BASE_URL: String = "https://bloom-media.evertraillabs.in/v1"

    private const val DISK_CACHE_DIR = "bloom_cdn"
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 15_000

    private val cacheKb: Int = ((Runtime.getRuntime().maxMemory() / 1024L) / 8L)
        .coerceIn(4 * 1024L, 24 * 1024L)
        .toInt()

    private val memoryCache = object : LruCache<String, Bitmap>(cacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    /** Full asset path inside APK when bundled locally. */
    fun assetPath(tier: MediaTier, relativePath: String): String =
        "${tier.assetPrefix}/${relativePath.trimStart('/')}"

    /** Public Cloudflare R2 URL for a CDN-tier relative path. */
    fun remoteUrl(relativePath: String): String =
        if (CDN_BASE_URL.isBlank()) ""
        else "${CDN_BASE_URL.trimEnd('/')}/${relativePath.trimStart('/')}"

    fun getCached(tier: MediaTier, relativePath: String, maxDimensionPx: Int): Bitmap? {
        if (relativePath.isBlank()) return null
        return memoryCache.get(cacheKey(tier, relativePath, maxDimensionPx))
    }

    suspend fun loadBitmap(
        context: Context,
        tier: MediaTier,
        relativePath: String,
        maxDimensionPx: Int = 960,
    ): Bitmap? {
        val clean = relativePath.trim().trimStart('/')
        if (clean.isEmpty() || clean.contains("..")) return null
        val key = cacheKey(tier, clean, maxDimensionPx)
        memoryCache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val decoded = when (tier) {
                MediaTier.Core -> decodeSampledFromAssets(context, assetPath(tier, clean), maxDimensionPx)
                MediaTier.Cdn -> loadCdnBitmap(context, clean, maxDimensionPx)
            }
            if (decoded != null) {
                memoryCache.put(key, decoded)
            }
            decoded
        }
    }

    private fun loadCdnBitmap(
        context: Context,
        cleanPath: String,
        maxDimensionPx: Int,
    ): Bitmap? {
        // 1. On-device disk cache (instant, works offline after first fetch)
        val cachedFile = diskCacheFile(context, cleanPath)
        if (cachedFile.isFile && cachedFile.length() > 0L) {
            decodeSampledFromFile(cachedFile, maxDimensionPx)?.let { return it }
            // Corrupted cache entry — remove and re-fetch
            runCatching { cachedFile.delete() }
        }

        // 2. Local asset fallback (if media/cdn is present in a dev build)
        decodeSampledFromAssets(context, assetPath(MediaTier.Cdn, cleanPath), maxDimensionPx)?.let {
            return it
        }

        // 3. Read-only GET from Cloudflare R2 -> atomic write to disk cache
        val urlStr = remoteUrl(cleanPath)
        if (urlStr.isBlank()) return null
        if (downloadToCache(urlStr, cachedFile)) {
            return decodeSampledFromFile(cachedFile, maxDimensionPx)
        }
        return null
    }

    private fun diskCacheFile(context: Context, cleanPath: String): File =
        File(File(context.cacheDir, DISK_CACHE_DIR), cleanPath)

    private fun downloadToCache(urlStr: String, target: File): Boolean {
        var conn: HttpURLConnection? = null
        var tmpFile: File? = null
        return try {
            target.parentFile?.mkdirs()
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                useCaches = true
                setRequestProperty("Accept", "image/webp,image/*")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return false
            tmpFile = File.createTempFile("dl_", ".tmp", target.parentFile)
            conn.inputStream.use { input ->
                tmpFile.outputStream().use { output -> input.copyTo(output) }
            }
            if (tmpFile.length() <= 0L) {
                tmpFile.delete()
                return false
            }
            if (!tmpFile.renameTo(target)) {
                tmpFile.copyTo(target, overwrite = true)
                tmpFile.delete()
            }
            true
        } catch (_: Exception) {
            runCatching { tmpFile?.delete() }
            false
        } finally {
            conn?.disconnect()
        }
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
 * Renders an image from [BloomMedia] (APK core assets or Cloudflare R2 + disk cache)
 * without blocking the UI thread. Falls back cleanly to [fallback] if unavailable offline.
 */
@Composable
fun BloomMediaImage(
    relativePath: String,
    tier: MediaTier,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    maxDimensionPx: Int = 960,
    fallback: @Composable () -> Unit = {},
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
        }
    }

    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else if (loaded) {
        fallback()
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {}
    }
}
