package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for Aquatic theme, the sea blues and teals of the Mihon Koi logo
 *
 * Key colors:
 * Primary #7CD0FF
 * Secondary #5FD8C8
 * Tertiary #A8E6FF
 * Neutral #001A2C
 */
internal object AquaticColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFF7CD0FF),
        onPrimary = Color(0xFF00344F),
        primaryContainer = Color(0xFF004C70),
        onPrimaryContainer = Color(0xFFC7E7FF),
        inversePrimary = Color(0xFF00658F),
        secondary = Color(0xFF7CD0FF), // Unread badge
        onSecondary = Color(0xFF00344F), // Unread badge text
        secondaryContainer = Color(0xFF00504A), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFFA8F2E5), // Navigation bar selector icon
        tertiary = Color(0xFF5FD8C8), // Downloaded badge
        onTertiary = Color(0xFF003731), // Downloaded badge text
        tertiaryContainer = Color(0xFF00504A),
        onTertiaryContainer = Color(0xFFA8F2E5),
        background = Color(0xFF001A2C),
        onBackground = Color(0xFFD3E6F5),
        surface = Color(0xFF001A2C),
        onSurface = Color(0xFFD3E6F5),
        surfaceVariant = Color(0xFF062C45), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFFBCCAD6),
        surfaceTint = Color(0xFF7CD0FF),
        inverseSurface = Color(0xFFD3E6F5),
        inverseOnSurface = Color(0xFF001A2C),
        outline = Color(0xFF86939F),
        surfaceContainerLowest = Color(0xFF011F33),
        surfaceContainerLow = Color(0xFF03243B),
        surfaceContainer = Color(0xFF062C45), // Navigation bar background
        surfaceContainerHigh = Color(0xFF09344F),
        surfaceContainerHighest = Color(0xFF0D3D5B),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFF00658F),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC7E7FF),
        onPrimaryContainer = Color(0xFF001E2E),
        inversePrimary = Color(0xFF7CD0FF),
        secondary = Color(0xFF00658F), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFA8F2E5), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFF00201C), // Navigation bar selector icon
        tertiary = Color(0xFF006B5F), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFA8F2E5),
        onTertiaryContainer = Color(0xFF00201C),
        background = Color(0xFFF6FBFF),
        onBackground = Color(0xFF0B1D2A),
        surface = Color(0xFFF6FBFF),
        onSurface = Color(0xFF0B1D2A),
        surfaceVariant = Color(0xFFE2EEF7), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFF41505B),
        surfaceTint = Color(0xFF00658F),
        inverseSurface = Color(0xFF203240),
        inverseOnSurface = Color(0xFFEAF4FC),
        outline = Color(0xFF71808B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEEF6FC),
        surfaceContainer = Color(0xFFE2EEF7), // Navigation bar background
        surfaceContainerHigh = Color(0xFFD9E8F2),
        surfaceContainerHighest = Color(0xFFD1E2EE),
    )
}
