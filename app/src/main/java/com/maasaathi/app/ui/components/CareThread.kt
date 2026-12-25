package com.maasaathi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.theme.Blush
import com.maasaathi.app.ui.theme.OnBlush
import com.maasaathi.app.ui.theme.OnSageContainer
import com.maasaathi.app.ui.theme.OutlineVariant
import com.maasaathi.app.ui.theme.Rosewood
import com.maasaathi.app.ui.theme.Sage
import com.maasaathi.app.ui.theme.SageContainer
import com.maasaathi.app.ui.theme.SurfaceContainerLow

/**
 * Bloom timelines (formerly the V1 "care thread"). State is never colour
 * alone: done = sage circle + tick + word, next = rosewood bloom + word,
 * upcoming = open circle + word. Callers pass already-localised labels;
 * [labelEnglish] is a secondary line and is suppressed when empty or a
 * duplicate of the primary.
 */
enum class KnotState { Done, Current, Upcoming }

data class CareThreadStep(
    val labelHindi: String,
    val labelEnglish: String = "",
    val state: KnotState,
    val detail: String = "",
)

/** Step dashes for onboarding (Stitch 02): filled rosewood up to current. */
@Composable
fun HorizontalCareThread(
    steps: List<CareThreadStep>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    doneWord: String = "Done",
    nextWord: String = "Next",
    upcomingWord: String = "Upcoming",
) {
    if (steps.isEmpty()) return
    fun word(s: KnotState) = when (s) {
        KnotState.Done -> doneWord; KnotState.Current -> nextWord
        KnotState.Upcoming -> upcomingWord
    }
    val description = contentDescription ?: steps.joinToString(", ") {
        "${it.labelHindi} ${word(it.state)}"
    }
    Column(modifier.clearAndSetSemantics { this.contentDescription = description }) {
        BloomMark(Modifier.size(28.dp).align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            steps.forEach { step ->
                Box(
                    Modifier.width(34.dp).height(6.dp)
                        .background(
                            color = if (step.state == KnotState.Upcoming)
                                OutlineVariant else Rosewood,
                            shape = RoundedCornerShape(999.dp),
                        )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth()) {
            steps.forEach { step ->
                Column(
                    Modifier.weight(1f).padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        step.labelHindi,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (step.state == KnotState.Current)
                            FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (step.labelEnglish.isNotEmpty() &&
                        step.labelEnglish != step.labelHindi
                    ) {
                        Text(
                            step.labelEnglish,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStateMark(centre: Offset, radius: Float, state: KnotState) {
    when (state) {
        KnotState.Done -> {
            drawCircle(color = SageContainer, radius = radius, center = centre)
            val tick = Path().apply {
                moveTo(centre.x - radius * 0.42f, centre.y)
                lineTo(centre.x - radius * 0.12f, centre.y + radius * 0.36f)
                lineTo(centre.x + radius * 0.46f, centre.y - radius * 0.38f)
            }
            drawPath(tick, color = Sage, style = Stroke(radius * 0.24f, cap = StrokeCap.Round))
        }
        KnotState.Current -> {
            drawCircle(color = Rosewood, radius = radius, center = centre)
            // Tiny lotus: three petal arcs in ivory.
            for (dx in listOf(-0.34f, 0f, 0.34f)) {
                drawCircle(
                    color = Color(0xFFFBF6EF), radius = radius * 0.20f,
                    center = Offset(centre.x + dx * radius, centre.y - radius * 0.08f),
                )
            }
            drawLine(
                color = Color(0xFFFBF6EF),
                start = Offset(centre.x - radius * 0.42f, centre.y + radius * 0.34f),
                end = Offset(centre.x + radius * 0.42f, centre.y + radius * 0.34f),
                strokeWidth = radius * 0.16f, cap = StrokeCap.Round,
            )
        }
        KnotState.Upcoming -> {
            drawCircle(
                color = OutlineVariant, radius = radius * 0.82f, center = centre,
                style = Stroke(width = radius * 0.16f),
            )
            drawCircle(color = Sage, radius = radius * 0.16f, center = centre)
        }
    }
}

/** Vertical appointment timeline (Stitch 05). Current step is emphasised. */
@Composable
fun VerticalCareThread(
    steps: List<CareThreadStep>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    doneWord: String = "Done",
    nextWord: String = "Next",
    upcomingWord: String = "Upcoming",
) {
    if (steps.isEmpty()) return
    fun word(s: KnotState) = when (s) {
        KnotState.Done -> doneWord; KnotState.Current -> nextWord
        KnotState.Upcoming -> upcomingWord
    }
    val description = contentDescription ?: steps.joinToString(", ") {
        "${it.labelHindi} ${word(it.state)}"
    }
    Column(modifier.clearAndSetSemantics { this.contentDescription = description }) {
        steps.forEachIndexed { index, step ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 60.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.width(40.dp).height(60.dp)) {
                    val cx = size.width / 2f; val cy = size.height / 2f
                    val top = if (index == 0) cy else 0f
                    val bottom = if (index == steps.lastIndex) cy else size.height
                    drawLine(
                        color = OutlineVariant, start = Offset(cx, top),
                        end = Offset(cx, bottom), strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawStateMark(Offset(cx, cy), 14.dp.toPx(), step.state)
                }
                val rowModifier = Modifier.weight(1f).padding(vertical = 4.dp)
                if (step.state == KnotState.Current) {
                    Surface(
                        modifier = rowModifier,
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFFDF9),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Rosewood),
                    ) { TimelineStepText(step, word(step.state), Modifier.padding(14.dp)) }
                } else {
                    TimelineStepText(step, word(step.state), rowModifier.padding(start = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun TimelineStepText(step: CareThreadStep, stateWord: String, modifier: Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                step.labelHindi, style = MaterialTheme.typography.titleMedium,
                color = if (step.state == KnotState.Current) Rosewood
                else MaterialTheme.colorScheme.onSurface,
            )
            val sub = listOf(step.detail, step.labelEnglish)
                .filter { it.isNotEmpty() && it != step.labelHindi }
                .joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(
                    sub, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        val (bg, fg) = when (step.state) {
            KnotState.Done -> SageContainer to OnSageContainer
            KnotState.Current -> Blush to OnBlush
            KnotState.Upcoming -> SurfaceContainerLow to
                MaterialTheme.colorScheme.onSurfaceVariant
        }
        Surface(shape = RoundedCornerShape(999.dp), color = bg) {
            Text(
                stateWord, style = MaterialTheme.typography.labelMedium, color = fg,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

/** Legacy progress entry point — now the Bloom ring. */
@Composable
fun CareThreadProgress(
    currentWeek: Int,
    totalWeeks: Int = 40,
    modifier: Modifier = Modifier,
    contentDescription: String = "Week $currentWeek of $totalWeeks",
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        BloomRing(
            currentWeek = currentWeek, totalWeeks = totalWeeks,
            size = 150.dp, contentDescription = contentDescription,
        )
    }
}

/** Small lotus bead marking a selected row. Decorative. */
@Composable
fun CareThreadBead(modifier: Modifier = Modifier) {
    Canvas(modifier.size(26.dp).clearAndSetSemantics { }) {
        drawStateMark(center, size.minDimension / 2f, KnotState.Current)
    }
}

/** Bloom lotus mark — wordmark companion and launcher motif. Decorative. */
@Composable
fun BloomMark(modifier: Modifier = Modifier, colour: Color = Rosewood) {
    Canvas(modifier.size(28.dp).clearAndSetSemantics { }) {
        val cx = size.width / 2f; val cy = size.height * 0.62f
        val r = size.minDimension * 0.30f
        // Centre petal + two side petals, open at the base.
        for ((dx, dy, rad) in listOf(
            Triple(0f, -0.34f, 1f), Triple(-0.52f, -0.05f, 0.8f),
            Triple(0.52f, -0.05f, 0.8f),
        )) {
            drawCircle(
                color = colour, radius = r * rad,
                center = Offset(cx + dx * size.width * 0.5f, cy + dy * size.height),
                style = Stroke(width = size.minDimension * 0.09f),
            )
        }
        drawArc(
            color = colour, startAngle = 15f, sweepAngle = 150f, useCenter = false,
            topLeft = Offset(cx - r * 1.5f, cy - r * 0.4f),
            size = androidx.compose.ui.geometry.Size(r * 3f, r * 2f),
            style = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round),
        )
    }
}
