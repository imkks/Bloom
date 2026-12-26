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

/**
 * Unified local-first media loader designed for effortless Cloudflare R2 migration.
 *
 * Asset layout under `app/src/main/assets/`:
 *  - [MediaTier.Core] -> `media/core/<relPath>` (~2.1 MB; stays bundled in APK)
 *      weeks/, ultrasound_2d/, ultrasound_3d/, development/, flags/
 *  - [MediaTier.Cdn]  -> `media/cdn/<relPath>` (~22 MB; 1:1 mirror of future Cloudflare R2 root)
 *      days/, guide/, belly/, baby_size/, meal_plan/
 *
 * When migrating heavy media to Cloudflare R2 (see `docs/CLOUDFLARE-ASSETS.md`):
 *  1. Upload `app/src/main/assets/media/cdn/` to your R2 bucket (preserving folder paths).
 *  2. Delete `app/src/main/assets/media/cdn/`.
 *  3. Set [CDN_BASE_URL] to your custom R2 domain (e.g. "https://media.yourdomain.com/v1")
 *     and wire the remote + disk-cache fetch branch in [loadBitmap].
 */
enum class MediaTier(val assetPrefix: String) {
    /** Small essential visuals (~2.1 MB) that always stay bundled inside the APK. */
    Core("media/core"),
    /** Heavy visuals (~22 MB) staged locally now and structured 1:1 for Cloudflare R2 offload. */
    Cdn("media/cdn"),
}

object BloomMedia {
    /**
     * Empty while CDN-candidate assets live locally in `assets/media/cdn/`.
     * See `docs/CLOUDFLARE-ASSETS.md` for the exact Cloudflare R2 migration steps.
     */
    const val CDN_BASE_URL: String = ""

    private val cacheKb: Int = ((Runtime.getRuntime().maxMemory() / 1024L) / 8L)
        .coerceIn(4 * 1024L, 24 * 1024L)
        .toInt()

    private val memoryCache = object : LruCache<String, Bitmap>(cacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    /** Full asset path inside APK for local builds. */
    fun assetPath(tier: MediaTier, relativePath: String): String =
        "${tier.assetPrefix}/${relativePath.trimStart('/')}"

    /** Remote Cloudflare R2 URL once [CDN_BASE_URL] is configured. */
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
        if (clean.isEmpty()) return null
        val key = cacheKey(tier, clean, maxDimensionPx)
        memoryCache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val path = assetPath(tier, clean)
            val decoded = decodeSampledFromAssets(context, path, maxDimensionPx)
            if (decoded != null) {
                memoryCache.put(key, decoded)
            }
            decoded
        }
    }

    private fun cacheKey(tier: MediaTier, relativePath: String, maxDim: Int): String =
        "${tier.assetPrefix}/$relativePath@$maxDim"

    private fun decodeSampledFromAssets(
        context: Context,
        assetPath: String,
        maxDimensionPx: Int,
    ): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sample = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest / (sample * 2) >= maxDimensionPx) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Renders an image from [BloomMedia] (local assets today, Cloudflare R2 later)
 * without blocking the UI thread. Falls back cleanly to [fallback] if missing.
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
