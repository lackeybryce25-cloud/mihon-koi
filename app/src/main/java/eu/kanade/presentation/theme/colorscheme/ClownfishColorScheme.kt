package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Colors for Clownfish theme, the orange, white and deep blue of the Mihon Koi logo
 *
 * Key colors:
 * Primary #FF8A2B
 * Secondary #0B57A4
 * Tertiary #FFFFFF
 * Neutral #0A1A2F
 */
internal object ClownfishColorScheme : BaseColorScheme() {

    override val darkScheme = darkColorScheme(
        primary = Color(0xFFFFB37A),
        onPrimary = Color(0xFF4A1C00),
        primaryContainer = Color(0xFF7A3300),
        onPrimaryContainer = Color(0xFFFFDBC8),
        inversePrimary = Color(0xFFA04600),
        secondary = Color(0xFFFFB37A), // Unread badge
        onSecondary = Color(0xFF4A1C00), // Unread badge text
        secondaryContainer = Color(0xFF0B3F78), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFFD6E6FF), // Navigation bar selector icon
        tertiary = Color(0xFFF4F4F4), // Downloaded badge
        onTertiary = Color(0xFF0A2540), // Downloaded badge text
        tertiaryContainer = Color(0xFF2B4A6F),
        onTertiaryContainer = Color(0xFFE1EDFF),
        background = Color(0xFF0A1A2F),
        onBackground = Color(0xFFE4E8F0),
        surface = Color(0xFF0A1A2F),
        onSurface = Color(0xFFE4E8F0),
        surfaceVariant = Color(0xFF14294A), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFFC3C9D6),
        surfaceTint = Color(0xFFFFB37A),
        inverseSurface = Color(0xFFE4E8F0),
        inverseOnSurface = Color(0xFF0A1A2F),
        outline = Color(0xFF8D93A0),
        surfaceContainerLowest = Color(0xFF0D1F38),
        surfaceContainerLow = Color(0xFF102341),
        surfaceContainer = Color(0xFF14294A), // Navigation bar background
        surfaceContainerHigh = Color(0xFF183054),
        surfaceContainerHighest = Color(0xFF1D375E),
    )

    override val lightScheme = lightColorScheme(
        primary = Color(0xFFA04600),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDBC8),
        onPrimaryContainer = Color(0xFF341100),
        inversePrimary = Color(0xFFFFB37A),
        secondary = Color(0xFFA04600), // Unread badge
        onSecondary = Color(0xFFFFFFFF), // Unread badge text
        secondaryContainer = Color(0xFFD6E6FF), // Navigation bar selector pill & progress indicator (remaining)
        onSecondaryContainer = Color(0xFF001C3A), // Navigation bar selector icon
        tertiary = Color(0xFF0B57A4), // Downloaded badge
        onTertiary = Color(0xFFFFFFFF), // Downloaded badge text
        tertiaryContainer = Color(0xFFD6E6FF),
        onTertiaryContainer = Color(0xFF001C3A),
        background = Color(0xFFFFFBF8),
        onBackground = Color(0xFF1F1A17),
        surface = Color(0xFFFFFBF8),
        onSurface = Color(0xFF1F1A17),
        surfaceVariant = Color(0xFFF6ECE6), // Navigation bar background (ThemePrefWidget)
        onSurfaceVariant = Color(0xFF52443C),
        surfaceTint = Color(0xFFA04600),
        inverseSurface = Color(0xFF352F2B),
        inverseOnSurface = Color(0xFFFBEEE8),
        outline = Color(0xFF85736A),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFCF2ED),
        surfaceContainer = Color(0xFFF6ECE6), // Navigation bar background
        surfaceContainerHigh = Color(0xFFF0E6E0),
        surfaceContainerHighest = Color(0xFFEAE0DA),
    )
}
