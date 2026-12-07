package eu.kanade.presentation.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import eu.kanade.domain.nemo.PondFish

/** How wide a title's fish is, bigger the further through the title. */
internal fun pondFishWidth(progress: Float): Dp = lerp(MIN_FISH, MAX_FISH, progress)

/** The height a fish of [width] takes up with its title underneath. */
internal fun pondFishHeight(width: Dp): Dp = width * FISH_ASPECT + LABEL_HEIGHT

/**
 * A title's fish with its title underneath, in its own colors and dressed in its easter egg. A [face] is drawn in place
 * of the fish. [movingRight] turns the fish round and [glow] lights it from behind, and both are only read while
 * drawing.
 */
@Composable
internal fun PondFishWithTitle(
    fish: PondFish,
    width: Dp,
    body: Color,
    stripes: Color,
    face: String?,
    sparkle: State<Float>,
    movingRight: () -> Boolean,
    upsideDown: Boolean,
    glow: Modifier,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val layout = remember(fish.spec, fish.stage) { PondFishLayout(fish.spec, fish.stage) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(width)
                // A face is only as tall as its text, so it gets the room a fish would
                .then(if (face == null) Modifier else Modifier.height(width * FISH_ASPECT))
                .then(glow)
                .graphicsLayer {
                    // The fish is drawn facing left, so it turns round while swimming right. Faces look the same
                    // both ways and stay upright, so they can still be read.
                    if (face == null) {
                        scaleX = if (movingRight()) -1f else 1f
                        if (upsideDown) scaleY = -1f
                    }
                    if (fish.egg.ghost) alpha = GHOST_ALPHA
                },
            contentAlignment = Alignment.Center,
        ) {
            if (face == null) {
                PondFishBody(
                    layout = layout,
                    bodyColor = body,
                    eyeColor = KoiInk,
                    stripeColor = stripes,
                    caughtUp = fish.caughtUp,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                SwimmerFace(
                    face = face,
                    width = width,
                    color = body,
                    modifier = Modifier.wrapContentSize(unbounded = true),
                    sizeRatio = LIVING_FACE_RATIO,
                )
            }
            PondEggCanvas(
                fish = fish,
                layout = layout,
                bodyColor = body,
                time = sparkle,
                modifier = Modifier.matchParentSize(),
            )
        }
        Text(
            text = fish.title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = LabelWidth),
        )
    }
}

private val MIN_FISH = 28.dp
private val MAX_FISH = 56.dp
private val LABEL_HEIGHT = 14.dp
private const val FISH_ASPECT = 80f / 120f
private const val LIVING_FACE_RATIO = 0.4f
private const val GHOST_ALPHA = 0.45f
