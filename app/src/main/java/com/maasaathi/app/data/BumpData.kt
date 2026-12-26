package com.maasaathi.app.data

import android.content.Context
import java.io.File
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Bump photo journal (Lane B) — pure slot/crop/collage logic plus the
 * on-device file layout. 37 slots: week5..week40 + baby_born (map §4.6),
 * one `{slot}.jpg` each under `filesDir/bump/`. Photos never leave the
 * phone unless the user shares them through the system share sheet.
 */

const val BUMP_BABY_BORN_SLOT = "baby_born"
const val BUMP_FIRST_WEEK = 5
const val BUMP_LAST_WEEK = 40
const val BUMP_COLLAGE_MIN_PHOTOS = 4

/** All 37 slot keys in journey order. */
val BUMP_SLOTS: List<String> =
    (BUMP_FIRST_WEEK..BUMP_LAST_WEEK).map { "week$it" } + BUMP_BABY_BORN_SLOT

fun bumpSlotForWeek(week: Int): String? =
    if (week in BUMP_FIRST_WEEK..BUMP_LAST_WEEK) "week$week" else null

/** Gestational week of a slot, or null for baby_born / unknown keys. */
fun bumpWeekForSlot(slot: String): Int? =
    slot.removePrefix("week").toIntOrNull()
        ?.takeIf { slot == "week$it" && it in BUMP_FIRST_WEEK..BUMP_LAST_WEEK }

fun isValidBumpSlot(slot: String): Boolean = slot in BUMP_SLOTS

/**
 * The slot to invite for the current gestational week: the week's own
 * slot, clamped into the 5..40 range (before week 5 the first slot,
 * after week 40 the baby_born slot once the baby has arrived).
 */
fun currentBumpSlot(gestationalWeek: Int, babyBorn: Boolean): String = when {
    babyBorn -> BUMP_BABY_BORN_SLOT
    gestationalWeek < BUMP_FIRST_WEEK -> "week$BUMP_FIRST_WEEK"
    gestationalWeek > BUMP_LAST_WEEK -> "week$BUMP_LAST_WEEK"
    else -> "week$gestationalWeek"
}

fun bumpCollageEligible(photoCount: Int): Boolean =
    photoCount >= BUMP_COLLAGE_MIN_PHOTOS

/** (columns, rows) for a collage of [photoCount] photos, near-square. */
fun bumpCollageGrid(photoCount: Int): Pair<Int, Int> {
    if (photoCount <= 0) return 0 to 0
    val columns = ceil(sqrt(photoCount.toDouble())).toInt().coerceAtLeast(1)
    val rows = ceil(photoCount.toDouble() / columns).toInt()
    return columns to rows
}

/** Integer source rectangle inside a bitmap, for cropping. */
data class CropRect(val left: Int, val top: Int, val width: Int, val height: Int)

/**
 * Map the crop frame back into source-bitmap pixels.
 *
 * The editor shows the bitmap scaled by [totalScale] (frame px per
 * bitmap px, always at least the cover scale) and translated by
 * ([offsetX], [offsetY]) frame px, clamped so the bitmap covers the
 * [frameWidth] x [frameHeight] frame. The visible frame therefore shows
 * the source rectangle starting at (-offset / totalScale). The result
 * is clamped inside the bitmap.
 */
fun cropRectFromTransform(
    bitmapWidth: Int,
    bitmapHeight: Int,
    frameWidth: Float,
    frameHeight: Float,
    totalScale: Float,
    offsetX: Float,
    offsetY: Float
): CropRect {
    require(bitmapWidth > 0 && bitmapHeight > 0 && totalScale > 0f)
    val srcW = (frameWidth / totalScale).roundToInt().coerceIn(1, bitmapWidth)
    val srcH = (frameHeight / totalScale).roundToInt().coerceIn(1, bitmapHeight)
    val left = (-offsetX / totalScale).roundToInt().coerceIn(0, bitmapWidth - srcW)
    val top = (-offsetY / totalScale).roundToInt().coerceIn(0, bitmapHeight - srcH)
    return CropRect(left, top, srcW, srcH)
}

/** Cover scale: smallest scale at which the bitmap covers the frame. */
fun coverScale(bitmapWidth: Int, bitmapHeight: Int, frameWidth: Float, frameHeight: Float): Float =
    max(frameWidth / bitmapWidth, frameHeight / bitmapHeight)

/**
 * Clamp a pan offset so the scaled bitmap always covers the frame.
 * Offsets are <= 0 (bitmap top-left relative to frame top-left).
 */
fun clampCropOffset(
    offset: Float,
    frameSize: Float,
    bitmapSize: Int,
    totalScale: Float
): Float {
    val scaled = bitmapSize * totalScale
    val minOffset = frameSize - scaled // <= 0 when covering
    return offset.coerceIn(minOffset.coerceAtMost(0f), 0f)
}

/** On-device bump photo files. All paths stay inside the app sandbox. */
object BumpFiles {
    fun bumpDir(context: Context): File = File(context.filesDir, "bump")
    fun exportDir(context: Context): File = File(context.filesDir, "export")
    fun cameraDir(context: Context): File = File(context.cacheDir, "bump_camera")

    fun slotFile(context: Context, slot: String): File {
        require(isValidBumpSlot(slot)) { "unknown bump slot" }
        return File(bumpDir(context), "$slot.jpg")
    }

    /** Slots that currently hold a photo, in journey order. */
    fun filledSlots(context: Context): List<String> =
        BUMP_SLOTS.filter { slotFile(context, it).exists() }

    fun deleteSlot(context: Context, slot: String): Boolean =
        slotFile(context, slot).delete()

    /** Delete every bump photo + shared exports (stop / delete-all). */
    fun clearAll(context: Context) {
        bumpDir(context).listFiles()?.forEach { it.delete() }
        exportDir(context).listFiles()?.forEach { it.delete() }
        cameraDir(context).listFiles()?.forEach { it.delete() }
    }
}
