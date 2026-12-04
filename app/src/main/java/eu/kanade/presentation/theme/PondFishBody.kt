package eu.kanade.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

/** The body of a pond fish: its outline in [bodyColor], the bands across it in [stripeColor] and its eye. */
@Composable
internal fun PondFishBody(
    art: PondSpeciesArt,
    bodyColor: Color,
    eyeColor: Color,
    stripeColor: Color,
    modifier: Modifier = Modifier,
) {
    // Parsed once for as long as the fish is on screen, not on every frame
    val body = remember(art) { PathParser().parsePathString(art.body).toPath() }

    Canvas(modifier = modifier.aspectRatio(POND_FISH_WIDTH / POND_FISH_HEIGHT)) {
        val factor = size.width / POND_FISH_WIDTH
        scale(factor, factor, pivot = Offset.Zero) {
            drawPath(body, bodyColor)
            clipPath(body) {
                art.stripes.forEach { (left, width) ->
                    drawRect(stripeColor, topLeft = Offset(left, 0f), size = Size(width, POND_FISH_HEIGHT))
                }
            }
            drawCircle(eyeColor, radius = art.eyeRadius, center = Offset(art.eye.x, art.eye.y))
        }
    }
}
