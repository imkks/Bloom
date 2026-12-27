package com.maasaathi.app.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.maasaathi.app.content.RichResourceCatalogs
import com.maasaathi.app.content.SizeLens
import com.maasaathi.app.content.actualSizeForWeek
import com.maasaathi.app.content.anatomyPointsForWeek
import com.maasaathi.app.content.fruitSizeForWeek
import com.maasaathi.app.content.lengthKindEn
import com.maasaathi.app.content.lengthKindHi
import com.maasaathi.app.content.lengthLabel
import com.maasaathi.app.content.sizeComparisonPhraseEn
import com.maasaathi.app.content.sizeComparisonPhraseHi
import com.maasaathi.app.content.weightLabel
import com.maasaathi.app.data.PregnancyMath
import com.maasaathi.app.ui.components.BloomBackButton
import com.maasaathi.app.ui.components.BloomCard
import com.maasaathi.app.ui.components.BloomMedia
import com.maasaathi.app.ui.components.BloomMediaImage
import com.maasaathi.app.ui.components.BloomMediaPlaceholder
import com.maasaathi.app.ui.components.BloomOutlinedButton
import com.maasaathi.app.ui.components.BloomWordmark
import com.maasaathi.app.ui.components.ListenButton
import com.maasaathi.app.ui.components.MaaIcons
import com.maasaathi.app.ui.components.MediaTier
import com.maasaathi.app.ui.components.OfflineLine
import com.maasaathi.app.ui.components.PillTone
import com.maasaathi.app.ui.components.StatusPill
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Interactive Baby Studio (offline replacement for heavy Unity 3D modules):
 *  - Clean placeholder stage for future fetal artwork (weeks 4..40)
 *  - 3 tappable anatomy Points of Interest per week (111 EN+HI entries)
 *  - DPI-calibrated Actual-Size mode with physical cm / in ruler
 *  - 3-Lens Size Guide switcher (Fruit · Sweets · Animals)
 *  - Saved tone preference for when final artwork lands
 */
@Composable
fun BabyStudioScreen(env: AppEnv) {
    val today = LocalDate.now()
    val due = env.profile.dueDate ?: today.plusWeeks(16)
    val initialWeek = PregnancyMath.contentWeek(due, today).coerceIn(4, 40)
    var week by rememberSaveable { mutableIntStateOf(initialWeek) }
    // 0 = Baby (fetal + anatomy POIs), 1 = Belly progression, 2 = Actual size on screen
    var studioMode by rememberSaveable { mutableIntStateOf(0) }
    // Week-extras catalog parses off the main thread (cached after first load).
    var extras by androidx.compose.runtime.remember(week) {
        mutableStateOf<com.maasaathi.app.content.WeekMediaExtras?>(null)
    }
    LaunchedEffect(week) {
        extras = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            RichResourceCatalogs.weekExtrasFor(env.context, week)
        }
    }
    // Prefetch this week's and next week's belly + baby-size images.
    LaunchedEffect(week) {
        val paths = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            listOf(
                RichResourceCatalogs.weekExtrasFor(env.context, week)?.bellyImage,
                RichResourceCatalogs.weekExtrasFor(env.context, week + 1)?.bellyImage,
                RichResourceCatalogs.fruitPhotoAssetForWeek(week),
                RichResourceCatalogs.fruitPhotoAssetForWeek(week + 1),
            )
        }
        BloomMedia.prefetch(env.context, paths)
    }
    val points = anatomyPointsForWeek(week)
    var selectedPinIndex by rememberSaveable(week) { mutableIntStateOf(0) }
    val activePoint = points.getOrNull(selectedPinIndex) ?: points.firstOrNull()
    val size = fruitSizeForWeek(week)
    val lens = SizeLens.fromKey(env.profile.sizeGuideLens)
    val imperialLen = env.profile.lengthUnit == "in"
    val imperialWt = env.profile.weightUnit == "lb"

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
            TextButton(
                onClick = { env.openWeek(week) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(env.primary("गाइड", "Guide"))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary("शिशु स्टूडियो · सप्ताह $week", "Baby studio · Week $week"),
            style = MaterialTheme.typography.displaySmall,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            env.primary(
                "हर सप्ताह विकास के 3 बिंदु · वास्तविक आकार। चित्र एक बार डाउनलोड, फिर ऑफ़लाइन।",
                "3 development points each week · actual-size scale. Illustrations download once, then offline.",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))

        // Mode toggle: Baby Anatomy vs Belly Growth vs Actual Size on Screen
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = studioMode == 0,
                onClick = { studioMode = 0 },
                label = { Text(env.primary("शिशु", "Baby")) },
                modifier = Modifier.weight(1f).height(52.dp),
            )
            FilterChip(
                selected = studioMode == 1,
                onClick = { studioMode = 1 },
                label = { Text(env.primary("पेट का आकार", "Belly")) },
                modifier = Modifier.weight(1f).height(52.dp),
            )
            FilterChip(
                selected = studioMode == 2,
                onClick = { studioMode = 2 },
                label = { Text(env.primary("वास्तविक आकार", "Actual size")) },
                modifier = Modifier.weight(1f).height(52.dp),
            )
        }
        Spacer(Modifier.height(14.dp))

        if (studioMode == 0) {
            // Weekly fetal visual stage + 3 interactive anatomy POI pins
            val scheme = MaterialTheme.colorScheme
            BloomCard(color = scheme.surfaceContainerLow, corner = 32) {
                BoxWithConstraints(
                    Modifier.fillMaxWidth().aspectRatio(1.04f)
                ) {
                    val stageW = constraints.maxWidth.toFloat()
                    val stageH = constraints.maxHeight.toFloat()
                    val fetalPath = extras?.fetalImage.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                    ) {
                        BloomMediaImage(
                            relativePath = fetalPath,
                            tier = MediaTier.Core,
                            contentDescription = env.primary(
                                "सप्ताह $week का शिशु विकास चित्र",
                                "Baby development illustration for week $week",
                            ),
                            contentScale = ContentScale.Fit,
                            maxDimensionPx = 900,
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            fallback = {
                                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                                Box(Modifier.fillMaxSize()) {
                                    Canvas(Modifier.fillMaxSize()) {
                                        drawRoundRect(
                                            color = scheme.primaryContainer.copy(alpha = 0.45f),
                                            topLeft = Offset(12f, 12f),
                                            size = Size(this.size.width - 24f, this.size.height - 24f),
                                            cornerRadius = CornerRadius(48f, 48f),
                                        )
                                        drawRoundRect(
                                            color = scheme.outline.copy(alpha = 0.5f),
                                            topLeft = Offset(12f, 12f),
                                            size = Size(this.size.width - 24f, this.size.height - 24f),
                                            cornerRadius = CornerRadius(48f, 48f),
                                            style = Stroke(width = 3f, pathEffect = dash),
                                        )
                                    }
                                    StatusPill(
                                        text = env.primary("सप्ताह $week", "Week $week"),
                                        tone = PillTone.Neutral,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            },
                        )
                    }
                    points.forEachIndexed { idx, pt ->
                        val selected = idx == selectedPinIndex
                        val pinSizePx = with(LocalDensity.current) { 48.dp.toPx() }
                        val xPx = (stageW * pt.xFrac - pinSizePx / 2f)
                            .coerceIn(8f, (stageW - pinSizePx - 8f).coerceAtLeast(8f))
                        val yPx = (stageH * pt.yFrac - pinSizePx / 2f)
                            .coerceIn(8f, (stageH - pinSizePx - 8f).coerceAtLeast(8f))
                        Surface(
                            onClick = { selectedPinIndex = idx },
                            shape = CircleShape,
                            color = if (selected) scheme.primary else scheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            contentColor = if (selected) scheme.onPrimary else scheme.primary,
                            border = BorderStroke(
                                width = if (selected) 2.5.dp else 1.5.dp,
                                color = if (selected) scheme.tertiary else scheme.primary,
                            ),
                            modifier = Modifier
                                .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                                .size(48.dp)
                                .semantics {
                                    contentDescription = env.primary(pt.titleHi, pt.titleEn)
                                },
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("${idx + 1}", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            // Numbered POI selector row for easy thumb access / screen readers
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                points.forEachIndexed { idx, pt ->
                    FilterChip(
                        selected = idx == selectedPinIndex,
                        onClick = { selectedPinIndex = idx },
                        label = {
                            Text(
                                "${idx + 1}. " + env.primary(pt.titleHi, pt.titleEn),
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            if (activePoint != null) {
                BloomCard(color = MaterialTheme.colorScheme.primaryContainer, corner = 28) {
                    StatusPill(
                        text = env.primary("विकास बिंदु ${selectedPinIndex + 1} / ${points.size}", "Point ${selectedPinIndex + 1} of ${points.size}"),
                        tone = PillTone.Apricot,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        env.primary(activePoint.titleHi, activePoint.titleEn),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        env.primary(activePoint.bodyHi, activePoint.bodyEn),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    ListenButton(
                        onClick = {
                            env.speak(
                                "${activePoint.titleHi}। ${activePoint.bodyHi}",
                                "${activePoint.titleEn}. ${activePoint.bodyEn}",
                            )
                        },
                        labelHindi = env.primary("सुनें", "Listen"),
                        durationText = env.listenDuration(activePoint.bodyHi, activePoint.bodyEn),
                    )
                }
            }
        } else if (studioMode == 1) {
            // Belly progression view (CDN-tier WebP)
            val scheme = MaterialTheme.colorScheme
            BloomCard(color = scheme.surfaceContainerLow, corner = 32) {
                StatusPill(
                    text = env.primary("सप्ताह $week · पेट का बदलाव", "Week $week · Belly progression"),
                    tone = PillTone.Blush,
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth().aspectRatio(0.92f).clip(RoundedCornerShape(24.dp)),
                ) {
                    BloomMediaImage(
                        relativePath = extras?.bellyImage.orEmpty(),
                        tier = MediaTier.Cdn,
                        contentDescription = env.primary(
                            "सप्ताह $week में पेट का अनुमानित आकार",
                            "Approximate belly progression at week $week",
                        ),
                        contentScale = ContentScale.Fit,
                        maxDimensionPx = 960,
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        fallback = {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                BloomMediaPlaceholder(Modifier.fillMaxSize())
                                Text(
                                    env.primary(
                                        "पेट का चित्र अभी उपलब्ध नहीं — ऑनलाइन होते ही डाउनलोड होगा।",
                                        "Belly illustration not downloaded yet — it will fetch when online.",
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        },
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    env.primary(
                        "हर शरीर और गर्भावस्था अलग दिखती है — यह केवल एक सामान्य अनुमान है।",
                        "Every body and pregnancy looks different — this is only a general illustration.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        } else {
            // DPI-calibrated Actual Size mode
            ActualSizeStage(env, week, imperialLen)
        }

        Spacer(Modifier.height(16.dp))

        // Week stepper + horizontal quick week ribbon
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BloomOutlinedButton(
                text = env.primary("← पिछला", "← Prev"),
                onClick = { if (week > 4) week -= 1 },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            Text(
                env.primary("सप्ताह $week / 40", "Week $week of 40"),
                style = MaterialTheme.typography.titleMedium,
            )
            BloomOutlinedButton(
                text = env.primary("अगला →", "Next →"),
                onClick = { if (week < 40) week += 1 },
                modifier = Modifier.heightIn(min = 48.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (4..40).forEach { w ->
                FilterChip(
                    selected = w == week,
                    onClick = { week = w },
                    label = { Text("$w") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        // 3-Lens Size Guide Switcher (Fruit · Sweets · Animals)
        if (size != null) {
            BloomCard(corner = 28) {
                Text(
                    env.primary("तुलना का तरीका चुनें", "Compare baby's size as"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SizeLens.entries.forEach { option ->
                        FilterChip(
                            selected = lens == option,
                            onClick = { env.updateProfile { it.copy(sizeGuideLens = option.key) } },
                            label = { Text(env.primary(option.labelHi, option.labelEn)) },
                            modifier = Modifier.weight(1f).height(48.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                val phrase = if (env.hindi) sizeComparisonPhraseHi(size, lens)
                else sizeComparisonPhraseEn(size, lens)
                Text(phrase, style = MaterialTheme.typography.titleLarge)
                val dims = listOfNotNull(
                    lengthLabel(size, imperialLen)?.let {
                        "$it " + if (env.hindi) lengthKindHi(size) else lengthKindEn(size)
                    },
                    weightLabel(size, imperialWt),
                ).joinToString(" · ")
                if (dims.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        (if (env.hindi) "लगभग " else "About ") + dims,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(14.dp))
                BloomOutlinedButton(
                    text = env.primary("सप्ताह का कार्ड साझा करें", "Share week card"),
                    icon = MaaIcons.Share,
                    onClick = { env.navigate(Route.ShareWeek) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        OfflineLine(
            text = env.primary(
                "औसत अनुमान · हर शिशु अलग होता है · रिकॉर्ड इसी फ़ोन में",
                "Average estimates · Every baby differs · Records stay on this phone",
            )
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ActualSizeStage(env: AppEnv, week: Int, imperial: Boolean) {
    val spec = actualSizeForWeek(week)
    val context = LocalContext.current
    val density = LocalDensity.current
    val ydpi = context.resources.displayMetrics.ydpi.takeIf { it > 60f } ?: 320f
    // True physical pixels for spec.lengthCm: (cm / 2.54) * ydpi
    val pxPerCm = ydpi / 2.54f
    val maxBoxCm = 11.5f
    val clampedCm = spec.lengthCm.toFloat().coerceIn(0.2f, maxBoxCm)
    val barHeightDp = with(density) { (clampedCm * pxPerCm).toDp() }
    val scheme = MaterialTheme.colorScheme
    val displayMeasure = if (imperial) {
        String.format(java.util.Locale.US, "%.2f in", spec.lengthCm / 2.54)
    } else {
        String.format(java.util.Locale.US, "%.1f cm", spec.lengthCm)
    }

    BloomCard(color = scheme.surfaceContainerLow, corner = 32) {
        StatusPill(
            text = if (spec.isFootScale) env.primary("पैमाने पर शिशु का पैर", "Foot scale (actual size)")
            else env.primary("पैमाने पर पूरी लंबाई", "Full length (actual size)"),
            tone = PillTone.Blush,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            env.primary(spec.labelHi, spec.labelEn) + " · $displayMeasure",
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            // Physical cm ruler ticks alongside the true-scale placeholder capsule
            val rulerHeightDp = barHeightDp.coerceAtLeast(36.dp)
            Canvas(Modifier.width(44.dp).height(rulerHeightDp)) {
                drawLine(
                    color = scheme.outline,
                    start = Offset(size.width - 4f, 0f),
                    end = Offset(size.width - 4f, size.height),
                    strokeWidth = 3f,
                )
                val cmCount = kotlin.math.ceil(clampedCm.toDouble()).toInt().coerceAtLeast(1)
                for (i in 0..cmCount) {
                    val y = (i * pxPerCm).coerceAtMost(size.height)
                    drawLine(
                        color = scheme.outline,
                        start = Offset(size.width - 22f, y),
                        end = Offset(size.width - 4f, y),
                        strokeWidth = 3f,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = scheme.primaryContainer,
                border = BorderStroke(2.dp, scheme.primary),
                modifier = Modifier
                    .width(if (spec.isFootScale) 72.dp else 64.dp)
                    .height(barHeightDp.coerceAtLeast(8.dp)),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (barHeightDp >= 32.dp) {
                        Text(
                            displayMeasure,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            env.primary(
                "यह आपके फ़ोन की स्क्रीन घनत्व के अनुसार लगभग वास्तविक आकार दिखाता है। अंतिम चित्र बाद में यहाँ जोड़ा जाएगा।",
                "Scaled to your phone's reported screen DPI as an approximate real-size guide. Final artwork slots in here.",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
        )
    }
}
