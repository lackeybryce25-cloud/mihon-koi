package eu.kanade.presentation.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.more.FishLogo

internal val ClownfishOrange = Color(0xFFFF7A1A)

/** A resting fish in the colors of [appTheme], or null when the theme has no fish. */
fun emptyScreenArt(appTheme: AppTheme): (@Composable () -> Unit)? {
    return when (appTheme) {
        AppTheme.AQUATIC -> {
            { BubblyFish { ThemedFish(appTheme, modifier = Modifier.width(96.dp).alpha(0.6f)) } }
        }
        AppTheme.CLOWNFISH -> {
            { ThemedFish(appTheme, modifier = Modifier.width(96.dp).alpha(0.6f)) }
        }
        else -> null
    }
}

/** A fish swimming back and forth in place of the spinner, or null when the theme has no fish. */
fun loadingArt(appTheme: AppTheme): (@Composable () -> Unit)? {
    return when (appTheme) {
        AppTheme.AQUATIC, AppTheme.CLOWNFISH -> {
            { SwimmingFish(appTheme) }
        }
        else -> null
    }
}

@Composable
private fun ThemedFish(appTheme: AppTheme, modifier: Modifier = Modifier) {
    if (appTheme == AppTheme.CLOWNFISH) {
        FishLogo(
            modifier = modifier,
            bodyColor = ClownfishOrange,
            markColor = Color.White,
            showMark = false,
            stripeColor = Color.White,
        )
    } else {
        FishLogo(modifier = modifier, showMark = false)
    }
}

@Composable
private fun SwimmingFish(appTheme: AppTheme) {
    val transition = rememberInfiniteTransition(label = "swimming fish")
    // Runs 0 to 2: the first half swims right, the second swims back facing the other way. The fish is drawn
    // facing left, so it is flipped while it swims right.
    val lap by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2400, easing = LinearEasing), RepeatMode.Restart),
        label = "lap",
    )
    val position = if (lap < 1f) lap else 2f - lap
    val facing = if (lap < 1f) -1f else 1f

    Box(modifier = Modifier.width(120.dp), contentAlignment = Alignment.CenterStart) {
        ThemedFish(
            appTheme = appTheme,
            modifier = Modifier
                .width(40.dp)
                .graphicsLayer {
                    translationX = position * (size.width * 2f)
                    scaleX = facing
                },
        )
    }
}
