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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondQuirk
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
        if (time == null) {
            drawContent()
            return@drawWithContent
        }
        when (quirk) {
            PondQuirk.BEAM_IN -> beamIn(time)
            PondQuirk.LOOM -> {
                inFishUnits { loom(layout, time) }
                drawContent()
            }
            PondQuirk.FANFARE -> {
                drawContent()
                inFishUnits { fanfare(layout, time) }
            }
            PondQuirk.DEFLECT -> {
                drawContent()
                inFishUnits { deflect(layout, time) }
            }
            PondQuirk.PULSE -> {
                inFishUnits { pulse(time) }
                drawContent()
            }
            PondQuirk.EXPLOSION -> {
                inFishUnits { explosion(time) }
                drawContent()
            }
            PondQuirk.LOOK_BACK -> scale(scaleX = lookBack(time), scaleY = 1f) {
                this@drawWithContent.drawContent()
            }
        }
    }
}

private inline fun DrawScope.inFishUnits(draw: DrawScope.() -> Unit) {
    scale(size.width / POND_FISH_WIDTH, size.width / POND_FISH_WIDTH, pivot = Offset.Zero) { draw() }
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

private fun DrawScope.loom(layout: PondFishLayout, time: Float) {
    val strength = fadeInAndOut(time)
    val growth = 1f + 0.5f * strength
    scale(growth, pivot = Offset(POND_FISH_WIDTH / 2f, POND_FISH_HEIGHT / 2f)) {
        // Faded as one, or the tail would show through the body where they overlap
        drawIntoCanvas { canvas ->
            canvas.saveLayer(FishBox, Paint().apply { alpha = 0.5f * strength })
            silhouette(layout, LoomShade)
            canvas.restore()
        }
    }
}

private fun DrawScope.fanfare(layout: PondFishLayout, time: Float) {
    val head = layout.geometry.place(layout.art.headTop)
    // The mouth of the bugle, which sits in front of and above the head
    val bell = head + Offset(-26f, -15f) * layout.geometry.fit
    repeat(FANFARE_RINGS) { ring ->
        val age = time * 1.6f - ring * 0.2f
        if (age <= 0f || age >= 1f) return@repeat
        val radius = 6f + 26f * age
        drawArc(
            color = FanfareColors[ring].copy(alpha = 1f - age),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = bell - Offset(radius, radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.deflect(layout: PondFishLayout, time: Float) {
    val snout = layout.geometry.place(layout.art.mouth)
    repeat(CLASHES) { clash ->
        val age = time * CLASHES - clash
        if (age <= 0f || age >= 1f) return@repeat
        drawCircle(SparkLight.copy(alpha = (1f - age) * 0.8f), radius = 7f * (1f - age), center = snout)
        repeat(SPARKS) { spark ->
            val angle = (spark + clash * 0.5f) * 2f * PI.toFloat() / SPARKS
            val way = Offset(cos(angle), sin(angle))
            drawLine(
                color = (if (spark % 2 == 0) SparkOrange else SparkLight).copy(alpha = 1f - age),
                start = snout + way * (5f + 14f * age),
                end = snout + way * (10f + 18f * age),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.pulse(time: Float) {
    HeartbeatStarts.forEach { start ->
        val age = (time - start) / 0.6f
        if (age <= 0f || age >= 1f) return@forEach
        drawCircle(
            color = PulseBlue.copy(alpha = (1f - age) * 0.9f),
            radius = 34f + 44f * age,
            center = Offset(POND_FISH_WIDTH / 2f, POND_FISH_HEIGHT / 2f),
            style = Stroke(width = 3f - 2f * age),
        )
    }
}

private fun DrawScope.explosion(time: Float) {
    // Quick to go off and slow to fade
    val growth = 1f - (1f - time) * (1f - time) * (1f - time)
    val strength = (1f - time) * EXPLOSION_STRENGTH
    translate(POND_FISH_WIDTH / 2f, POND_FISH_HEIGHT / 2f) {
        BlastLayers.forEach { (reach, color) ->
            scale(reach * growth, pivot = Offset.Zero) { drawPath(BlastShape, color.copy(alpha = strength)) }
        }
    }
}

/** How wide the fish is drawn: 1 as it swims, and -1 while it faces the other way. */
private fun lookBack(time: Float): Float = when {
    time < TURN_SHARE -> cos(time / TURN_SHARE * PI.toFloat())
    time > 1f - TURN_SHARE -> cos((1f - time) / TURN_SHARE * PI.toFloat())
    else -> -1f
}

/** 0 at both ends of [time] and 1 in the middle. */
private fun fadeInAndOut(time: Float): Float = sin(time * PI.toFloat())

private const val QUIRK_GAP_MILLIS = 9_000L
private const val QUIRK_MILLIS = 2_200
private const val FANFARE_RINGS = 3
private const val CLASHES = 3
private const val SPARKS = 8
private const val BLAST_POINTS = 11
private const val EXPLOSION_STRENGTH = 0.9f
private const val TURN_SHARE = 0.18f
private val FishBox = Rect(0f, 0f, POND_FISH_WIDTH, POND_FISH_HEIGHT)
private val HeartbeatStarts = listOf(0f, 0.18f)

/** A jagged ring of points, one unit in reach. */
private val BlastShape by lazy {
    Path().apply {
        repeat(BLAST_POINTS * 2) { index ->
            val angle = index * PI.toFloat() / BLAST_POINTS
            val reach = if (index % 2 == 0) 1f else 0.66f
            if (index == 0) moveTo(reach, 0f) else lineTo(cos(angle) * reach, sin(angle) * reach)
        }
        close()
    }
}
private val BlastLayers = listOf(
    76f to Color(0xFFE2512B),
    58f to Color(0xFFFF9A2E),
    38f to Color(0xFFFFE9A8),
)

private val BeamLight = Color(0xFFB8F1FF)
private val LoomShade = Color(0xFF15101E)
private val FanfareColors = listOf(Color(0xFFF4C430), Color(0xFFFF7A1A), Color(0xFF8E44FF))
private val SparkOrange = Color(0xFFFF7A1A)
private val SparkLight = Color(0xFFFFF3B0)
private val PulseBlue = Color(0xFF3E7FD6)
