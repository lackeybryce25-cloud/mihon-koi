package eu.kanade.presentation.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondQuirk
import kotlinx.coroutines.delay

/** Which fish is doing its quirk and how far along it is, so only one runs at a time. */
internal class QuirkTurns {
    private var playing by mutableStateOf<Long?>(null)
    private val progress = Animatable(0f)

    /** How far the title's fish is through its quirk, from 0 to 1, or null when it isn't its turn. */
    fun progressOf(titleId: Long): Float? = if (playing == titleId) progress.value else null

    suspend fun play(titleId: Long) {
        progress.snapTo(0f)
        playing = titleId
        try {
            progress.animateTo(1f, tween(QUIRK_MILLIS, easing = LinearEasing))
        } finally {
            playing = null
        }
    }
}

/** Gives each of the [fish] that has a quirk its turn, [gapMillis] apart. */
@Composable
internal fun rememberQuirkTurns(fish: List<PondFish>, gapMillis: Long = QUIRK_GAP_MILLIS): QuirkTurns {
    val turns = remember { QuirkTurns() }
    val performers = fish.filter { it.shownEgg.quirk != null }.map { it.titleId }
    LaunchedEffect(performers) {
        if (performers.isEmpty()) return@LaunchedEffect
        while (true) {
            performers.forEach { titleId ->
                delay(gapMillis)
                turns.play(titleId)
            }
        }
    }
    return turns
}

/** Draws [quirk] with the fish, in the fish's own 120 by 80 units. [progress] is only read while drawing. */
internal fun Modifier.pondQuirk(
    quirk: PondQuirk?,
    layout: PondFishLayout,
    progress: () -> Float?,
): Modifier {
    if (quirk == null) return this
    return drawWithContent {
        val time = progress()
        when {
            time == null -> drawContent()
            quirk == PondQuirk.BEAM_IN -> beamIn(time)
            quirk == PondQuirk.CLOAK -> cloak(layout, time)
            quirk == PondQuirk.RECOLOR -> recolor(time)
            else -> {
                moved(quirkMotion(quirk, time)) {
                    inFishUnits { quirkBehind(quirk, layout, time) }
                    this@drawWithContent.drawContent()
                }
                inFishUnits { quirkInFront(quirk, layout, time) }
            }
        }
    }
}

private inline fun DrawScope.moved(motion: QuirkMotion, draw: DrawScope.() -> Unit) {
    val unit = size.width / POND_FISH_WIDTH
    withTransform(
        {
            translate(motion.dx * unit, motion.dy * unit)
            rotate(motion.rotation)
            scale(motion.scaleX, motion.scaleY)
        },
    ) { draw() }
}

/** Uncovers the fish from its snout to its tail behind a bright line. */
private fun ContentDrawScope.beamIn(time: Float) {
    val edge = size.width * time
    // What the fish wears sticks out above and beside it, and is uncovered with it
    val reach = size.width
    clipRect(left = -reach, top = -reach, right = edge, bottom = size.height + reach) {
        this@beamIn.drawContent()
    }
    drawLine(
        color = BeamLight.copy(alpha = fadeInAndOut(time)),
        start = Offset(edge, -size.height * 0.15f),
        end = Offset(edge, size.height * 1.15f),
        strokeWidth = size.width * 0.02f,
        cap = StrokeCap.Round,
    )
}

/** Fades the fish until only a shimmer of it is left in the water. */
private fun ContentDrawScope.cloak(layout: PondFishLayout, time: Float) {
    val hidden = (fadeInAndOut(time) * 1.4f).coerceAtMost(1f)
    val reach = size.width
    val everything = Rect(-reach, -reach, size.width + reach, size.height + reach)
    drawIntoCanvas { canvas ->
        canvas.saveLayer(everything, Paint().apply { alpha = 1f - 0.95f * hidden })
        drawContent()
        canvas.restore()
    }
    inFishUnits { silhouette(layout, BeamLight.copy(alpha = 0.16f * hidden)) }
}

/** Turns the fish grey, then brings its color back from the snout to the tail. */
private fun ContentDrawScope.recolor(time: Float) {
    drawContent()
    val reach = size.width
    // While the grey sets in it covers all of the fish, and then its near edge moves back
    val edge = if (time < 0.5f) -reach else size.width * (2.8f * time - 1.5f)
    val grey = Paint().apply {
        alpha = (time / 0.3f).coerceAtMost(1f)
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    clipRect(left = edge, top = -reach, right = size.width + reach, bottom = size.height + reach) {
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(-reach, -reach, size.width + reach, size.height + reach), grey)
            this@recolor.drawContent()
            canvas.restore()
        }
    }
}

private const val QUIRK_GAP_MILLIS = 9_000L
private const val QUIRK_MILLIS = 2_200

private val BeamLight = Color(0xFFB8F1FF)
