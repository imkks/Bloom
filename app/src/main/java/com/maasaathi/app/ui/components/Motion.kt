package com.maasaathi.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role

/**
 * Bloom motion language — one easing, three durations, no loops, no
 * bounce, no parallax. Motion only explains a change: a route arriving,
 * a press landing, petals opening to the current week, a check done.
 *
 * Every helper here honours [LocalReducedMotion], provided by
 * BloomTheme from the profile preference, so the Settings
 * "Reduce motion" toggle is real: reduced = instant final state.
 */
object BloomMotion {
    /** Emphasized decelerate — the single Bloom easing. */
    val easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    const val feedbackMs = 150
    const val enterMs = 250
    const val heroMs = 400

    fun <T> spec(durationMs: Int = enterMs) =
        tween<T>(durationMillis = durationMs, easing = easing)
}

/** True when the user asked for calmer animation (profile preference). */
val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun rememberReducedMotion(): Boolean = LocalReducedMotion.current

/**
 * Press feedback for custom clickable surfaces: a 0.98 scale settle
 * plus the platform ripple. Under reduced motion the scale is skipped
 * (ripple stays — it is state feedback, not decoration).
 */
@Composable
fun Modifier.bloomPressScale(
    interactionSource: MutableInteractionSource,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) 0.98f else 1f,
        animationSpec = BloomMotion.spec(BloomMotion.feedbackMs),
        label = "bloomPressScale",
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * The one clickable for custom rows/cards/pills: press scale + ripple +
 * role. Feature code should use this instead of bare Modifier.clickable
 * so every custom surface answers a touch the same way.
 */
@Composable
fun Modifier.bloomClickable(
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val indication: Indication? = LocalIndication.current
    return this
        .bloomPressScale(interactionSource)
        .clickable(
            interactionSource = interactionSource,
            indication = indication,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}

/**
 * One soft entrance: fade + 8dp rise, once, on first composition.
 * Reduced motion renders the final state immediately.
 */
@Composable
fun Modifier.bloomEnter(): Modifier {
    val reduced = rememberReducedMotion()
    var entered by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) { entered = true }
    val progress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = BloomMotion.spec(BloomMotion.enterMs),
        label = "bloomEnter",
    )
    val p = if (reduced) 1f else progress
    return this.graphicsLayer {
        alpha = p
        translationY = (1f - p) * 8f * density
    }
}

/**
 * Route transition for the app shell: crossfade + 8dp rise (250ms).
 * Tab switches pass [rise] = false for a plain fade. Back navigation
 * reverses the rise. Reduced motion = instant swap.
 */
@Composable
fun <T> BloomRouteTransition(
    targetState: T,
    rise: Boolean = true,
    reverse: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val reduced = rememberReducedMotion()
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            if (reduced) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else if (rise) {
                val dir = if (reverse) -1 else 1
                (fadeIn(BloomMotion.spec(BloomMotion.enterMs)) +
                    slideInVertically(BloomMotion.spec(BloomMotion.enterMs)) {
                        dir * it / 24
                    }) togetherWith
                    (fadeOut(BloomMotion.spec(BloomMotion.feedbackMs)) +
                        slideOutVertically(BloomMotion.spec(BloomMotion.enterMs)) {
                            -dir * it / 24
                        })
            } else {
                fadeIn(BloomMotion.spec(BloomMotion.enterMs)) togetherWith
                    fadeOut(BloomMotion.spec(BloomMotion.feedbackMs))
            }
        },
        label = "bloomRoute",
    ) { state -> content(state) }
}
