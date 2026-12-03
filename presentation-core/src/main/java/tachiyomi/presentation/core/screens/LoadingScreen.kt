package tachiyomi.presentation.core.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** What a theme shows while a screen loads instead of the usual spinner, or null for the usual spinner. */
val LocalLoadingArt = staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val art = LocalLoadingArt.current
        if (art != null) {
            art()
        } else {
            CircularProgressIndicator()
        }
    }
}
