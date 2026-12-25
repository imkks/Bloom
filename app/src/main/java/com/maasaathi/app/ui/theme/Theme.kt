package com.maasaathi.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme

/** Bloom theme. Light-only by design (see Color.kt). */
@Composable
fun BloomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BloomLightColorScheme,
        typography = BloomTypography,
        shapes = BloomShapes,
        content = content,
    )
}

/** Legacy name kept for MainActivity. */
@Composable
fun MaaSaathiTheme(content: @Composable () -> Unit) = BloomTheme(content)
