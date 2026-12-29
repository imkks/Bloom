package com.maasaathi.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Button
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.theme.BloomElevation
import com.maasaathi.app.ui.theme.BloomRadii
import com.maasaathi.app.ui.theme.BloomSerifFamily
import com.maasaathi.app.ui.theme.BloomSpacing
import com.maasaathi.app.ui.theme.BloomTargets
import com.maasaathi.app.ui.theme.UrgentRed

/**
 * Bloom shared chrome. House rules baked in so screens cannot break them:
 * English-first single labels by default (a secondary line renders only
 * when non-empty and different — Env suppresses it in the default locale),
 * icon+text always, 56dp primary / 48dp minimum targets, floating pill
 * navigation, refined red help pill, quiet chrome with one rich moment
 * per screen, no gradients. All colours read from the Material scheme,
 * so plum-night dark applies everywhere these components are used.
 * Colour semantics: sage = done, gold = current/milestone, blush = baby,
 * rosewood = action/selection, red = urgent. Never cycle by index.
 * Icons live in Icons.kt ([BloomIcons]); [MaaIcons] is the legacy alias.
 */
val MaaIcons = BloomIcons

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
    text: String = "Saved on this phone",
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(BloomIcons.Lock, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(BloomSpacing.xs))
        Text(text, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Bloom wordmark: lotus mark + Playfair "Bloom". */
@Composable
fun BloomWordmark(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        BloomMark(Modifier.size(26.dp), colour = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(BloomSpacing.xs))
        Text(
            "Bloom", fontFamily = BloomSerifFamily,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/**
 * Section header with the Bloom rhythm: callers place it 32dp below the
 * previous block; it owns the 12dp gap to its content. Optional quiet
 * action on the right (48dp target, word always shown).
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String = "",
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (onAction != null && actionLabel.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .bloomClickable(onClick = onAction),
                shape = RoundedCornerShape(BloomRadii.pill),
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Box(
                    Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(BloomSpacing.sectionHeaderGap))
}

/**
 * Small status pill — a real state word, never colour alone and never
 * decoration. Tone meaning: Sage = done, Apricot = current/milestone,
 * Blush = baby, Neutral = everything else.
 */
@Composable
fun StatusPill(text: String, modifier: Modifier = Modifier, tone: PillTone = PillTone.Sage) {
    val scheme = MaterialTheme.colorScheme
    val (bg, fg) = when (tone) {
        PillTone.Sage -> scheme.secondaryContainer to scheme.onSecondaryContainer
        PillTone.Blush -> scheme.primaryContainer to scheme.onPrimaryContainer
        PillTone.Apricot -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        PillTone.Neutral -> scheme.surfaceContainerLow to scheme.onSurfaceVariant
    }
    Surface(modifier, shape = RoundedCornerShape(BloomRadii.pill), color = bg) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}
enum class PillTone { Sage, Blush, Apricot, Neutral }

/**
 * Tinted circular icon badge. Decorative — the row's words carry the
 * meaning. Tone follows the same semantics as [StatusPill]; default
 * Neutral so badges stop shouting on every row.
 */
@Composable
fun IconBadge(
    icon: ImageVector, modifier: Modifier = Modifier,
    tone: PillTone = PillTone.Neutral,
) {
    val scheme = MaterialTheme.colorScheme
    val (bg, fg) = when (tone) {
        PillTone.Sage -> scheme.secondaryContainer to scheme.secondary
        PillTone.Blush -> scheme.primaryContainer to scheme.primary
        PillTone.Apricot -> scheme.tertiaryContainer to scheme.tertiary
        PillTone.Neutral -> scheme.surfaceContainerLow to scheme.onSurfaceVariant
    }
    Box(modifier.size(40.dp), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = bg, modifier = Modifier.fillMaxSize()) {}
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
    }
}

/**
 * Editorial card: flat, hairline border, 28dp radius (32 hero, 24 row).
 * [color] defaults to the scheme's card surface so dark applies; pass a
 * scheme container for a tinted moment, never a raw light hex.
 */
@Composable
fun BloomCard(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    corner: Int = 24,
    contentPadding: PaddingValues = PaddingValues(BloomSpacing.cardPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.bloomClickable(onClick = onClick)
            else Modifier),
        shape = RoundedCornerShape(corner.dp),
        color = if (color == Color.Unspecified) scheme.surfaceContainerLowest else color,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        shadowElevation = BloomElevation.flat,
    ) {
        Column(Modifier.padding(contentPadding)) { content() }
    }
}

/**
 * Grouped surface for settings-style screens: one calm card, a title,
 * then rows separated by hairlines. Keeps long forms from reading as
 * a stack of equal cards.
 */
@Composable
fun BloomGroupCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BloomCard(modifier = modifier, corner = 24) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(BloomSpacing.xs))
        content()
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
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick, enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth().heightIn(min = BloomTargets.primary)
            .bloomPressScale(interactionSource),
        shape = RoundedCornerShape(BloomRadii.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.primary, contentColor = scheme.onPrimary,
            disabledContainerColor = scheme.outlineVariant,
            disabledContentColor = scheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
        }
        // One label, in the chosen language. A bilingual tail joined by
        // a middle dot is template meta, not signposting.
        Text(textHindi, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** Secondary sage-container pill ("Later" / "Prepare" / "Questions"). */
@Composable
fun MaaSecondaryButton(
    textHindi: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textEnglish: String = "",
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick, enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier.heightIn(min = 52.dp)
            .bloomPressScale(interactionSource),
        shape = RoundedCornerShape(BloomRadii.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text(textHindi, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** Quiet outlined pill for tertiary actions (Save, Listen variants). */
@Composable
fun BloomOutlinedButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null, horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.heightIn(min = BloomTargets.minimum)
            .bloomClickable(onClick = onClick),
        shape = RoundedCornerShape(BloomRadii.pill),
        color = scheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        contentColor = scheme.onSurface,
    ) {
        Row(
            Modifier.padding(horizontal = horizontalPadding, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = scheme.primary,
                    modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(BloomSpacing.xs))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Audio control for essential content: icon + word (+ honest duration,
 * computed by the caller from the actual text), 56dp.
 */
@Composable
fun ListenButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelHindi: String = "Listen",
    labelEnglish: String = "",
    durationText: String = "",
) {
    val scheme = MaterialTheme.colorScheme
    val tail = durationText
    Surface(
        modifier = modifier.heightIn(min = 52.dp)
            .bloomClickable(onClick = onClick)
            .semantics {
                contentDescription = listOf(labelHindi, tail)
                    .filter { it.isNotEmpty() }.joinToString(", ")
            },
        shape = RoundedCornerShape(BloomRadii.pill),
        color = scheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        contentColor = scheme.primary,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(BloomIcons.Listen, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text(labelHindi, style = MaterialTheme.typography.labelLarge)
            if (tail.isNotEmpty()) {
                Spacer(Modifier.width(BloomSpacing.xs))
                Text(tail, style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant)
            }
        }
    }
}

/** Small speaker for rows. 48dp target, word in the description. */
@Composable
fun RowListenButton(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(BloomTargets.minimum)) {
        Icon(BloomIcons.Listen, contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
    }
}

/** Circular listen button for headers. */
@Composable
fun ListenCircleButton(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.size(48.dp)
            .bloomClickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        shape = CircleShape, color = scheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        contentColor = scheme.primary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(BloomIcons.Listen, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

// ---------------------------------------------------------------- scaffold

/**
 * Settings door for hub headers: icon plus its word, same place on
 * every tab, so settings is one tap from anywhere instead of Today-only.
 */
@Composable
fun HubSettingsButton(hindi: Boolean, onClick: () -> Unit) {
    val label = if (hindi) "सेटिंग" else "Settings"
    Surface(
        modifier = Modifier.heightIn(min = BloomTargets.minimum)
            .bloomClickable(onClick = onClick),
        shape = RoundedCornerShape(BloomRadii.pill),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Row(
            Modifier.padding(horizontal = BloomSpacing.sm, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(BloomIcons.Settings, contentDescription = null,
                modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(BloomSpacing.xxs))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Tapping the current tab again returns its hub to the top. */
@Composable
fun ReselectScrollEffect(tick: Int, scrollState: ScrollState) {
    val reduced = rememberReducedMotion()
    LaunchedEffect(tick) {
        if (tick > 0) {
            if (reduced) scrollState.scrollTo(0)
            else scrollState.animateScrollTo(0)
        }
    }
}

enum class MaaDestination(val labelHindi: String, val labelEnglish: String, val icon: ImageVector) {
    Today("आज", "Today", BloomIcons.Today),
    Learn("सीखें", "Learn", BloomIcons.Learn),
    Care("देखभाल", "Care", BloomIcons.Care),
    Prepare("तैयारी", "Prepare", BloomIcons.Prepare),
}

/**
 * Bottom bar: the four user jobs plus help, in one thumb row.
 *
 * Today = glance. Learn = find an answer. Care = body and clinic.
 * Prepare = get ready for birth. Help is an action, not a fifth tab,
 * so it sits apart from the tab pill in urgent red with its word on it.
 * One row instead of a stacked help bar over the tabs: help stays one
 * tap from every screen while ~70dp of content comes back.
 * Selected tab is a filled rosewood pill and a bold label, never
 * colour alone. Tapping the current tab again scrolls its hub to top
 * (handled by the shell); on a subpage it returns to that tab's root.
 */
@Composable
fun BloomBottomBar(
    selected: MaaDestination?,
    onDestinationSelected: (MaaDestination) -> Unit,
    onGetHelp: () -> Unit,
    modifier: Modifier = Modifier,
    hindi: Boolean = false,
    showHelpPill: Boolean = true,
    helpLabel: String = if (hindi) "मदद" else "Help",
    helpDescription: String = if (hindi) "अभी मदद लें" else "Get help now",
) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    Row(
        modifier.fillMaxWidth().navigationBarsPadding()
            .padding(horizontal = BloomSpacing.md, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(BloomRadii.pill),
            color = scheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, scheme.outlineVariant),
            shadowElevation = BloomElevation.floating,
        ) {
            Row(
                Modifier.fillMaxWidth().height(60.dp).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MaaDestination.entries.forEach { destination ->
                    val isSelected = destination == selected
                    val label = if (hindi) destination.labelHindi
                    else destination.labelEnglish
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) scheme.primary
                        else Color.Transparent,
                        animationSpec = if (reduced) {
                            androidx.compose.animation.core.tween(0)
                        } else {
                            BloomMotion.spec(BloomMotion.enterMs)
                        },
                        label = "navPill",
                    )
                    Surface(
                        modifier = Modifier.weight(1f)
                            .heightIn(min = 50.dp)
                            .selectable(
                                selected = isSelected, role = Role.Tab,
                                onClick = { onDestinationSelected(destination) },
                            ),
                        shape = RoundedCornerShape(BloomRadii.pill),
                        color = pillColor,
                        contentColor = if (isSelected) scheme.onPrimary
                        else scheme.onSurfaceVariant,
                    ) {
                        Column(
                            Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(destination.icon, contentDescription = null,
                                modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(1.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold
                                else FontWeight.Medium,
                                maxLines = 1, textAlign = TextAlign.Center,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        if (showHelpPill) {
            Surface(
                modifier = Modifier.size(54.dp)
                    .bloomClickable(onClick = onGetHelp)
                    .semantics { contentDescription = helpDescription },
                shape = CircleShape,
                color = UrgentRed, contentColor = Color.White,
                shadowElevation = BloomElevation.floating,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(BloomIcons.Warning, contentDescription = null,
                        modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

/**
 * Hub shell: scheme canvas plus the pure floating 4-tab dock.
 * Hubs own the refined top-right [BloomHeaderHelpPill] so the bottom dock
 * stays airy and symmetric like Stitch Elevated.
 */
@Composable
fun MaaScaffold(
    selected: MaaDestination,
    onDestinationSelected: (MaaDestination) -> Unit,
    onGetHelp: () -> Unit,
    modifier: Modifier = Modifier,
    hindi: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Scaffold(
        modifier = modifier, containerColor = scheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        bottomBar = {
            BloomBottomBar(
                selected = selected,
                onDestinationSelected = onDestinationSelected,
                onGetHelp = onGetHelp,
                hindi = hindi,
                showHelpPill = false,
            )
        },
        content = content,
    )
}

// ---------------------------------------------------------------- rows

/**
 * Supporting row as a soft layered card (24dp radius). Whole row is the
 * target (>=64dp). Tone is semantic — pass Sage only for done, Apricot
 * only for current/milestone; default Neutral.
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
    cardColor: Color = Color.Unspecified,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.bloomClickable(onClick = onClick)
            else Modifier),
        shape = RoundedCornerShape(BloomRadii.row),
        color = if (cardColor == Color.Unspecified) {
            scheme.surfaceContainerLowest
        } else cardColor,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        shadowElevation = BloomElevation.flat,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = BloomTargets.row)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                IconBadge(icon, tone = tone)
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f)) {
                BilingualText(titleHindi, titleEnglish, bold = true)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant)
                }
            }
            if (onListen != null) {
                RowListenButton(onListen, contentDescription = "Listen: $titleHindi")
            }
            if (onClick != null) {
                Icon(BloomIcons.ChevronRight, contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp))
            }
        }
    }
    if (showDivider) Spacer(Modifier.height(BloomSpacing.siblingGap))
}

/**
 * Quiet list row — no card, no badge, hairline divider. For the calm
 * tail of a screen below its one rich moment (Today below the hero),
 * so supporting links stop reading as equal cards.
 */
@Composable
fun QuietRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                .then(if (onClick != null) Modifier.bloomClickable(onClick = onClick)
                else Modifier)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = scheme.primary,
                    modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant)
                }
            }
            if (onClick != null) {
                Icon(BloomIcons.ChevronRight, contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp))
            }
        }
        if (showDivider) HorizontalDivider(color = scheme.outlineVariant)
    }
}

/**
 * Checklist row: large checkbox, label, optional speaker, status word.
 * Done is tick + word, never colour alone. One merged semantics node
 * (the checkbox itself is not separately focusable); a light haptic
 * tick lands when an item is completed.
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
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val reduced = rememberReducedMotion()
    val containerColor by animateColorAsState(
        targetValue = if (checked) scheme.surfaceContainerLow
        else scheme.surfaceContainerLowest,
        animationSpec = if (reduced) {
            androidx.compose.animation.core.tween(0)
        } else {
            BloomMotion.spec(BloomMotion.feedbackMs)
        },
        label = "checklistRow",
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BloomRadii.row),
        color = containerColor,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        shadowElevation = BloomElevation.flat,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = BloomTargets.row)
                .bloomClickable(role = Role.Checkbox) {
                    if (!checked) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onCheckedChange(!checked)
                }
                .semantics(mergeDescendants = true) {
                    contentDescription =
                        "$labelHindi, ${if (checked) doneWord else pendingWord}"
                }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(BloomTargets.minimum), contentAlignment = Alignment.Center) {
                Checkbox(
                    checked = checked, onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = scheme.secondary,
                        uncheckedColor = scheme.outline,
                        checkmarkColor = scheme.onSecondary,
                    ),
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.width(BloomSpacing.xxs))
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
    if (showDivider) Spacer(Modifier.height(BloomSpacing.siblingGap))
}

/**
 * Appointment card: layered surface, serif date, quiet place/body
 * lines, actions below. Calendar badge is apricot because an
 * appointment is a milestone, not decoration.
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
    val scheme = MaterialTheme.colorScheme
    BloomCard(modifier = modifier, color = scheme.surfaceContainerLow, corner = 28) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(BloomIcons.Calendar, tone = PillTone.Apricot)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                BilingualText(titleHindi, titleEnglish, bold = true)
                if (placeText.isNotEmpty()) {
                    Text(placeText, style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurfaceVariant)
                }
            }
        }
        if (dateText.isNotEmpty()) {
            Spacer(Modifier.height(BloomSpacing.sm))
            Text(dateText, style = MaterialTheme.typography.headlineSmall)
        }
        if (bodyText.isNotEmpty()) {
            Spacer(Modifier.height(BloomSpacing.xs))
            Text(bodyText, style = MaterialTheme.typography.bodyLarge)
        }
        if (actions != null) {
            Spacer(Modifier.height(BloomSpacing.md))
            actions()
        }
    }
}

/**
 * Language choice card (>=64dp): native name large, speaker at the right,
 * selected = rosewood outline + filled check (never colour alone).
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
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = BloomTargets.row)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription =
                    "$nativeName${if (selected) ", selected" else ""}"
            },
        shape = RoundedCornerShape(BloomRadii.inner),
        color = scheme.surfaceContainerLowest,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) scheme.primary else scheme.outlineVariant,
        ),
        shadowElevation = BloomElevation.flat,
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                    Surface(shape = CircleShape, color = scheme.primary,
                        modifier = Modifier.fillMaxSize()) {}
                    Icon(BloomIcons.Check, contentDescription = null,
                        tint = scheme.onPrimary, modifier = Modifier.size(18.dp))
                }
            } else {
                Surface(
                    shape = CircleShape, color = Color.Transparent,
                    border = BorderStroke(1.5.dp, scheme.outline),
                    modifier = Modifier.size(30.dp),
                ) {}
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(nativeName, style = MaterialTheme.typography.titleLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                if (englishName.isNotEmpty() && englishName != nativeName) {
                    Text(englishName, style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant)
                }
            }
            if (onListen != null) {
                RowListenButton(onListen,
                    contentDescription = "Listen: $nativeName")
            }
        }
    }
    if (showDivider) Spacer(Modifier.height(BloomSpacing.siblingGap))
}

/**
 * One-tap call card for Get help. [urgent] is the refined red emergency
 * card; ordinary contacts are scheme cards with a rosewood/sage Call
 * pill. The number shows as text when known.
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
    val scheme = MaterialTheme.colorScheme
    val sub = listOf(labelEnglish, numberText)
        .filter { it.isNotEmpty() && it != labelHindi }.joinToString(", ")
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = 76.dp)
            .bloomClickable(onClick = onClick)
            .semantics {
                contentDescription = listOf(callWord, labelHindi, sub)
                    .filter { it.isNotEmpty() }.joinToString(", ")
            },
        shape = RoundedCornerShape(BloomRadii.row),
        color = if (urgent) UrgentRed else scheme.surfaceContainerLowest,
        border = if (urgent) null
        else BorderStroke(1.dp, scheme.outlineVariant),
        contentColor = if (urgent) Color.White else scheme.onSurface,
        shadowElevation = BloomElevation.flat,
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (urgent) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Surface(shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.fillMaxSize()) {}
                    Icon(BloomIcons.Warning, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(24.dp))
                }
            } else {
                IconBadge(BloomIcons.Call,
                    tone = if (sagePill) PillTone.Sage else PillTone.Blush)
            }
            Spacer(Modifier.width(12.dp))
            Text(labelHindi, style = MaterialTheme.typography.titleLarge,
                color = if (urgent) Color.White else scheme.onSurface,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(BloomRadii.pill),
                color = when {
                    urgent -> Color.White
                    sagePill -> scheme.secondaryContainer
                    else -> scheme.primary
                },
                contentColor = when {
                    urgent -> UrgentRed
                    sagePill -> scheme.onSecondaryContainer
                    else -> scheme.onPrimary
                },
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(BloomIcons.Call, contentDescription = null,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(BloomSpacing.xs))
                    Text(callWord, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        if (sub.isNotEmpty()) {
            Text(sub, style = MaterialTheme.typography.bodyMedium,
                color = if (urgent) Color.White.copy(alpha = 0.9f)
                else scheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 56.dp, top = 2.dp))
        }
        }
    }
    if (showDivider) Spacer(Modifier.height(BloomSpacing.siblingGap))
}

/**
 * Calm empty state: Bloom ring (or a context [icon] at 72dp), plain
 * words, one optional next action. Use wherever data can be empty —
 * search with no results, no records yet, an unpacked bag.
 */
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
    icon: ImageVector? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Surface(shape = CircleShape, color = scheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxSize()) {}
                Icon(icon, contentDescription = null, tint = scheme.primary,
                    modifier = Modifier.size(36.dp))
            }
        } else {
            BloomRing(currentWeek = 0, size = 88.dp, showWeekLabel = false,
                contentDescription = "")
        }
        Spacer(Modifier.height(BloomSpacing.sm))
        Text(titleHindi, style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center)
        if (titleEnglish.isNotEmpty() && titleEnglish != titleHindi) {
            Text(titleEnglish, style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (messageHindi.isNotEmpty()) {
            Spacer(Modifier.height(BloomSpacing.sm))
            Text(messageHindi, style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (messageEnglish.isNotEmpty() && messageEnglish != messageHindi) {
            Text(messageEnglish, style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (onAction != null && actionHindi.isNotEmpty()) {
            Spacer(Modifier.height(BloomSpacing.md))
            MaaPrimaryButton(textHindi = actionHindi, textEnglish = actionEnglish,
                onClick = onAction)
        }
    }
}

/** Back row: arrow + word, 56dp target. The one shared back affordance. */
@Composable
fun BloomBackButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.heightIn(min = BloomTargets.minimum)
            .bloomClickable(onClick = onClick),
        shape = RoundedCornerShape(BloomRadii.pill), color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Row(
            Modifier.padding(horizontal = BloomSpacing.xs, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(BloomIcons.ArrowBack, contentDescription = null,
                modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(BloomSpacing.xs))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Bespoke soft pill chip replacing boxy Material FilterChip on hubs.
 * Preserves >=48dp minimum touch target, crisp selection contrast, and
 * reduced-motion-safe press feedback.
 */
@Composable
fun BloomPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    usePrimaryFill: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val bg = when {
        selected && usePrimaryFill -> scheme.primary
        selected -> scheme.primaryContainer
        else -> scheme.surfaceContainerLowest
    }
    val fg = when {
        selected && usePrimaryFill -> scheme.onPrimary
        selected -> scheme.onPrimaryContainer
        else -> scheme.onSurface
    }
    val borderColor = if (selected && usePrimaryFill) scheme.primary else scheme.outlineVariant
    Surface(
        modifier = modifier
            .heightIn(min = 40.dp)
            .bloomClickable(role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(BloomRadii.pill),
        color = bg,
        contentColor = fg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

/**
 * Editorial card with a refined 4dp rounded vertical accent bar inside
 * its left edge (Stitch Elevated "Next Visit" motif). Optional [footer]
 * renders as a separate aligned slot inside the card (ideal for sibling
 * action links like "Prepare questions →").
 */
@Composable
fun BloomAccentCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    corner: Int = 24,
    onClick: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner.dp),
        color = if (color == Color.Unspecified) scheme.surfaceContainerLowest else color,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        shadowElevation = BloomElevation.flat,
    ) {
        Column(Modifier.fillMaxWidth().padding(BloomSpacing.cardPadding)) {
            Row(
                Modifier.fillMaxWidth()
                    .then(if (onClick != null) Modifier.bloomClickable(onClick = onClick) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.width(3.5.dp).height(48.dp),
                    shape = RoundedCornerShape(BloomRadii.pill),
                    color = accentColor,
                ) {}
                Spacer(Modifier.width(BloomSpacing.sm))
                Column(Modifier.weight(1f)) { content() }
            }
            if (footer != null) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.7f))
                Spacer(Modifier.height(8.dp))
                footer()
            }
        }
    }
}

/**
 * Tactile 28dp circular completion toggle inside a 48dp touch target.
 * Sage fill + crisp check when completed, open hairline circle otherwise,
 * with light haptic confirmation on completion.
 */
@Composable
fun BloomCheckCircle(
    checked: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .size(BloomTargets.minimum)
            .bloomClickable(role = Role.Checkbox) {
                if (!checked) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle()
            }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(28.dp),
            shape = CircleShape,
            color = if (checked) scheme.secondary else Color.Transparent,
            border = if (checked) null else BorderStroke(1.5.dp, scheme.outline),
        ) {
            if (checked) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        BloomIcons.Check,
                        contentDescription = null,
                        tint = scheme.onSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * Circular quiet icon button (42dp visual, 48dp touch area) for elevated headers.
 */
@Composable
fun BloomCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier.size(44.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .size(40.dp)
                .bloomClickable(onClick = onClick)
                .semantics { this.contentDescription = contentDescription },
            shape = CircleShape,
            color = scheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, scheme.outlineVariant),
            contentColor = if (tint == Color.Unspecified) scheme.primary else tint,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * Stitch Elevated top-right urgent Help pill.
 * Soft blush-rose on light ivory so the chrome stays calm; unmistakable solid
 * urgent red with white ink in Plum-night dark mode for 2 a.m. visibility.
 */
@Composable
fun BloomHeaderHelpPill(
    hindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.25f
    val bg = if (isDark) UrgentRed else scheme.errorContainer
    val fg = if (isDark) Color.White else scheme.error
    val border = if (isDark) UrgentRed else scheme.error.copy(alpha = 0.24f)
    val label = if (hindi) "मदद" else "Help"
    Surface(
        modifier = modifier
            .heightIn(min = 40.dp)
            .bloomClickable(onClick = onClick)
            .semantics {
                contentDescription = if (hindi) "अभी मदद लें" else "Get help now"
            },
        shape = RoundedCornerShape(BloomRadii.pill),
        color = bg,
        contentColor = fg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(BloomIcons.Warning, contentDescription = null, modifier = Modifier.size(15.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact monogram / menu avatar button on hub headers to open the
 * quick-studio drawer sheet (Theme, Text size, Studio shortcuts, Settings).
 */
@Composable
fun BloomMenuAvatarButton(
    name: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString()
    Surface(
        modifier = modifier
            .size(40.dp)
            .bloomClickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        shape = CircleShape,
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        contentColor = scheme.primary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (initial != null) {
                Text(
                    initial,
                    fontFamily = BloomSerifFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                )
            } else {
                BloomMark(Modifier.size(18.dp), colour = scheme.primary)
            }
        }
    }
}
