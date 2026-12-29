package com.maasaathi.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.maasaathi.app.ui.theme.BloomDarkColorScheme
import com.maasaathi.app.ui.theme.BloomLightColorScheme
import com.maasaathi.app.ui.theme.BloomSpacing
import com.maasaathi.app.ui.theme.BloomThemeMode
import com.maasaathi.app.ui.theme.BloomTypography
import androidx.compose.ui.unit.sp
import com.maasaathi.app.ui.theme.snapToGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Design-token sanity: both schemes keep AA text contrast, spacing
 * tokens sit on the 4dp grid, theme-mode storage round-trips.
 */
class DesignTokensTest {

    private fun luminance(c: Color): Double {
        fun channel(v: Float): Double {
            val x = v.toDouble()
            return if (x <= 0.03928) x / 12.92
            else ((x + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) +
            0.0722 * channel(c.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val (hi, lo) = max(luminance(a), luminance(b)) to
            min(luminance(a), luminance(b))
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test
    fun lightSchemeTextPairsMeetAA() {
        val s = BloomLightColorScheme
        val pairs = listOf(
            s.onBackground to s.background,
            s.onSurface to s.surface,
            s.onSurfaceVariant to s.background,
            s.onSurfaceVariant to s.surfaceContainerHigh,
            s.onSurface to s.surfaceContainerLowest,
            s.primary to s.background,
            s.onPrimary to s.primary,
            s.onPrimaryContainer to s.primaryContainer,
            s.secondary to s.background,
            s.onSecondary to s.secondary,
            s.onSecondaryContainer to s.secondaryContainer,
            s.tertiary to s.background,
            s.onTertiary to s.tertiary,
            s.onTertiaryContainer to s.tertiaryContainer,
            s.error to s.background,
            s.onError to s.error,
            s.onErrorContainer to s.errorContainer,
        )
        pairs.forEach { (fg, bg) ->
            assertTrue("contrast ${contrast(fg, bg)} < 4.5", contrast(fg, bg) >= 4.5)
        }
        // Interactive borders clear the 3:1 non-text floor.
        assertTrue(contrast(s.outline, s.background) >= 3.0)
    }

    @Test
    fun warmIvoryPlumPaletteLocked() {
        // Approved 2026-12-29: assets blend into warm ivory, plum primary.
        val s = BloomLightColorScheme
        assertEquals(Color(0xFFFBF6EF), s.background)
        assertEquals(Color(0xFF7C3A5E), s.primary)
        assertEquals(Color(0xFF4A2440), s.onBackground)
        assertEquals(Color(0xFFE9DCC8), s.surfaceContainerHigh)
    }

    @Test
    fun darkSchemeTextPairsMeetAA() {
        val s = BloomDarkColorScheme
        val pairs = listOf(
            s.onBackground to s.background,
            s.onSurface to s.surface,
            s.onSurface to s.surfaceContainer,
            s.onSurfaceVariant to s.background,
            s.onSurfaceVariant to s.surfaceContainerLowest,
            s.primary to s.background,
            s.onPrimary to s.primary,
            s.onPrimaryContainer to s.primaryContainer,
            s.secondary to s.background,
            s.onSecondary to s.secondary,
            s.onSecondaryContainer to s.secondaryContainer,
            s.tertiary to s.background,
            s.onTertiary to s.tertiary,
            s.onTertiaryContainer to s.tertiaryContainer,
            s.error to s.background,
            s.onError to s.error,
            s.onErrorContainer to s.errorContainer,
        )
        pairs.forEach { (fg, bg) ->
            assertTrue("contrast ${contrast(fg, bg)} < 4.5", contrast(fg, bg) >= 4.5)
        }
        assertTrue(contrast(s.outline, s.background) >= 3.0)
    }

    @Test
    fun spacingTokensOnFourDpGrid() {
        val tokens = listOf(
            BloomSpacing.xxs, BloomSpacing.xs, BloomSpacing.sm,
            BloomSpacing.md, BloomSpacing.lg, BloomSpacing.xl,
            BloomSpacing.xxl, BloomSpacing.xxxl, BloomSpacing.gutter,
            BloomSpacing.sectionTop, BloomSpacing.sectionHeaderGap,
            BloomSpacing.siblingGap, BloomSpacing.cardPadding,
            BloomSpacing.blockGap,
        )
        tokens.forEach { assertEquals(0f, it.value % 4f, 0.001f) }
        // The one deliberate off-grid token: editorial screen margin.
        assertEquals(20.dp, BloomSpacing.screenMargin)
        assertEquals(8.dp, snapToGrid(6.dp))
        assertEquals(12.dp, snapToGrid(10.dp))
        assertEquals(16.dp, snapToGrid(14.dp))
        assertEquals(20.dp, snapToGrid(18.dp))
    }

    @Test
    fun themeModeStorageRoundTrips() {
        BloomThemeMode.entries.forEach { mode ->
            assertEquals(mode, BloomThemeMode.fromStorage(mode.storageValue))
        }
        assertEquals(BloomThemeMode.System, BloomThemeMode.fromStorage("bogus"))
        assertEquals(BloomThemeMode.System, BloomThemeMode.fromStorage(""))
    }

    @Test
    fun typeScaleIsRefinedLadder() {
        // Loop R5/R7: no three styles tied at one size; body readable.
        assertEquals(16.sp, BloomTypography.bodyLarge.fontSize)
        assertEquals(15.sp, BloomTypography.bodyMedium.fontSize)
        assertEquals(15.sp, BloomTypography.labelLarge.fontSize)
        assertEquals(18.sp, BloomTypography.titleLarge.fontSize)
        assertTrue(BloomTypography.displayMedium.fontSize <= 32.sp)
        assertTrue(BloomTypography.labelMedium.fontSize < BloomTypography.labelLarge.fontSize)
    }
}
