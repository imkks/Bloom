package com.maasaathi.app.feature

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.maasaathi.app.content.FruitSize
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.fruitPhraseEn
import com.maasaathi.app.content.fruitPhraseHi
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.lengthKindEn
import com.maasaathi.app.content.lengthKindHi
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.PregnancyCalendar
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MaaPrimaryButton
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/**
 * Lane D growth: shareable week card (rendered bitmap + text), shared
 * only when the user taps share — Bloom itself sends nothing. The image is written to the app cache and handed
 * to the system share sheet via FileProvider.
 */

/** Plain-text week share (also the image's caption). */
fun weekShareText(
    week: Int, size: FruitSize?, daysLeft: Long, hindi: Boolean,
    imperialLength: Boolean = false, imperialWeight: Boolean = false,
    lens: SizeLens = SizeLens.Fruit,
): String {
    val lines = mutableListOf<String>()
    lines += if (hindi) "सप्ताह $week" else "Week $week"
    if (size != null) {
        lines += if (hindi) sizeComparisonPhraseHi(size, lens) else sizeComparisonPhraseEn(size, lens)
        val dims = listOfNotNull(
            lengthLabel(size, imperialLength)?.let {
                it + " " + if (hindi) lengthKindHi(size) else lengthKindEn(size)
            },
            weightLabel(size, imperialWeight),
        ).joinToString(" · ")
        if (dims.isNotEmpty()) lines += (if (hindi) "लगभग " else "About ") + dims
    }
    lines += when {
        daysLeft > 1 -> if (hindi) "संभावित तारीख़ में $daysLeft दिन" else "$daysLeft days to the due date"
        daysLeft == 1L -> if (hindi) "संभावित तारीख़ कल है" else "Due date is tomorrow"
        daysLeft == 0L -> if (hindi) "आज संभावित तारीख़ है" else "Today is the due date"
        else -> if (hindi) "शिशु का इंतज़ार जारी है" else "Waiting for baby, any day now"
    }
    lines += if (hindi) "— Bloom से साझा किया गया" else "— shared from Bloom"
    return lines.joinToString("\n")
}

/** Share plain text via the system share sheet (user-initiated only). */
fun shareText(
    context: Context, text: String, title: String,
    onFailure: () -> Unit = {},
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(
            Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) { onFailure() }
}

/**
 * Render the week card bitmap: ivory card, bloom petal ring with the
 * fruit at its centre, week, fruit phrase, dimensions, countdown.
 * 1080x1350 (4:5, friendly to every share target).
 */
fun renderWeekCardBitmap(
    week: Int, size: FruitSize?, phrase: String, dimensions: String,
    countdown: String, weekWord: String, widthPx: Int = 1080,
): Bitmap {
    val w = 1080
    val h = 1350
    val bmp = Bitmap.createBitmap(
        widthPx, widthPx * h / w, Bitmap.Config.ARGB_8888,
    )
    val canvas = Canvas(bmp)
    // Draw in 1080x1350 coordinates at any output size, so the
    // on-screen preview is the shared image, just smaller.
    canvas.scale(widthPx / w.toFloat(), widthPx / w.toFloat())
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Ivory background + blush arch.
    paint.color = 0xFFFBF6EF.toInt()
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    paint.color = 0xFFF6DCE2.toInt()
    canvas.drawRoundRect(RectF(90f, 90f, w - 90f, 860f), 420f, 420f, paint)

    // Petal ring (progress through pregnancy) around the fruit.
    val cx = w / 2f
    val cy = 500f
    val ringR = 300f
    val petals = 24
    val filled = ((week - 3).coerceIn(0, 39) * petals / 39f)
    for (i in 0 until petals) {
        val angle = Math.toRadians((i * 360.0 / petals) - 90.0)
        val px = cx + (kotlin.math.cos(angle) * ringR).toFloat()
        val py = cy + (kotlin.math.sin(angle) * ringR).toFloat()
        paint.color = if (i < filled) 0xFF8E3B52.toInt() else 0xFFFFFFFF.toInt()
        canvas.drawCircle(px, py, 26f, paint)
    }
    paint.color = 0xFFFFFDF9.toInt()
    canvas.drawCircle(cx, cy, 255f, paint)

    // Fruit: flat colour body scaled by real length (sqrt), leaf on top.
    if (size != null) {
        val cm = size.lengthCm ?: 0.2
        val scale = kotlin.math.sqrt(cm / 52.6).toFloat().coerceIn(0.12f, 1f)
        val r = 205f * scale
        paint.color = size.colorArgb.toInt()
        canvas.drawOval(RectF(cx - r * 0.85f, cy - r, cx + r * 0.85f, cy + r), paint)
        paint.color = 0x4DFFFFFF
        canvas.drawOval(
            RectF(cx - r * 0.5f, cy - r * 0.65f, cx - r * 0.05f, cy - r * 0.1f), paint,
        )
        paint.color = 0xFF5F7161.toInt()
        canvas.drawOval(RectF(cx - 10f, cy - r - 55f, cx + 95f, cy - r + 5f), paint)
    }

    paint.textAlign = Paint.Align.CENTER
    paint.color = 0xFF35202E.toInt()
    paint.textSize = 120f
    paint.isFakeBoldText = true
    canvas.drawText("$weekWord $week", cx, 1010f, paint)
    paint.isFakeBoldText = false
    paint.textSize = 54f
    paint.color = 0xFF8E3B52.toInt()
    canvas.drawText(phrase, cx, 1095f, paint)
    paint.textSize = 46f
    paint.color = 0xFF6E5A66.toInt()
    if (dimensions.isNotEmpty()) canvas.drawText(dimensions, cx, 1170f, paint)
    canvas.drawText(countdown, cx, 1245f, paint)
    paint.textSize = 40f
    paint.color = 0xFF8A6A2F.toInt()
    canvas.drawText("Bloom", cx, 1315f, paint)
    return bmp
}

/** Render + share the week card image with a text caption. */
fun shareWeekCardImage(
    context: Context, bitmap: Bitmap, caption: String, title: String,
    onFailure: () -> Unit = {},
) {
    try {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "bloom-week-card.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context, context.packageName + ".fileprovider", file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) { onFailure() }
}

/** Share-week screen: preview the card, then share image or text. */
@Composable
fun ShareWeekScreen(env: AppEnv) {
    val today = LocalDate.now()
    // No saved date: no invented week card — add-your-date state instead.
    val due = env.profile.dueDate
    var shareFailed by rememberSaveable { mutableStateOf(false) }
    if (due == null) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
                Spacer(Modifier.weight(1f))
                BloomWordmark()
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(72.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                env.primary("इस सप्ताह का कार्ड साझा करें", "Share this week's card"),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(16.dp))
            BloomCard(color = MaterialTheme.colorScheme.surfaceContainerLow, corner = 28) {
                Text(
                    env.primary(
                        "अभी आपकी संभावित तारीख़ दर्ज नहीं है",
                        "Your estimated due date is not saved yet",
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    env.primary(
                        "तारीख़ डालते ही सप्ताह का कार्ड यहाँ बनेगा।",
                        "Add the date and this week's card appears here.",
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                MaaPrimaryButton(
                    textHindi = env.primary("तारीख़ दर्ज करें", "Add your date"),
                    icon = MaaIcons.Care,
                    onClick = { env.navigate(Route.Settings) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(28.dp))
        }
        return
    }
    val week = PregnancyMath.contentWeek(due, today)
    val size = fruitSizeForWeek(week)
    val lmp = PregnancyMath.lmpFromDueDate(due)
    val daysLeft = PregnancyCalendar.daysLeft(lmp, today)
    val imperialLength = env.profile.lengthUnit == "in"
    val imperialWeight = env.profile.weightUnit == "lb"
    // Lens is local to this card; it must not rewrite the profile setting.
    var lensKey by rememberSaveable { mutableStateOf(env.profile.sizeGuideLens) }
    val lens = SizeLens.fromKey(lensKey)
    val caption = weekShareText(week, size, daysLeft, env.hindi, imperialLength, imperialWeight, lens)
    val phrase = size?.let { if (env.hindi) sizeComparisonPhraseHi(it, lens) else sizeComparisonPhraseEn(it, lens) } ?: ""
    val dimensions = size?.let {
        listOfNotNull(
            lengthLabel(it, imperialLength)?.let { l ->
                l + " " + if (env.hindi) lengthKindHi(it) else lengthKindEn(it)
            },
            weightLabel(it, imperialWeight),
        ).joinToString(" · ")
    } ?: ""
    val countdown = when {
        daysLeft > 1 -> env.primary("संभावित तारीख़ में $daysLeft दिन", "$daysLeft days to the due date")
        daysLeft == 1L -> env.primary("संभावित तारीख़ कल है", "Due date is tomorrow")
        daysLeft == 0L -> env.primary("आज संभावित तारीख़ है", "Today is the due date")
        else -> env.primary("शिशु का इंतज़ार जारी है", "Waiting for baby, any day now")
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BloomBackButton(env.primary("पीछे", "Back")) { env.goBack() }
            Spacer(Modifier.weight(1f))
            BloomWordmark()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(72.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            env.primary("इस सप्ताह का कार्ड साझा करें", "Share this week's card"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(14.dp))
        // WYSIWYG: the preview is the actual shared bitmap rendered
        // smaller — same arch, petal ring, fruit and words.
        val previewBitmap = remember(week, phrase, dimensions, countdown, env.hindi) {
            renderWeekCardBitmap(
                week = week, size = size, phrase = phrase,
                dimensions = if (dimensions.isEmpty()) ""
                else (if (env.hindi) "लगभग " else "About ") + dimensions,
                countdown = countdown,
                weekWord = env.primary("सप्ताह", "Week"),
                widthPx = 540,
            )
        }
        Image(
            bitmap = previewBitmap.asImageBitmap(),
            contentDescription = env.primary(
                "साझा किए जाने वाले कार्ड का पूर्वावलोकन। $caption",
                "Preview of the card that will be shared. $caption",
            ),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth().aspectRatio(0.8f)
                .clip(RoundedCornerShape(24.dp)),
        )
        Spacer(Modifier.height(16.dp))
        // Lens choice after the magic, not before it.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SizeLens.entries.forEach { option ->
                FilterChip(
                    selected = lens == option,
                    onClick = { lensKey = option.key },
                    label = { Text(env.primary(option.labelHi, option.labelEn)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                )
            }
        }
        if (shareFailed) {
            Spacer(Modifier.height(16.dp))
            Text(
                env.primary(
                    "साझा नहीं हो पाया। कोई दूसरा ऐप चुनकर फिर कोशिश करें।",
                    "Sharing did not work. Try again and choose another app.",
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(20.dp))
        MaaPrimaryButton(
            textHindi = env.primary("तस्वीर वाला कार्ड साझा करें", "Share picture card"),
            icon = MaaIcons.Care,
            onClick = {
                val bmp = renderWeekCardBitmap(
                    week = week, size = size, phrase = phrase,
                    dimensions = if (dimensions.isEmpty()) ""
                    else (if (env.hindi) "लगभग " else "About ") + dimensions,
                    countdown = countdown,
                    weekWord = env.primary("सप्ताह", "Week"),
                )
                shareFailed = false
                shareWeekCardImage(
                    env.context, bmp, caption,
                    env.primary("सप्ताह का कार्ड साझा करें", "Share week card"),
                    onFailure = { shareFailed = true },
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        TextButton(
            onClick = {
                shareFailed = false
                shareText(
                    env.context, caption, env.primary("साझा करें", "Share"),
                    onFailure = { shareFailed = true },
                )
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text(env.primary("केवल शब्द साझा करें", "Share words only")) }
        Spacer(Modifier.height(28.dp))
    }
}
