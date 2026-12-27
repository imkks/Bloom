package com.maasaathi.app.feature

import androidx.activity.compose.BackHandler
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.maasaathi.app.data.BUMP_BABY_BORN_SLOT
import com.maasaathi.app.data.BUMP_SLOTS
import com.maasaathi.app.data.BumpFiles
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.data.bumpCollageEligible
import com.maasaathi.app.data.bumpCollageGrid
import com.maasaathi.app.data.bumpWeekForSlot
import com.maasaathi.app.data.clampCropOffset
import com.maasaathi.app.data.coverScale
import com.maasaathi.app.data.cropRectFromTransform
import com.maasaathi.app.data.currentBumpSlot
import com.maasaathi.app.data.lifecycleOf
import com.maasaathi.app.data.Lifecycle
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import com.maasaathi.app.ui.components.MaaSecondaryButton
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.StatusPill
import com.maasaathi.app.ui.theme.Ivory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Bump photo journal (Lane B, map §4.6): 37 slots (week 5..40 +
 * baby_born), photos in filesDir/bump/{slot}.jpg, picked or captured
 * through system contracts (no camera/storage permission), framed with
 * a simple pan/zoom crop (10:13 or square, JPEG q80), previewed,
 * shared via FileProvider, and gathered into a collage once 4+ photos
 * exist. Photos leave the phone only when she shares them herself.
 */

private sealed interface BumpState {
    data object Gallery : BumpState
    data class Crop(val slot: String, val bitmap: Bitmap) : BumpState
    data class Preview(val slot: String) : BumpState
}

internal fun bumpSlotLabel(env: AppEnv, slot: String): String =
    if (slot == BUMP_BABY_BORN_SLOT) env.primary("शिशु आ गया", "Baby is here")
    else env.primary("सप्ताह ${bumpWeekForSlot(slot)}", "Week ${bumpWeekForSlot(slot)}")

@Composable
fun BumpScreen(env: AppEnv) {
    val today = LocalDate.now()
    var refresh by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf<BumpState>(BumpState.Gallery) }
    var sourceSlot by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }
    var collageFile by remember { mutableStateOf<File?>(null) }
    var pendingSourceSlot by remember { mutableStateOf<String?>(null) }
    var makingCollage by remember { mutableStateOf(false) }

    // System back returns to the gallery, not out of Bump entirely.
    BackHandler(enabled = state !is BumpState.Gallery) {
        state = BumpState.Gallery
    }
    val filled = remember(refresh) { BumpFiles.filledSlots(env.context) }
    val gestationalWeek = env.profile.dueDate?.let {
        PregnancyMath.weekForDisplay(it, today)
    } ?: 0
    val babyBorn = lifecycleOf(env.profile) == Lifecycle.POSTPARTUM
    val currentSlot = currentBumpSlot(gestationalWeek, babyBorn)

    fun startCrop(slot: String, bitmap: Bitmap?) {
        if (bitmap == null) {
            message = env.primary(
                "यह फ़ोटो खुल नहीं पाई। दूसरी फ़ोटो चुनें।",
                "That photo could not be opened. Please choose another."
            )
        } else {
            message = ""
            state = BumpState.Crop(slot, bitmap)
        }
    }

    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val slot = sourceSlot
        if (uri != null && slot != null) {
            env.scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeUriBitmap(env.context, uri, maxDim = 2048)
                }
                startCrop(slot, bitmap)
            }
        }
        sourceSlot = null
    }
    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        val slot = sourceSlot
        if (uri != null && slot != null) {
            env.scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeUriBitmap(env.context, uri, maxDim = 2048)
                }
                startCrop(slot, bitmap)
            }
        }
        sourceSlot = null
    }
    var cameraSlot by remember { mutableStateOf<String?>(null) }
    var cameraFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val slot = cameraSlot
        val file = cameraFile
        if (success && slot != null && file != null && file.exists()) {
            env.scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeFileBitmap(file, maxDim = 2048)
                }
                startCrop(slot, bitmap)
            }
        }
        cameraSlot = null
    }

    fun chooseSource(slot: String, source: String) {
        when (source) {
            "library" -> {
                sourceSlot = slot
                pickLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
            "files" -> {
                sourceSlot = slot
                fileLauncher.launch("image/*")
            }
            "camera" -> {
                val dir = BumpFiles.cameraDir(env.context).apply { mkdirs() }
                val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
                cameraSlot = slot
                cameraFile = file
                val uri = FileProvider.getUriForFile(
                    env.context, env.context.packageName + ".fileprovider", file
                )
                cameraLauncher.launch(uri)
            }
        }
    }

    when (val current = state) {
        is BumpState.Crop -> {
            BumpCropScreen(
                env = env,
                slot = current.slot,
                bitmap = current.bitmap,
                onCancel = { state = BumpState.Gallery },
                onSaved = {
                    refresh++
                    state = BumpState.Preview(current.slot)
                }
            )
            return
        }
        is BumpState.Preview -> {
            BumpPreviewScreen(
                env = env,
                slot = current.slot,
                refresh = refresh,
                onBack = { state = BumpState.Gallery },
                onReplace = { pendingSourceSlot = current.slot },
                onDeleted = {
                    refresh++
                    state = BumpState.Gallery
                }
            )
            // Source chooser is rendered below as a dialog over the preview.
            SourceChooserDialog(
                env = env,
                slot = pendingSourceSlot,
                onDismiss = { pendingSourceSlot = null },
                onChoose = { slot, source ->
                    pendingSourceSlot = null
                    chooseSource(slot, source)
                }
            )
            return
        }
        BumpState.Gallery -> Unit
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(env.primary("बढ़ता पेट, हर सप्ताह", "Your bump, week by week"),
            style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "हर सप्ताह एक फ़ोटो। साझा करना आपके हाथ में।",
                "One photo each week — only on this phone. Sharing is always your choice."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
                text = env.primary(
                    "${filled.size} / ${BUMP_SLOTS.size} पल सहेजे गए",
                    "${filled.size} of ${BUMP_SLOTS.size} moments saved"
                ),
                tone = com.maasaathi.app.ui.components.PillTone.Sage
            )
            Spacer(Modifier.weight(1f))
            if (bumpCollageEligible(filled.size)) {
                MaaSecondaryButton(
                    textHindi = env.primary("कोलाज बनाएँ", "Make a collage"),
                    onClick = {
                        if (!makingCollage) {
                            makingCollage = true
                            env.scope.launch {
                                val file = withContext(Dispatchers.IO) {
                                    buildCollage(env, filled)
                                }
                                makingCollage = false
                                if (file != null) collageFile = file
                                else message = env.primary(
                                    "कोलाज नहीं बन पाया। फिर कोशिश करें।",
                                    "The collage could not be made. Please try again."
                                )
                            }
                        }
                    }
                )
            }
        }
        if (message.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(BUMP_SLOTS, key = { it }) { slot ->
                BumpTile(
                    env = env,
                    slot = slot,
                    filled = slot in filled,
                    isCurrent = slot == currentSlot,
                    refresh = refresh,
                    onClick = {
                        if (slot in filled) state = BumpState.Preview(slot)
                        else pendingSourceSlot = slot
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OfflineLine(
            text = env.primary(
                "फ़ोटो इसी फ़ोन में रहती हैं।",
                "Photos stay on this phone."
            )
        )
        Spacer(Modifier.height(20.dp))
    }

    SourceChooserDialog(
        env = env,
        slot = pendingSourceSlot,
        onDismiss = { pendingSourceSlot = null },
        onChoose = { slot, source ->
            pendingSourceSlot = null
            chooseSource(slot, source)
        }
    )

    collageFile?.let { file ->
        CollagePreviewDialog(
            env = env, file = file,
            onDismiss = { collageFile = null }
        )
    }
}

@Composable
private fun SourceChooserDialog(
    env: AppEnv,
    slot: String?,
    onDismiss: () -> Unit,
    onChoose: (String, String) -> Unit
) {
    if (slot == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                env.primary(
                    "${bumpSlotLabel(env, slot)} की फ़ोटो",
                    "Photo for ${bumpSlotLabel(env, slot)}"
                )
            )
        },
        text = {
            Column {
                Text(
                    env.primary(
                        "फ़ोटो चुनें — Bloom को कैमरा अनुमति नहीं चाहिए।",
                        "Where should the photo come from? Bloom needs no camera or photo permission — your phone handles the choosing."
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(16.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("फ़ोटो लाइब्रेरी से चुनें", "Choose from photo library"),
                    onClick = { onChoose(slot, "library") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                MaaSecondaryButton(
                    textHindi = env.primary("कैमरे से फ़ोटो लें", "Take a photo"),
                    onClick = { onChoose(slot, "camera") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                BloomOutlinedButton(
                    text = env.primary("फ़ाइल से चुनें", "Choose a file"),
                    onClick = { onChoose(slot, "files") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(env.primary("रद्द करें", "Cancel"))
            }
        }
    )
}

@Composable
private fun BumpTile(
    env: AppEnv,
    slot: String,
    filled: Boolean,
    isCurrent: Boolean,
    refresh: Int,
    onClick: () -> Unit
) {
    val label = bumpSlotLabel(env, slot)
    Column(
        Modifier.semantics {
            contentDescription = label + ", " + when {
                filled -> env.primary("फ़ोटो है, देखने के लिए छुएँ", "photo saved, tap to view")
                isCurrent -> env.primary("यह सप्ताह, फ़ोटो जोड़ें", "this week, add a photo")
                else -> env.primary("फ़ोटो जोड़ें", "add a photo")
            }
        }
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(10f / 13f)
                .clip(RoundedCornerShape(18.dp))
                .background(if (filled) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    width = if (isCurrent) 3.dp else 1.dp,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(18.dp)
                )
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (filled) {
                val thumb = remember(slot, refresh) {
                    decodeFileBitmap(BumpFiles.slotFile(env.context, slot), maxDim = 400)
                }
                if (thumb != null) {
                    Image(
                        bitmap = thumb.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        if (isCurrent) env.primary("यह सप्ताह\nफ़ोटो जोड़ें", "This week\nadd a photo")
                        else env.primary("फ़ोटो जोड़ें", "Add photo"),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ------------------------------------------------------------------- crop

@Composable
private fun BumpCropScreen(
    env: AppEnv,
    slot: String,
    bitmap: Bitmap,
    onCancel: () -> Unit,
    onSaved: () -> Unit
) {
    var square by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var frameSize by remember { mutableStateOf(IntSize.Zero) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val aspect = if (square) 1f else 10f / 13f

    fun clampedOffset(candidate: Offset, zoomValue: Float): Offset {
        if (frameSize.width == 0) return candidate
        val scale = coverScale(bitmap.width, bitmap.height,
            frameSize.width.toFloat(), frameSize.height.toFloat()) * zoomValue
        return Offset(
            clampCropOffset(candidate.x, frameSize.width.toFloat(), bitmap.width, scale),
            clampCropOffset(candidate.y, frameSize.height.toFloat(), bitmap.height, scale)
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { onCancel() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(
                "${bumpSlotLabel(env, slot)} — फ़ोटो सजाएँ",
                "${bumpSlotLabel(env, slot)} — frame your photo"
            ),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "फ़ोटो खींचकर जगह बदलें, दो उँगलियों से बड़ा-छोटा करें।",
                "Drag to move the photo, pinch to zoom."
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        Box(
            Modifier.fillMaxWidth().aspectRatio(aspect)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .onSizeChanged { frameSize = it }
                .pointerInput(bitmap, square) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        val newZoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                        zoom = newZoom
                        offset = clampedOffset(offset + pan, newZoom)
                    }
                }
                .semantics {
                    contentDescription = env.primary(
                        "फ़ोटो फ्रेम। खींचकर जगह बदलें।",
                        "Photo frame. Drag to reposition."
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                if (frameSize.width > 0) {
                    val scale = coverScale(bitmap.width, bitmap.height,
                        size.width, size.height) * zoom
                    val clamped = Offset(
                        clampCropOffset(offset.x, size.width, bitmap.width, scale),
                        clampCropOffset(offset.y, size.height, bitmap.height, scale)
                    )
                    drawImage(
                        image = bitmap.asImageBitmap(),
                        dstOffset = IntOffset(
                            clamped.x.roundToInt(), clamped.y.roundToInt()
                        ),
                        dstSize = IntSize(
                            (bitmap.width * scale).roundToInt(),
                            (bitmap.height * scale).roundToInt()
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !square,
                onClick = { square = false; zoom = 1f; offset = Offset.Zero },
                label = { Text(env.primary("लंबा (10:13)", "Tall (10:13)")) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            FilterChip(
                selected = square,
                onClick = { square = true; zoom = 1f; offset = Offset.Zero },
                label = { Text(env.primary("चौकोर", "Square")) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            Spacer(Modifier.weight(1f))
            BloomOutlinedButton(
                text = "−",
                onClick = {
                    zoom = (zoom / 1.25f).coerceIn(1f, 4f)
                    offset = clampedOffset(offset, zoom)
                },
                modifier = Modifier.semantics {
                    contentDescription = env.primary("छोटा करें", "Zoom out")
                }
            )
            BloomOutlinedButton(
                text = "+",
                onClick = {
                    zoom = (zoom * 1.25f).coerceIn(1f, 4f)
                    offset = clampedOffset(offset, zoom)
                },
                modifier = Modifier.semantics {
                    contentDescription = env.primary("बड़ा करें", "Zoom in")
                }
            )
        }
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(error, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))
        MaaPrimaryButton(
            textHindi = env.primary("फ़ोटो सहेजें", "Save photo"),
            icon = MaaIcons.Check,
            enabled = !saving,
            onClick = {
                if (frameSize.width == 0) return@MaaPrimaryButton
                saving = true
                val scale = coverScale(bitmap.width, bitmap.height,
                    frameSize.width.toFloat(), frameSize.height.toFloat()) * zoom
                val clamped = Offset(
                    clampCropOffset(offset.x, frameSize.width.toFloat(), bitmap.width, scale),
                    clampCropOffset(offset.y, frameSize.height.toFloat(), bitmap.height, scale)
                )
                val rect = cropRectFromTransform(
                    bitmap.width, bitmap.height,
                    frameSize.width.toFloat(), frameSize.height.toFloat(),
                    scale, clamped.x, clamped.y
                )
                env.scope.launch {
                    val ok = withContext(Dispatchers.IO) {
                        saveCroppedPhoto(env.context, slot, bitmap, rect)
                    }
                    if (ok) {
                        val file = BumpFiles.slotFile(env.context, slot)
                        com.maasaathi.app.data.MaaDatabase.get(env.context)
                            .bumpDao().upsert(
                                com.maasaathi.app.data.BumpPhoto(
                                    slot,
                                    updatedEpochMs = System.currentTimeMillis(),
                                    byteSize = file.length()
                                )
                            )
                    }
                    saving = false
                    if (ok) onSaved() else error = env.primary(
                        "फ़ोटो सहेज नहीं पाई। फिर कोशिश करें।",
                        "The photo could not be saved. Please try again."
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        BloomOutlinedButton(
            text = env.primary("रद्द करें", "Cancel"),
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(28.dp))
    }
}

// ---------------------------------------------------------------- preview

@Composable
private fun BumpPreviewScreen(
    env: AppEnv,
    slot: String,
    refresh: Int,
    onBack: () -> Unit,
    onReplace: () -> Unit,
    onDeleted: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }
    val bitmap = remember(slot, refresh) {
        decodeFileBitmap(BumpFiles.slotFile(env.context, slot), maxDim = 1400)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { onBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(bumpSlotLabel(env, slot), style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().aspectRatio(10f / 13f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = env.primary(
                        "${bumpSlotLabel(env, slot)} की फ़ोटो",
                        "Photo for ${bumpSlotLabel(env, slot)}"
                    ),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    env.primary("फ़ोटो खुल नहीं पाई।", "This photo could not be opened."),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        MaaPrimaryButton(
            textHindi = env.primary("फ़ोटो साझा करें", "Share this photo"),
            onClick = {
                shareFile(
                    env, BumpFiles.slotFile(env.context, slot),
                    env.primary("फ़ोटो साझा करें", "Share photo")
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        MaaSecondaryButton(
            textHindi = env.primary("दूसरी फ़ोटो लगाएँ", "Replace photo"),
            onClick = onReplace,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        BloomOutlinedButton(
            text = env.primary("फ़ोटो मिटाएँ", "Delete photo"),
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(28.dp))
    }

    if (confirmDelete) {
        ConfirmDialog(
            env = env,
            titleHi = "यह फ़ोटो मिटाएँ?", titleEn = "Delete this photo?",
            bodyHi = "मिटी हुई फ़ोटो वापस नहीं आएगी।",
            bodyEn = "A deleted photo cannot be brought back.",
            confirmHi = "हाँ, मिटाएँ", confirmEn = "Yes, delete",
            onDismiss = { confirmDelete = false },
            onConfirm = {
                confirmDelete = false
                BumpFiles.deleteSlot(env.context, slot)
                env.scope.launch {
                    com.maasaathi.app.data.MaaDatabase.get(env.context)
                        .bumpDao().deleteSlot(slot)
                }
                onDeleted()
            }
        )
    }
}

@Composable
private fun CollagePreviewDialog(env: AppEnv, file: File, onDismiss: () -> Unit) {
    val bitmap = remember(file.absolutePath, file.lastModified()) {
        decodeFileBitmap(file, maxDim = 1200)
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    env.primary("आपकी यात्रा, एक तस्वीर में", "Your journey, in one picture"),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = env.primary(
                            "सप्ताह-दर-सप्ताह फ़ोटो कोलाज", "Week-by-week photo collage"
                        ),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
                Spacer(Modifier.height(20.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("कोलाज साझा करें", "Share collage"),
                    onClick = {
                        shareFile(env, file, env.primary("कोलाज साझा करें", "Share collage"))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                BloomOutlinedButton(
                    text = env.primary("बंद करें", "Close"),
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ------------------------------------------------------------ file helpers

internal fun shareFile(env: AppEnv, file: File, chooserTitle: String) {
    if (!file.exists()) return
    try {
        val uri = FileProvider.getUriForFile(
            env.context, env.context.packageName + ".fileprovider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        env.context.startActivity(
            Intent.createChooser(intent, chooserTitle)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
        // No app can receive the share; stay quiet rather than crash.
    }
}

internal fun shareFiles(env: AppEnv, files: List<File>, chooserTitle: String) {
    val existing = files.filter { it.exists() }
    if (existing.isEmpty()) return
    try {
        val uris = ArrayList(existing.map {
            FileProvider.getUriForFile(
                env.context, env.context.packageName + ".fileprovider", it
            )
        })
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/jpeg"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        env.context.startActivity(
            Intent.createChooser(intent, chooserTitle)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
    }
}

private fun decodeUriBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { input ->
            decodeSampled(input.readBytes(), maxDim)
        } ?: return null
        applyOrientation(bitmap, orientation)
    } catch (_: Exception) {
        null
    }
}

internal fun decodeFileBitmap(file: File, maxDim: Int): Bitmap? {
    if (!file.exists()) return null
    return try {
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val bitmap = decodeSampled(file.readBytes(), maxDim) ?: return null
        applyOrientation(bitmap, orientation)
    } catch (_: Exception) {
        null
    }
}

private fun decodeSampled(bytes: ByteArray, maxDim: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxDim) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        else -> return bitmap
    }
    return try {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (_: Exception) {
        bitmap
    }
}

private fun saveCroppedPhoto(
    context: Context,
    slot: String,
    bitmap: Bitmap,
    rect: com.maasaathi.app.data.CropRect
): Boolean {
    return try {
        var cropped = Bitmap.createBitmap(
            bitmap, rect.left, rect.top, rect.width, rect.height
        )
        val maxWidth = 1200
        if (cropped.width > maxWidth) {
            val scaledHeight = (cropped.height.toFloat() * maxWidth / cropped.width)
                .roundToInt().coerceAtLeast(1)
            cropped = Bitmap.createScaledBitmap(cropped, maxWidth, scaledHeight, true)
        }
        val dir = BumpFiles.bumpDir(context).apply { mkdirs() }
        val file = File(dir, "$slot.jpg")
        FileOutputStream(file).use { out ->
            cropped.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }
        true
    } catch (_: Exception) {
        false
    }
}

/** Grid collage of the filled slots with week labels, saved for sharing. */
private fun buildCollage(env: AppEnv, filledSlots: List<String>): File? {
    return try {
        val photos = filledSlots.mapNotNull { slot ->
            decodeFileBitmap(BumpFiles.slotFile(env.context, slot), maxDim = 600)
                ?.let { slot to it }
        }
        if (!bumpCollageEligible(photos.size)) return null
        val (columns, rows) = bumpCollageGrid(photos.size)
        val cellWidth = 360
        val cellHeight = (cellWidth * 13 / 10)
        val gap = 12
        val labelHeight = 44
        val width = columns * cellWidth + (columns + 1) * gap
        val height = rows * (cellHeight + labelHeight) + (rows + 1) * gap
        val collage = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(collage)
        canvas.drawColor(android.graphics.Color.rgb(251, 246, 239)) // Ivory
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(142, 59, 82) // MaterialTheme.colorScheme.primary
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
        photos.forEachIndexed { index, (slot, photo) ->
            val col = index % columns
            val row = index / columns
            val left = gap + col * (cellWidth + gap)
            val top = gap + row * (cellHeight + labelHeight + gap)
            // Centre-crop the photo into the 10:13 cell.
            val scale = max(
                cellWidth.toFloat() / photo.width,
                cellHeight.toFloat() / photo.height
            )
            val srcWidth = (cellWidth / scale).roundToInt().coerceAtMost(photo.width)
            val srcHeight = (cellHeight / scale).roundToInt().coerceAtMost(photo.height)
            val srcLeft = ((photo.width - srcWidth) / 2).coerceAtLeast(0)
            val srcTop = ((photo.height - srcHeight) / 2).coerceAtLeast(0)
            canvas.drawBitmap(
                photo,
                android.graphics.Rect(srcLeft, srcTop, srcLeft + srcWidth, srcTop + srcHeight),
                android.graphics.Rect(left, top, left + cellWidth, top + cellHeight),
                null
            )
            canvas.drawText(
                bumpSlotLabel(env, slot),
                left + cellWidth / 2f,
                top + cellHeight + 34f,
                labelPaint
            )
        }
        val dir = BumpFiles.exportDir(env.context).apply { mkdirs() }
        val file = File(dir, "collage.jpg")
        FileOutputStream(file).use { out ->
            collage.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        file
    } catch (_: Exception) {
        null
    }
}
