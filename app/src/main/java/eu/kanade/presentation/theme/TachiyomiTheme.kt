package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.theme.colorscheme.AquaticColorScheme
import eu.kanade.presentation.theme.colorscheme.BaseColorScheme
import eu.kanade.presentation.theme.colorscheme.CatppuccinColorScheme
import eu.kanade.presentation.theme.colorscheme.ClownfishColorScheme
import eu.kanade.presentation.theme.colorscheme.GlowColorScheme
import eu.kanade.presentation.theme.colorscheme.GreenAppleColorScheme
import eu.kanade.presentation.theme.colorscheme.LavenderColorScheme
import eu.kanade.presentation.theme.colorscheme.MidnightDuskColorScheme
import eu.kanade.presentation.theme.colorscheme.MonetColorScheme
import eu.kanade.presentation.theme.colorscheme.MonochromeColorScheme
import eu.kanade.presentation.theme.colorscheme.NordColorScheme
import eu.kanade.presentation.theme.colorscheme.StrawberryColorScheme
import eu.kanade.presentation.theme.colorscheme.TachiyomiColorScheme
import eu.kanade.presentation.theme.colorscheme.TakoColorScheme
import eu.kanade.presentation.theme.colorscheme.TealTurqoiseColorScheme
import eu.kanade.presentation.theme.colorscheme.TidalWaveColorScheme
import eu.kanade.presentation.theme.colorscheme.TokyoNightColorScheme
import eu.kanade.presentation.theme.colorscheme.YinYangColorScheme
import eu.kanade.presentation.theme.colorscheme.YotsubaColorScheme
import mihon.app.di.appGraph
import tachiyomi.presentation.core.components.LocalThemeAccent
import tachiyomi.presentation.core.components.ThemeAccent
import tachiyomi.presentation.core.screens.LocalEmptyScreenArt
import tachiyomi.presentation.core.screens.LocalEmptyScreenFaces
import tachiyomi.presentation.core.screens.LocalLoadingArt

@Composable
fun TachiyomiTheme(
    appTheme: AppTheme? = null,
    amoled: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }
    BaseTachiyomiTheme(
        appTheme = appTheme ?: uiPreferences.appTheme.get(),
        isAmoled = amoled ?: uiPreferences.themeDarkAmoled.get(),
        decorations = uiPreferences.themeDecorations.get(),
        content = content,
    )
}

@Composable
fun TachiyomiPreviewTheme(
    appTheme: AppTheme = AppTheme.DEFAULT,
    isAmoled: Boolean = false,
    content: @Composable () -> Unit,
) = BaseTachiyomiTheme(appTheme, isAmoled, decorations = true, content = content)

@Composable
private fun BaseTachiyomiTheme(
    appTheme: AppTheme,
    isAmoled: Boolean,
    decorations: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    MaterialExpressiveTheme(
        colorScheme = remember(appTheme, isDark, isAmoled) {
            getThemeColorScheme(
                context = context,
                appTheme = appTheme,
                isDark = isDark,
                isAmoled = isAmoled,
            )
        },
    ) {
        // Kept across recompositions so providing new art doesn't recompose everything below
        val emptyArt = remember(appTheme, decorations) { emptyScreenArt(appTheme).takeIf { decorations } }
        val loadingArt = remember(appTheme, decorations) { loadingArt(appTheme).takeIf { decorations } }
        val decoratedTheme = appTheme.takeIf { decorations && it in fishThemes }
        val primary = MaterialTheme.colorScheme.primary
        val accent = remember(decoratedTheme, primary) { themeAccent(decoratedTheme, primary) }
        CompositionLocalProvider(
            LocalEmptyScreenFaces provides GlowFaces.takeIf { decorations && appTheme == AppTheme.GLOW },
            LocalEmptyScreenArt provides emptyArt,
            LocalLoadingArt provides loadingArt,
            LocalDecoratedTheme provides decoratedTheme,
            LocalThemeAccent provides accent,
            content = content,
        )
    }
}

private val fishThemes = setOf(AppTheme.AQUATIC, AppTheme.CLOWNFISH, AppTheme.GLOW)

/** The outline each fish theme puts around cards and buttons, and the glow Glow adds to it. */
private fun themeAccent(appTheme: AppTheme?, primary: Color): ThemeAccent? = when (appTheme) {
    AppTheme.AQUATIC -> ThemeAccent(color = primary.copy(alpha = 0.35f), width = 1.dp)
    AppTheme.CLOWNFISH -> ThemeAccent(color = ClownfishOrange, width = 1.5.dp)
    AppTheme.GLOW -> ThemeAccent(color = primary.copy(alpha = 0.7f), width = 1.dp, glow = primary)
    else -> null
}

/** Calm dot-eyed faces for the Glow theme's empty screens. */
internal val GlowFaces = listOf(
    "(・_・)",
    "(・o・)",
    "(・-・)",
    "(・ω・)",
    "(・ᴗ・)",
    "(｡・_・｡)",
)

private fun getThemeColorScheme(
    context: Context,
    appTheme: AppTheme,
    isDark: Boolean,
    isAmoled: Boolean,
): ColorScheme {
    val colorScheme = if (appTheme == AppTheme.MONET) {
        MonetColorScheme(context)
    } else {
        colorSchemes.getOrDefault(appTheme, TachiyomiColorScheme)
    }
    return colorScheme.getColorScheme(
        isDark = isDark,
        isAmoled = isAmoled,
        overrideDarkSurfaceContainers = appTheme != AppTheme.MONET,
    )
}

private val colorSchemes: Map<AppTheme, BaseColorScheme> = mapOf(
    AppTheme.DEFAULT to TachiyomiColorScheme,
    AppTheme.CATPPUCCIN to CatppuccinColorScheme,
    AppTheme.TOKYONIGHT to TokyoNightColorScheme,
    AppTheme.GREEN_APPLE to GreenAppleColorScheme,
    AppTheme.LAVENDER to LavenderColorScheme,
    AppTheme.MIDNIGHT_DUSK to MidnightDuskColorScheme,
    AppTheme.MONOCHROME to MonochromeColorScheme,
    AppTheme.NORD to NordColorScheme,
    AppTheme.STRAWBERRY_DAIQUIRI to StrawberryColorScheme,
    AppTheme.TAKO to TakoColorScheme,
    AppTheme.TEALTURQUOISE to TealTurqoiseColorScheme,
    AppTheme.TIDAL_WAVE to TidalWaveColorScheme,
    AppTheme.YINYANG to YinYangColorScheme,
    AppTheme.YOTSUBA to YotsubaColorScheme,
    AppTheme.AQUATIC to AquaticColorScheme,
    AppTheme.CLOWNFISH to ClownfishColorScheme,
    AppTheme.GLOW to GlowColorScheme,
)
