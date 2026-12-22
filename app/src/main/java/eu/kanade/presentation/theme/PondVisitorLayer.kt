package eu.kanade.presentation.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import eu.kanade.domain.nemo.PondVisitor
import eu.kanade.domain.nemo.positionAt
import kotlin.math.PI
import kotlin.math.sin

/** How far [visitor] is through its cycle of crossing the pond and staying away, from 0 to 1. */
@Composable
internal fun rememberVisitPhase(visitor: PondVisitor): State<Float> {
    val transition = rememberInfiniteTransition(label = "pond visitor")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(visitor.cycleMillis, easing = LinearEasing)),
        label = "visit",
    )
}

/** A [visitor] at [phase] of its cycle, drawn behind the fish. Taps on it are found with [visitorAt]. */
@Composable
internal fun PondVisitorLayer(visitor: PondVisitor, phase: State<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = visitorCenter(visitor, phase.value, size) ?: return@Canvas
        val unit = size.height / VISITOR_ROOM_UNITS
        val wave = waveAt(visitor, phase.value)

        translate(center.x, center.y) {
            withTransform({ scale(unit, unit, pivot = Offset.Zero) }) {
                when (visitor) {
                    PondVisitor.TURTLE -> turtle(wave)
                    PondVisitor.JELLYFISH -> jellyfish(wave)
                    PondVisitor.GOLDEN_KOI -> goldenKoi(wave)
                }
            }
        }
    }
}

/** Whether [tap] is on [visitor] or close to it, in a pond of [size] pixels. */
internal fun visitorAt(tap: Offset, visitor: PondVisitor, phase: Float, size: Size): Boolean {
    val center = visitorCenter(visitor, phase, size) ?: return false
    return (tap - center).getDistance() <= size.height / VISITOR_ROOM_UNITS * VISITOR_REACH_UNITS
}

/** Where the middle of [visitor] is in a pond of [size] pixels, or null while it is away. */
private fun visitorCenter(visitor: PondVisitor, phase: Float, size: Size): Offset? {
    val across = visitor.positionAt(phase) ?: return null
    val wave = waveAt(visitor, phase)
    val depth = when (visitor) {
        PondVisitor.TURTLE -> TURTLE_DEPTH
        PondVisitor.JELLYFISH -> JELLYFISH_DEPTH + JELLYFISH_BOB * wave
        PondVisitor.GOLDEN_KOI -> KOI_DEPTH + KOI_BOB * wave
    }
    return Offset(size.width * across, size.height * depth)
}

private fun waveAt(visitor: PondVisitor, phase: Float): Float {
    return sin(phase / visitor.crossingShare * 2f * PI.toFloat() * waves(visitor))
}

private fun waves(visitor: PondVisitor): Float = when (visitor) {
    PondVisitor.TURTLE -> 9f
    PondVisitor.JELLYFISH -> 4f
    PondVisitor.GOLDEN_KOI -> 5f
}

/** Facing right, with the middle of the shell at the origin. [paddle] from -1 to 1 swings the flippers. */
private fun DrawScope.turtle(paddle: Float) {
    val skin = Color(0xFF8DB36B)
    val shell = Color(0xFF5E8F4F)

    rotate(degrees = PADDLE_DEGREES * paddle, pivot = Offset(10f, 6f)) {
        drawOval(skin, Offset(6f, 4f), Size(18f, 6f))
    }
    rotate(degrees = -PADDLE_DEGREES * paddle, pivot = Offset(-12f, 6f)) {
        drawOval(skin, Offset(-22f, 4f), Size(14f, 5f))
    }
    drawOval(skin, Offset(-27f, -2f), Size(9f, 4f))
    drawCircle(skin, 6f, Offset(23f, -4f))
    drawCircle(Color(0xFF1F2A1A), 1.2f, Offset(25.5f, -5.5f))
    drawOval(shell, Offset(-19f, -15f), Size(40f, 25f))
    drawOval(Color(0xFF3F6B38), Offset(-12f, -12f), Size(26f, 15f))
    drawOval(shell.copy(alpha = 0.7f), Offset(-6f, -9f), Size(14f, 8f))
}

/** The bell at the origin with tentacles under it. [pulse] from -1 to 1 squeezes and relaxes the bell. */
private fun DrawScope.jellyfish(pulse: Float) {
    val bell = Color(0xFFE9A8E0).copy(alpha = 0.75f)
    val tentacle = Color(0xFFF3C6EC).copy(alpha = 0.6f)

    repeat(TENTACLES) { index ->
        val startX = -11f + index * 5.5f
        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(startX + 4f * pulse, 10f, startX - 4f * pulse, 18f, startX + 2f * pulse, 28f)
        }
        drawPath(path, tentacle, style = Stroke(width = 1.6f))
    }
    val squeeze = 1f - 0.12f * pulse
    withTransform({ scale(1f + 0.08f * pulse, squeeze, pivot = Offset.Zero) }) {
        drawArc(
            color = bell,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(-14f, -14f),
            size = Size(28f, 28f),
        )
    }
    drawCircle(Color.White.copy(alpha = 0.35f), 3f, Offset(-4f, -6f))
}

/** Facing right with a gold body and a small glow, with the middle of the body at the origin. */
private fun DrawScope.goldenKoi(sway: Float) {
    val gold = Color(0xFFF2B93B)
    val fin = Color(0xFFF7D56E)

    drawCircle(gold.copy(alpha = 0.18f), 24f, Offset.Zero)
    val tail = Path().apply {
        moveTo(-14f, 0f)
        lineTo(-28f, -8f + 3f * sway)
        lineTo(-25f, 0f)
        lineTo(-28f, 8f + 3f * sway)
        close()
    }
    drawPath(tail, fin)
    drawOval(gold, Offset(-16f, -8f), Size(36f, 16f))
    drawOval(fin, Offset(-4f, -12f), Size(14f, 6f))
    drawCircle(Color(0xFF3A2A10), 1.6f, Offset(14f, -2f))
    drawCircle(Color.White.copy(alpha = 0.8f), 1.2f, Offset(-2f, -3f + 1.5f * sway))
}

private const val VISITOR_ROOM_UNITS = 120f
private const val VISITOR_REACH_UNITS = 30f
private const val TURTLE_DEPTH = 0.8f
private const val JELLYFISH_DEPTH = 0.4f
private const val JELLYFISH_BOB = 0.1f
private const val KOI_DEPTH = 0.55f
private const val KOI_BOB = 0.05f
private const val PADDLE_DEGREES = 22f
private const val TENTACLES = 5
