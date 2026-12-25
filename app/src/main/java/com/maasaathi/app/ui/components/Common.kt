package com.maasaathi.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.theme.Apricot
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.BloomSerifFamily
import com.maasaathi.app.ui.theme.BloomTargets
import com.maasaathi.app.ui.theme.Ivory
import com.maasaathi.app.ui.theme.OnApricot
import com.maasaathi.app.ui.theme.OnBlush
import com.maasaathi.app.ui.theme.OnSageContainer
import com.maasaathi.app.ui.theme.Rosewood
import com.maasaathi.app.ui.theme.Sage
import com.maasaathi.app.ui.theme.SageContainer
import com.maasaathi.app.ui.theme.SurfaceContainerLow
import com.maasaathi.app.ui.theme.SurfaceWhite
import com.maasaathi.app.ui.theme.UrgentRed

/**
 * Bloom shared chrome. House rules baked in so screens cannot break them:
 * English-first single labels by default (a secondary line renders only
 * when non-empty and different — Env suppresses it in the default locale),
 * icon+text always, 56dp primary / 48dp minimum targets, floating pill
 * navigation, refined red help pill, varied layered cards, no gradients.
 * Icons are hand-drawn [ImageVector]s: no material-icons dependency.
 */

private fun bloomIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f).apply(block).build()

private val ink = SolidColor(Color.Black)

object MaaIcons {
    /** Calendar — "Today". */
    val Today: ImageVector = bloomIcon("bloom_today") {
        addPath(PathData {
            moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 20f); lineTo(4f, 20f); close()
            moveTo(4f, 10.5f); lineTo(20f, 10.5f)
            moveTo(8f, 3f); lineTo(8f, 7.5f); moveTo(16f, 3f); lineTo(16f, 7.5f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
        addPath(PathData {
            moveTo(12f, 13.2f); arcTo(1.6f, 1.6f, 0f, false, true, 12f, 16.4f)
            arcTo(1.6f, 1.6f, 0f, false, true, 12f, 13.2f); close()
        }, fill = ink)
    }
    /** Open book — "Learn". */
    val Learn: ImageVector = bloomIcon("bloom_learn") {
        addPath(PathData {
            moveTo(12f, 6f)
            curveTo(10f, 4.5f, 7f, 4f, 4f, 4f); lineTo(4f, 19f)
            curveTo(7f, 19f, 10f, 19.5f, 12f, 21f)
            curveTo(14f, 19.5f, 17f, 19f, 20f, 19f); lineTo(20f, 4f)
            curveTo(17f, 4f, 14f, 4.5f, 12f, 6f); close()
            moveTo(12f, 6f); lineTo(12f, 21f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    /** Heart outline — "Care". */
    val Care: ImageVector = bloomIcon("bloom_care") {
        addPath(PathData {
            moveTo(12f, 20.5f)
            curveTo(5f, 15.5f, 3f, 11.5f, 3f, 8.5f)
            curveTo(3f, 5.5f, 5.2f, 3.5f, 8f, 3.5f)
            curveTo(10f, 3.5f, 11.4f, 4.6f, 12f, 6f)
            curveTo(12.6f, 4.6f, 14f, 3.5f, 16f, 3.5f)
            curveTo(18.8f, 3.5f, 21f, 5.5f, 21f, 8.5f)
            curveTo(21f, 11.5f, 19f, 15.5f, 12f, 20.5f); close()
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    /** Checklist — "Prepare". */
    val Prepare: ImageVector = bloomIcon("bloom_prepare") {
        addPath(PathData {
            moveTo(3.5f, 7f); lineTo(5.5f, 9f); lineTo(9f, 5f)
            moveTo(3.5f, 14f); lineTo(5.5f, 16f); lineTo(9f, 12f)
            moveTo(12.5f, 7f); lineTo(20.5f, 7f)
            moveTo(12.5f, 14f); lineTo(20.5f, 14f)
            moveTo(12.5f, 20f); lineTo(17f, 20f)
        }, stroke = ink, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round)
    }
    val Call: ImageVector = bloomIcon("bloom_call") {
        addPath(PathData {
            moveTo(6.6f, 3f); lineTo(9.5f, 3f); lineTo(11f, 8f); lineTo(8.7f, 9.8f)
            curveTo(10f, 12.6f, 11.4f, 14f, 14.2f, 15.3f)
            lineTo(16f, 13f); lineTo(21f, 14.5f); lineTo(21f, 17.4f)
            curveTo(21f, 18.6f, 20f, 19.6f, 18.8f, 19.4f)
            curveTo(10.5f, 18.2f, 5.8f, 13.5f, 4.6f, 5.2f)
            curveTo(4.4f, 4f, 5.4f, 3f, 6.6f, 3f); close()
        }, fill = ink)
    }
    val Listen: ImageVector = bloomIcon("bloom_listen") {
        addPath(PathData {
            moveTo(4f, 9f); lineTo(8f, 9f); lineTo(14f, 4f); lineTo(14f, 20f)
            lineTo(8f, 15f); lineTo(4f, 15f); close()
        }, fill = ink)
        addPath(PathData {
            moveTo(16.5f, 8.5f); curveTo(18.5f, 10.5f, 18.5f, 13.5f, 16.5f, 15.5f)
            moveTo(18.8f, 6f); curveTo(22f, 9.5f, 22f, 14.5f, 18.8f, 18f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    val Check: ImageVector = bloomIcon("bloom_check") {
        addPath(PathData { moveTo(4f, 12.5f); lineTo(9.5f, 18f); lineTo(20f, 6f) },
            stroke = ink, strokeLineWidth = 2.6f, strokeLineCap = StrokeCap.Round)
    }
    val ChevronRight: ImageVector = bloomIcon("bloom_chevron") {
        addPath(PathData { moveTo(9f, 4f); lineTo(17f, 12f); lineTo(9f, 20f) },
            stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round)
    }
    val ArrowBack: ImageVector = bloomIcon("bloom_back") {
        addPath(PathData {
            moveTo(20f, 12f); lineTo(4f, 12f)
            moveTo(10f, 5f); lineTo(3.5f, 12f); lineTo(10f, 19f)
        }, stroke = ink, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round)
    }
    /** Asterisk — urgent help (refined, not an alarm triangle). */
    val Warning: ImageVector = bloomIcon("bloom_help") {
        addPath(PathData {
            moveTo(12f, 3f); lineTo(12f, 21f)
            moveTo(4.2f, 7.5f); lineTo(19.8f, 16.5f)
            moveTo(19.8f, 7.5f); lineTo(4.2f, 16.5f)
        }, stroke = ink, strokeLineWidth = 2.8f, strokeLineCap = StrokeCap.Round)
    }
    val Calendar: ImageVector = Today
    val Lock: ImageVector = bloomIcon("bloom_lock") {
        addPath(PathData {
            moveTo(5f, 11f); lineTo(19f, 11f); lineTo(19f, 21f); lineTo(5f, 21f); close()
            moveTo(8f, 11f); lineTo(8f, 7.5f)
            curveTo(8f, 4.8f, 16f, 4.8f, 16f, 7.5f); lineTo(16f, 11f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    val Settings: ImageVector = bloomIcon("bloom_settings") {
        addPath(PathData {
            moveTo(12f, 8.5f); arcTo(3.5f, 3.5f, 0f, false, true, 12f, 15.5f)
            arcTo(3.5f, 3.5f, 0f, false, true, 12f, 8.5f); close()
            moveTo(12f, 2.5f); lineTo(12f, 5.5f); moveTo(12f, 18.5f); lineTo(12f, 21.5f)
            moveTo(2.5f, 12f); lineTo(5.5f, 12f); moveTo(18.5f, 12f); lineTo(21.5f, 12f)
            moveTo(5.3f, 5.3f); lineTo(7.4f, 7.4f); moveTo(16.6f, 16.6f); lineTo(18.7f, 18.7f)
            moveTo(18.7f, 5.3f); lineTo(16.6f, 7.4f); moveTo(7.4f, 16.6f); lineTo(5.3f, 18.7f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    val Leaf: ImageVector = bloomIcon("bloom_leaf") {
        addPath(PathData {
            moveTo(5f, 19f)
            curveTo(5f, 10f, 10f, 5f, 20f, 4f)
            curveTo(19f, 14f, 14f, 19f, 5f, 19f); close()
            moveTo(5f, 19f); curveTo(9f, 14f, 13f, 10f, 18f, 6f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    val Bookmark: ImageVector = bloomIcon("bloom_bookmark") {
        addPath(PathData {
            moveTo(6f, 3.5f); lineTo(18f, 3.5f); lineTo(18f, 21f)
            lineTo(12f, 16.5f); lineTo(6f, 21f); close()
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
    val Bag: ImageVector = bloomIcon("bloom_bag") {
        addPath(PathData {
            moveTo(5f, 8f); lineTo(19f, 8f); lineTo(20f, 21f); lineTo(4f, 21f); close()
            moveTo(9f, 8f); curveTo(9f, 4f, 15f, 4f, 15f, 8f)
        }, stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round)
    }
}
val BloomIcons = MaaIcons

// ---------------------------------------------------------------- text

/**
 * Primary label with an optional smaller secondary line. The secondary
 * renders only when non-empty and different, so the English default shows
 * a single clean label while a chosen second language can still appear.
 */
@Composable
fun BilingualText(
    primary: String,
    secondary: String = "",
    modifier: Modifier = Modifier,
    primaryColor: Color = MaterialTheme.colorScheme.onSurface,
    secondaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    bold: Boolean = false,
) {
    Column(modifier) {
        Text(
            text = primary, style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = primaryColor,
        )
        if (secondary.isNotEmpty() && secondary != primary) {
            Text(text = secondary, style = MaterialTheme.typography.bodySmall,
                color = secondaryColor)
        }
    }
}

/** Quiet offline reassurance — never styled as an error. */
@Composable
fun OfflineLine(
    modifier: Modifier = Modifier,
    text: String = "Saved on this phone · Works without internet",
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(MaaIcons.Lock, contentDescription = null, tint = Sage,
            modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Bloom wordmark: lotus mark + serif "Bloom". */
@Composable
fun BloomWordmark(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        BloomMark(Modifier.size(30.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            "Bloom", fontFamily = BloomSerifFamily,
            style = MaterialTheme.typography.headlineSmall, color = Rosewood,
        )
    }
}

/** Small status pill — state in words, never colour alone. */
@Composable
fun StatusPill(text: String, modifier: Modifier = Modifier, tone: PillTone = PillTone.Sage) {
    val (bg, fg) = when (tone) {
        PillTone.Sage -> SageContainer to OnSageContainer
        PillTone.Blush -> Blush to OnBlush
        PillTone.Apricot -> Apricot to OnApricot
        PillTone.Neutral -> SurfaceContainerLow to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(modifier, shape = RoundedCornerShape(999.dp), color = bg) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}
enum class PillTone { Sage, Blush, Apricot, Neutral }

/** Tinted circular icon badge used to vary card rhythm. */
@Composable
fun IconBadge(
    icon: ImageVector, modifier: Modifier = Modifier,
    tone: PillTone = PillTone.Blush,
) {
    val (bg, fg) = when (tone) {
        PillTone.Sage -> SageContainer to Sage
        PillTone.Blush -> Blush to Rosewood
        PillTone.Apricot -> Apricot to OnApricot
        PillTone.Neutral -> SurfaceContainerLow to Rosewood
    }
    Box(
        modifier.size(52.dp).semantics { },
        contentAlignment = Alignment.Center,
    ) {
        Surface(shape = CircleShape, color = bg, modifier = Modifier.fillMaxSize()) {}
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(26.dp))
    }
}

/** Layered editorial card. Vary [color]/radius across a screen. */
@Composable
fun BloomCard(
    modifier: Modifier = Modifier,
    color: Color = SurfaceWhite,
    corner: Int = 28,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
            else Modifier),
        shape = RoundedCornerShape(corner.dp),
        color = color,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(contentPadding)) { content() }
    }
}

// ---------------------------------------------------------------- buttons

/** Primary rosewood pill. [textHindi] is the primary (chosen-language) label. */
@Composable
fun MaaPrimaryButton(
    textHindi: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textEnglish: String = "",
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = BloomTargets.primary),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Rosewood, contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.outlineVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(textHindi, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        if (textEnglish.isNotEmpty() && textEnglish != textHindi) {
            Text("  ·  $textEnglish", style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f))
        }
    }
}

/** Secondary sage pill (Stitch "Later" / "Prepare" / "Questions to ask"). */
@Composable
fun MaaSecondaryButton(
    textHindi: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textEnglish: String = "",
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.heightIn(min = BloomTargets.primary),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SageContainer, contentColor = OnSageContainer,
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(textHindi, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        if (textEnglish.isNotEmpty() && textEnglish != textHindi) {
            Text("  ·  $textEnglish", style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Quiet outlined pill for tertiary actions (Save, Listen variants). */
@Composable
fun BloomOutlinedButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Surface(
        modifier = modifier.heightIn(min = BloomTargets.primary)
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(999.dp), color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Rosewood,
                    modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Audio control for essential content: icon + word (+ duration), 56dp.
 * Defaults are English; pass localised labels for other languages.
 */
@Composable
fun ListenButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelHindi: String = "Listen",
    labelEnglish: String = "",
    durationText: String = "",
) {
    val tail = listOf(labelEnglish, durationText)
        .filter { it.isNotEmpty() && it != labelHindi }.joinToString(" · ")
    Surface(
        modifier = modifier.heightIn(min = BloomTargets.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = listOf(labelHindi, tail)
                    .filter { it.isNotEmpty() }.joinToString(", ")
            },
        shape = RoundedCornerShape(999.dp), color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = Rosewood,
    ) {
        Row(
            Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(MaaIcons.Listen, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Text(labelHindi, style = MaterialTheme.typography.labelLarge)
            if (tail.isNotEmpty()) {
                Text("  ·  $tail", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Small speaker for rows. 48dp target, word in the description. */
@Composable
fun RowListenButton(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(BloomTargets.minimum)) {
        Icon(MaaIcons.Listen, contentDescription = contentDescription,
            tint = Rosewood, modifier = Modifier.size(24.dp))
    }
}

/** Circular listen button for headers (Stitch Today / due-date). */
@Composable
fun ListenCircleButton(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        shape = CircleShape, color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = Rosewood,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(MaaIcons.Listen, contentDescription = null, modifier = Modifier.size(26.dp))
        }
    }
}

// ---------------------------------------------------------------- scaffold

enum class MaaDestination(val labelHindi: String, val labelEnglish: String, val icon: ImageVector) {
    Today("आज", "Today", MaaIcons.Today),
    Learn("सीखें", "Learn", MaaIcons.Learn),
    Care("देखभाल", "Care", MaaIcons.Care),
    Prepare("तैयारी", "Prepare", MaaIcons.Prepare),
}

/**
 * Refined red help pill — distinct and reachable, never an alarm banner.
 * English by default; pass [label] for a chosen language.
 */
@Composable
fun GetHelpBar(
    onClick: () -> Unit, modifier: Modifier = Modifier,
    label: String = "Get help now",
) {
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = BloomTargets.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        shape = RoundedCornerShape(999.dp),
        color = UrgentRed, contentColor = Color.White,
    ) {
        Row(
            Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(MaaIcons.Warning, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * App shell: ivory canvas, red help pill above a floating pill navigation
 * (icon + single label; selected destination is a filled rosewood pill).
 * [hindi] switches nav/help labels to Hindi when that language is chosen;
 * the default is English only.
 */
@Composable
fun MaaScaffold(
    selected: MaaDestination,
    onDestinationSelected: (MaaDestination) -> Unit,
    onGetHelp: () -> Unit,
    modifier: Modifier = Modifier,
    showGetHelp: Boolean = true,
    hindi: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier, containerColor = Ivory,
        bottomBar = {
            Column(
                Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (showGetHelp) {
                    GetHelpBar(
                        onClick = onGetHelp,
                        label = if (hindi) "अभी मदद लें" else "Get help now",
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        MaaDestination.entries.forEach { destination ->
                            val isSelected = destination == selected
                            val label = if (hindi) destination.labelHindi
                            else destination.labelEnglish
                            Surface(
                                modifier = Modifier.weight(1f)
                                    .heightIn(min = 60.dp)
                                    .selectable(
                                        selected = isSelected, role = Role.Tab,
                                        onClick = { onDestinationSelected(destination) },
                                    )
                                    .semantics { contentDescription = label },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) Rosewood else Color.Transparent,
                                contentColor = if (isSelected) Color.White
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            ) {
                                Column(
                                    Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Icon(destination.icon, contentDescription = null,
                                        modifier = Modifier.size(24.dp))
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        content = content,
    )
}

// ---------------------------------------------------------------- rows

/**
 * Supporting row as a soft layered card. Vary [tone] across a screen so
 * the feed never reads as equal cards. Whole row is the target (>=64dp).
 */
@Composable
fun SectionRow(
    titleHindi: String,
    modifier: Modifier = Modifier,
    titleEnglish: String = "",
    subtitle: String = "",
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    onListen: (() -> Unit)? = null,
    showDivider: Boolean = true,
    tone: PillTone = PillTone.Neutral,
    cardColor: Color = SurfaceWhite,
) {
    Surface(
        modifier = modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
            else Modifier),
        shape = RoundedCornerShape(24.dp), color = cardColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = BloomTargets.row)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                IconBadge(icon, tone = tone)
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                BilingualText(titleHindi, titleEnglish, bold = true)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (onListen != null) {
                RowListenButton(onListen, contentDescription = "Listen: $titleHindi")
            }
            if (onClick != null) {
                Icon(MaaIcons.ChevronRight, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp))
            }
        }
    }
    if (showDivider) Spacer(Modifier.height(12.dp))
}

/**
 * Checklist row: large checkbox, label, optional speaker, status word.
 * Done is tick + word, never colour alone. Speaker is a separate target.
 */
@Composable
fun ChecklistRow(
    labelHindi: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    labelEnglish: String = "",
    onListen: (() -> Unit)? = null,
    showDivider: Boolean = true,
    doneWord: String = "Done",
    pendingWord: String = "Not yet",
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (checked) SurfaceContainerLow else SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = BloomTargets.row)
                .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
                .semantics {
                    contentDescription =
                        "$labelHindi, ${if (checked) doneWord else pendingWord}"
                }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(BloomTargets.minimum), contentAlignment = Alignment.Center) {
                Checkbox(
                    checked = checked, onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = Sage, uncheckedColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            Column(Modifier.weight(1f)) {
                BilingualText(labelHindi, labelEnglish)
            }
            StatusPill(
                text = if (checked) doneWord else pendingWord,
                tone = if (checked) PillTone.Sage else PillTone.Neutral,
            )
            if (onListen != null) {
                RowListenButton(onListen, contentDescription = "Listen: $labelHindi")
            }
        }
    }
    if (showDivider) Spacer(Modifier.height(10.dp))
}

/**
 * Appointment card (formerly the clinic-token card): blush-tinted layered
 * surface, serif date, quiet place/body lines, actions below.
 */
@Composable
fun ClinicTokenCard(
    titleHindi: String,
    modifier: Modifier = Modifier,
    titleEnglish: String = "",
    dateText: String = "",
    placeText: String = "",
    bodyText: String = "",
    actions: (@Composable () -> Unit)? = null,
) {
    BloomCard(modifier = modifier, color = SurfaceContainerLow, corner = 28) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(MaaIcons.Calendar, tone = PillTone.Apricot)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                BilingualText(titleHindi, titleEnglish, bold = true)
                if (placeText.isNotEmpty()) {
                    Text(placeText, style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (dateText.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(dateText, style = MaterialTheme.typography.headlineSmall)
        }
        if (bodyText.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(bodyText, style = MaterialTheme.typography.bodyLarge)
        }
        if (actions != null) {
            Spacer(Modifier.height(16.dp))
            actions()
        }
    }
}

/**
 * Language choice card (>=64dp): native name large, speaker at the right,
 * selected = rosewood outline + filled check (never colour alone).
 * The English gloss shows only when it differs from the native name.
 */
@Composable
fun LanguageRow(
    nativeName: String,
    englishName: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onListen: (() -> Unit)? = null,
    showDivider: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = BloomTargets.row)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription =
                    "$nativeName${if (selected) ", selected" else ""}"
            },
        shape = RoundedCornerShape(16.dp), color = SurfaceWhite,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) Rosewood else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                Box(
                    Modifier.size(30.dp), contentAlignment = Alignment.Center,
                ) {
                    Surface(shape = CircleShape, color = Rosewood,
                        modifier = Modifier.fillMaxSize()) {}
                    Icon(MaaIcons.Check, contentDescription = null, tint = Color.White,
                        modifier = Modifier.size(18.dp))
                }
            } else {
                Surface(
                    shape = CircleShape, color = Color.Transparent,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(30.dp),
                ) {}
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(nativeName, style = MaterialTheme.typography.titleLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                if (englishName.isNotEmpty() && englishName != nativeName) {
                    Text(englishName, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (onListen != null) {
                RowListenButton(onListen,
                    contentDescription = "Listen: $nativeName")
            }
        }
    }
    if (showDivider) Spacer(Modifier.height(12.dp))
}

/**
 * One-tap call card for Get help. [urgent] is the refined red emergency
 * card; ordinary contacts are white cards with a rosewood/sage Call pill.
 * [callWord] localises the pill; the number shows as text when known.
 */
@Composable
fun CallRow(
    labelHindi: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelEnglish: String = "",
    numberText: String = "",
    urgent: Boolean = false,
    showDivider: Boolean = true,
    callWord: String = "Call",
    sagePill: Boolean = false,
) {
    val sub = listOf(labelEnglish, numberText)
        .filter { it.isNotEmpty() && it != labelHindi }.joinToString(" · ")
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = 76.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = listOf(callWord, labelHindi, sub)
                    .filter { it.isNotEmpty() }.joinToString(", ")
            },
        shape = RoundedCornerShape(24.dp),
        color = if (urgent) UrgentRed else SurfaceWhite,
        border = if (urgent) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = if (urgent) Color.White else MaterialTheme.colorScheme.onSurface,
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (urgent) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    Surface(shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.fillMaxSize()) {}
                    Icon(MaaIcons.Warning, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(24.dp))
                }
            } else {
                IconBadge(MaaIcons.Call, tone = if (sagePill) PillTone.Sage else PillTone.Blush)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(labelHindi, style = MaterialTheme.typography.titleLarge,
                    color = if (urgent) Color.White
                    else MaterialTheme.colorScheme.onSurface)
                if (sub.isNotEmpty()) {
                    Text(sub, style = MaterialTheme.typography.bodyLarge,
                        color = if (urgent) Color.White.copy(alpha = 0.9f)
                        else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = when {
                    urgent -> Color.White
                    sagePill -> SageContainer
                    else -> Rosewood
                },
                contentColor = when {
                    urgent -> UrgentRed
                    sagePill -> OnSageContainer
                    else -> Color.White
                },
            ) {
                Row(
                    Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(MaaIcons.Call, contentDescription = null,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(callWord, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
    if (showDivider) Spacer(Modifier.height(12.dp))
}

/** Calm empty state: Bloom ring, plain words, one optional next action. */
@Composable
fun EmptyState(
    titleHindi: String,
    modifier: Modifier = Modifier,
    titleEnglish: String = "",
    messageHindi: String = "",
    messageEnglish: String = "",
    actionHindi: String = "",
    actionEnglish: String = "",
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BloomRing(currentWeek = 0, size = 120.dp, showWeekLabel = false,
            contentDescription = "")
        Spacer(Modifier.height(20.dp))
        Text(titleHindi, style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center)
        if (titleEnglish.isNotEmpty() && titleEnglish != titleHindi) {
            Text(titleEnglish, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
        if (messageHindi.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(messageHindi, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
        if (messageEnglish.isNotEmpty() && messageEnglish != messageHindi) {
            Text(messageEnglish, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center)
        }
        if (onAction != null && actionHindi.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            MaaPrimaryButton(textHindi = actionHindi, textEnglish = actionEnglish,
                onClick = onAction)
        }
    }
}

/** Back row: arrow + word, 56dp target. */
@Composable
fun BloomBackButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.heightIn(min = BloomTargets.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        shape = RoundedCornerShape(999.dp), color = Color.Transparent,
        contentColor = Rosewood,
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(MaaIcons.ArrowBack, contentDescription = null,
                modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
