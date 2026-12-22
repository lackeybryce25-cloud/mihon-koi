package eu.kanade.presentation.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.eggPlace
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** The middle of the egg of [titleId] in a pond of these many pixels. */
internal fun eggCenter(titleId: Long, pondWidthPx: Float, pondHeightPx: Float, eggHeightPx: Float): Offset {
    val x = pondWidthPx * (EGG_SIDE_ROOM + eggPlace(titleId) * (1f - 2f * EGG_SIDE_ROOM))
    return Offset(x, pondHeightPx * EGG_FLOOR_LINE - eggHeightPx / 2f)
}

/**
 * The egg of a title that isn't started, in the colors of its cover, with its [center] in the pond. It rocks now and
 * then, by [time], and a tap opens the title.
 */
@Composable
internal fun PondEggOnFloor(
    title: PondFish,
    colors: Pair<Color, Color>,
    center: Offset,
    time: State<Float>,
    onOpen: () -> Unit,
) {
    val currentOnOpen by rememberUpdatedState(onOpen)
    val description = stringResource(MR.strings.pond_egg_of, title.title)
    val turnShift = eggPlace(title.titleId)
    Column(
        modifier = Modifier
            .eggOffset(center)
            .width(EggLabelWidth)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick {
                    currentOnOpen()
                    true
                }
            }
            .pointerInput(title.titleId) { detectTapGestures { currentOnOpen() } },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title.title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Canvas(modifier = Modifier.size(EggWidth, EggHeight)) {
            rotate(degrees = eggRock(time.value, turnShift), pivot = Offset(size.width / 2f, size.height)) {
                drawEgg(colors.first, colors.second)
            }
        }
    }
}

/** The egg at [center] shaking, cracking and coming apart, once, before [onHatched]. */
@Composable
internal fun HatchingEgg(titleId: Long, colors: Pair<Color, Color>, center: Offset, onHatched: () -> Unit) {
    val currentOnHatched by rememberUpdatedState(onHatched)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(titleId) {
        progress.animateTo(1f, tween(HATCH_MILLIS, easing = LinearEasing))
        currentOnHatched()
    }

    Column(
        modifier = Modifier
            .eggOffset(center)
            .width(EggLabelWidth)
            .clearAndSetSemantics {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "", style = MaterialTheme.typography.labelSmall, maxLines = 1)
        Canvas(
            modifier = Modifier
                .size(EggWidth, EggHeight)
                .graphicsLayer {
                    alpha = 1f - apart(progress.value)
                    // The usual way to fade cuts off what is drawn outside the canvas, like the lid
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                },
        ) {
            val shaking = (progress.value / SHAKE_SHARE).coerceAtMost(1f)
            val shake = sin(shaking * SHAKES * 2f * PI.toFloat()) * SHAKE_DEGREES * shaking
            val opened = apart(progress.value)
            val crack = crackLine()
            rotate(degrees = if (opened > 0f) 0f else shake, pivot = Offset(size.width / 2f, size.height)) {
                if (opened == 0f) {
                    drawEgg(colors.first, colors.second)
                    if (shaking > CRACK_FROM) {
                        clipPath(eggShape()) {
                            drawPath(crack, EggInk, style = Stroke(width = size.width * CRACK_WIDTH))
                        }
                    }
                } else {
                    clipPath(crackedHalf(top = false)) { drawEgg(colors.first, colors.second) }
                    translate(left = size.width * LID_SLIDE * opened, top = -size.height * LID_LIFT * opened) {
                        rotate(degrees = LID_TURN * opened) {
                            clipPath(crackedHalf(top = true)) { drawEgg(colors.first, colors.second) }
                        }
                    }
                }
            }
        }
    }
}

/** Puts the egg, which stands under its label, with its middle at [center]. */
private fun Modifier.eggOffset(center: Offset): Modifier = this
    .offset { IntOffset(center.x.roundToInt(), center.y.roundToInt()) }
    .graphicsLayer {
        translationX = -size.width / 2f
        translationY = EggHeight.toPx() / 2f - size.height
    }

/** Mostly still, with a short rock once a cycle that every egg does at its own [shift]. */
private fun eggRock(time: Float, shift: Float): Float {
    val turn = (time + shift).mod(1f)
    if (turn > ROCK_SHARE) return 0f
    val along = turn / ROCK_SHARE
    return sin(along * ROCKS * 2f * PI.toFloat()) * ROCK_DEGREES * (1f - along)
}

private fun apart(progress: Float): Float = ((progress - SHAKE_SHARE) / (1f - SHAKE_SHARE)).coerceIn(0f, 1f)

private fun DrawScope.drawEgg(shell: Color, spots: Color) {
    val egg = eggShape()
    drawPath(egg, shell)
    clipPath(egg) {
        // Its underside is darker and one shoulder catches the light
        drawOval(
            color = lerp(shell, Color.Black, SHADE).copy(alpha = SHADE_ALPHA),
            topLeft = Offset(-size.width * 0.1f, size.height * 0.72f),
            size = size.copy(width = size.width * 1.2f, height = size.height * 0.5f),
        )
        EggSpots.forEach { (x, y, radius) ->
            drawCircle(spots, radius * size.width, Offset(x * size.width, y * size.height))
        }
        drawOval(
            color = Color.White.copy(alpha = LIGHT_ALPHA),
            topLeft = Offset(size.width * 0.24f, size.height * 0.16f),
            size = size.copy(width = size.width * 0.2f, height = size.height * 0.26f),
        )
    }
    drawPath(egg, lerp(shell, Color.Black, OUTLINE_SHADE), style = Stroke(width = size.width * OUTLINE_WIDTH))
}

/** Narrower at the top than at the bottom. */
private fun DrawScope.eggShape(): Path = Path().apply {
    val width = size.width
    val height = size.height
    moveTo(width * 0.5f, height * 0.02f)
    cubicTo(width * 0.78f, height * 0.02f, width * 0.98f, height * 0.4f, width * 0.98f, height * 0.64f)
    cubicTo(width * 0.98f, height * 0.86f, width * 0.78f, height * 0.99f, width * 0.5f, height * 0.99f)
    cubicTo(width * 0.22f, height * 0.99f, width * 0.02f, height * 0.86f, width * 0.02f, height * 0.64f)
    cubicTo(width * 0.02f, height * 0.4f, width * 0.22f, height * 0.02f, width * 0.5f, height * 0.02f)
    close()
}

private fun DrawScope.crackLine(): Path = Path().apply {
    CrackPoints.forEachIndexed { index, (x, y) ->
        if (index == 0) moveTo(x * size.width, y * size.height) else lineTo(x * size.width, y * size.height)
    }
}

/** The part of the canvas above or below the crack. */
private fun DrawScope.crackedHalf(top: Boolean): Path = crackLine().apply {
    val edge = if (top) -size.height else size.height * 2f
    lineTo(size.width * CrackPoints.last().first, edge)
    lineTo(size.width * CrackPoints.first().first, edge)
    close()
}

private val CrackPoints = listOf(
    -0.1f to 0.5f,
    0.14f to 0.42f,
    0.28f to 0.54f,
    0.44f to 0.4f,
    0.6f to 0.55f,
    0.76f to 0.42f,
    0.9f to 0.52f,
    1.1f to 0.46f,
)

private val EggSpots = listOf(
    Triple(0.68f, 0.3f, 0.09f),
    Triple(0.3f, 0.56f, 0.12f),
    Triple(0.74f, 0.62f, 0.1f),
    Triple(0.5f, 0.8f, 0.08f),
    Triple(0.52f, 0.44f, 0.06f),
)

internal val EggHeight: Dp = 28.dp
private val EggWidth = 22.dp
private val EggLabelWidth = 64.dp
private val EggInk = Color(0xFF3A3A3A)

private const val EGG_FLOOR_LINE = 0.93f
private const val EGG_SIDE_ROOM = 0.09f
private const val ROCK_SHARE = 0.12f
private const val ROCKS = 2f
private const val ROCK_DEGREES = 9f
private const val HATCH_MILLIS = 2_600
private const val SHAKE_SHARE = 0.65f
private const val SHAKES = 7f
private const val SHAKE_DEGREES = 12f
private const val CRACK_FROM = 0.45f
private const val CRACK_WIDTH = 0.06f
private const val LID_LIFT = 0.7f
private const val LID_SLIDE = 0.35f
private const val LID_TURN = 50f
private const val SHADE = 0.35f
private const val SHADE_ALPHA = 0.35f
private const val LIGHT_ALPHA = 0.45f
private const val OUTLINE_SHADE = 0.4f
private const val OUTLINE_WIDTH = 0.05f
