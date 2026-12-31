package com.maasaathi.app.ui.theme

import android.app.Activity
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.maasaathi.app.ui.components.LocalReducedMotion

/** Appearance choice stored in the profile: follow system, or pin one. */
enum class BloomThemeMode(val storageValue: String) {
    System("system"), Light("light"), Dark("dark");

    companion object {
        fun fromStorage(value: String): BloomThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: System
    }
}

/**
 * Bloom theme: ivory by day, plum-night after dark (system by default,
 * Settings can pin light/dark — night use is core for a pregnancy app).
 * [reducedMotion] comes from the profile and gates every animation in
 * ui/components/Motion.kt through [LocalReducedMotion].
 */
@Composable
fun BloomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BloomDarkColorScheme else BloomLightColorScheme
    // The system "Remove animations" setting (animator duration scale 0)
    // counts too, not only the in-app toggle.
    val context = LocalContext.current
    val systemReducedMotion = Settings.Global.getFloat(
        context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
    ) == 0f
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    CompositionLocalProvider(LocalReducedMotion provides (reducedMotion || systemReducedMotion)) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BloomTypography,
            shapes = BloomShapes,
            content = content,
        )
    }
}

/** Legacy name kept for older call sites. */
@Composable
fun MaaSaathiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) = BloomTheme(darkTheme = darkTheme, reducedMotion = reducedMotion, content = content)
