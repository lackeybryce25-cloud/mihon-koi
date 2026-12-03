package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for Glow theme, a pale glow-in-the-dark green with soft cream
 *
 * Key colors:
 * Primary #C9F27B
 * Secondary #5A7A1C
 * Tertiary #F3E7C9
 * Neutral #151A12
 */
internal object GlowColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFFC9F27B),
        onPrimary = Color(0xFF253500),
        primaryContainer = Color(0xFF384E00),
        onPrimaryContainer = Color(0xFFE2FFA8),
        inversePrimary = Color(0xFF4F6B12),
        secondary = Color(0xFFC9F27B), // Unread badge
        onSecondary = Color(0xFF253500), // Unread badge text
        secondaryContainer = Color(0xFF34442A), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFFDCEFC6), // Navigation bar selector icon
        tertiary = Color(0xFFF3E7C9), // Downloaded badge
        onTertiary = Color(0xFF3A2F12), // Downloaded badge text
        tertiaryContainer = Color(0xFF524626),
        onTertiaryContainer = Color(0xFFFFF1D2),
        background = Color(0xFF151A12),
        onBackground = Color(0xFFE4E8DA),
        surface = Color(0xFF151A12),
        onSurface = Color(0xFFE4E8DA),
        surfaceVariant = Color(0xFF232B1E), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFFC4CAB8),
        surfaceTint = Color(0xFFC9F27B),
        inverseSurface = Color(0xFFE4E8DA),
        inverseOnSurface = Color(0xFF151A12),
        outline = Color(0xFF8E9584),
        surfaceContainerLowest = Color(0xFF181E15),
        surfaceContainerLow = Color(0xFF1D2419),
        surfaceContainer = Color(0xFF232B1E), // Navigation bar background
        surfaceContainerHigh = Color(0xFF293223),
        surfaceContainerHighest = Color(0xFF303A29),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF4F6B12),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDDF5A8),
        onPrimaryContainer = Color(0xFF152000),
        inversePrimary = Color(0xFFC9F27B),
        secondary = Color(0xFF4F6B12), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFE4EFC8), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFF171F07), // Navigation bar selector icon
        tertiary = Color(0xFF7A6430), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFF8E7BC),
        onTertiaryContainer = Color(0xFF261A00),
        background = Color(0xFFFCF9EF),
        onBackground = Color(0xFF1B1C16),
        surface = Color(0xFFFCF9EF),
        onSurface = Color(0xFF1B1C16),
        surfaceVariant = Color(0xFFF1EEDF), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFF46483C),
        surfaceTint = Color(0xFF4F6B12),
        inverseSurface = Color(0xFF30312A),
        inverseOnSurface = Color(0xFFF3F1E6),
        outline = Color(0xFF76786B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F4E7),
        surfaceContainer = Color(0xFFF1EEDF), // Navigation bar background
        surfaceContainerHigh = Color(0xFFEBE8D9),
        surfaceContainerHighest = Color(0xFFE5E2D3),
    )
}
