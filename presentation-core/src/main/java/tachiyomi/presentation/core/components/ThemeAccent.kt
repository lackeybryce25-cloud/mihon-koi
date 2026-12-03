package tachiyomi.presentation.core.components

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** An outline, and optionally a glow, that a theme puts around its cards and buttons. */
data class ThemeAccent(
    val color: Color,
    val width: Dp,
    val glow: Color? = null,
)

/** The accent of the current theme, or null for the usual plain look. */
val LocalThemeAccent = staticCompositionLocalOf<ThemeAccent?> { null }

private val GlowElevation = 10.dp

/** Draws the theme's accent around a component of [shape], and does nothing when the theme has none. */
@Composable
fun Modifier.themeAccent(shape: Shape): Modifier {
    val accent = LocalThemeAccent.current ?: return this
    val glow = accent.glow
    val withGlow = if (glow != null) {
        shadow(GlowElevation, shape, ambientColor = glow, spotColor = glow)
    } else {
        this
    }
    return withGlow.border(accent.width, accent.color, shape)
}
