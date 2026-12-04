package eu.kanade.presentation.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.more.FishLogo
import kotlin.math.PI
import kotlin.math.sin

/** The fish theme being decorated, or null when the theme has no scenery or decorations are turned off. */
val LocalDecoratedTheme = staticCompositionLocalOf<AppTheme?> { null }

private val PondHeight = 84.dp
internal val PondCorner = 24.dp
private val EdgeHeight = 10.dp

private const val BUBBLE_RISE_MILLIS = 14_000
internal const val POND_LAP_MILLIS = 36_000

/** Where a bubble starts across the width, how big it is, how many times it rises per cycle and when it starts. */
private data class Bubble(val x: Float, val radius: Dp, val rises: Int, val phase: Float)

// The rises are whole numbers so every bubble is back where it started when the cycle restarts
private val Bubbles = listOf(
    Bubble(x = 0.06f, radius = 3.dp, rises = 1, phase = 0.00f),
    Bubble(x = 0.17f, radius = 5.dp, rises = 2, phase = 0.35f),
    Bubble(x = 0.29f, radius = 2.dp, rises = 1, phase = 0.60f),
    Bubble(x = 0.41f, radius = 4.dp, rises = 1, phase = 0.15f),
    Bubble(x = 0.53f, radius = 6.dp, rises = 2, phase = 0.80f),
    Bubble(x = 0.64f, radius = 3.dp, rises = 1, phase = 0.45f),
    Bubble(x = 0.76f, radius = 4.dp, rises = 2, phase = 0.10f),
    Bubble(x = 0.88f, radius = 2.dp, rises = 1, phase = 0.70f),
    Bubble(x = 0.95f, radius = 5.dp, rises = 1, phase = 0.25f),
)

/** Bubbles drifting up and fading as they go, drawn in [color]. */
@Composable
fun BubbleField(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val transition = rememberInfiniteTransition(label = "bubbles")
    val cycle = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = BUBBLE_RISE_MILLIS, easing = LinearEasing)),
        label = "rise",
    )

    // The cycle is only read while drawing, so the bubbles move without recomposing anything
    Canvas(modifier = modifier) {
        Bubbles.forEach { bubble ->
            val rise = (cycle.value * bubble.rises + bubble.phase) % 1f
            val sway = sin((rise + bubble.phase) * 2.0 * PI).toFloat() * SWAY.toPx()
            val center = Offset(size.width * bubble.x + sway, size.height * (1f - rise))
            val fade = 1f - rise * rise
            drawCircle(color.copy(alpha = FILL_ALPHA * fade), bubble.radius.toPx(), center)
            drawCircle(
                color = color.copy(alpha = RIM_ALPHA * fade),
                radius = bubble.radius.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

private val SWAY = 6.dp
private const val FILL_ALPHA = 0.14f
private const val RIM_ALPHA = 0.45f

internal data class Koi(
    val body: Color,
    val stripes: Color,
    val eye: Color,
    val width: Dp,
    val top: Dp,
    val laps: Int,
    val phase: Float,
    val rightward: Boolean,
    /** Glow swims a face instead of a fish. */
    val face: String? = null,
)

internal val KoiOrange = Color(0xFFFF8A3D)
internal val KoiGold = Color(0xFFFFC857)
internal val KoiInk = Color(0xFF222222)

@Composable
internal fun koiFor(appTheme: AppTheme): List<Koi> {
    val colors = MaterialTheme.colorScheme
    return remember(appTheme, colors.primary, colors.tertiary) {
        when (appTheme) {
            AppTheme.GLOW -> listOf(
                Koi(colors.primary, colors.tertiary, KoiInk, 44.dp, 10.dp, 1, 0.00f, rightward = true, GlowFaces[0]),
                Koi(colors.tertiary, colors.primary, KoiInk, 34.dp, 42.dp, 2, 0.50f, rightward = false, GlowFaces[4]),
                Koi(colors.primary, colors.tertiary, KoiInk, 28.dp, 26.dp, 1, 0.70f, rightward = false, GlowFaces[5]),
            )
            AppTheme.CLOWNFISH -> listOf(
                Koi(KoiOrange, Color.White, Color.White, 44.dp, 10.dp, laps = 1, phase = 0.00f, rightward = true),
                Koi(Color.White, KoiOrange, KoiInk, 34.dp, 42.dp, laps = 2, phase = 0.50f, rightward = false),
                Koi(KoiGold, Color.White, KoiInk, 28.dp, 26.dp, laps = 1, phase = 0.70f, rightward = false),
            )
            else -> listOf(
                Koi(KoiOrange, Color.White, Color.White, 44.dp, 10.dp, laps = 1, phase = 0.00f, rightward = true),
                Koi(Color.White, KoiOrange, KoiInk, 34.dp, 42.dp, laps = 2, phase = 0.50f, rightward = false),
                Koi(KoiGold, Color.White, KoiInk, 28.dp, 26.dp, laps = 1, phase = 0.70f, rightward = false),
            )
        }
    }
}

/** A title one of the koi carries as a label, in the colors of its cover when they are known. [onOpen] opens it. */
data class PondLabel(
    val mangaId: Long,
    val title: String,
    val body: Color? = null,
    val stripes: Color? = null,
    val onOpen: () -> Unit,
)

/**
 * A pond with koi swimming and bubbles rising, in the colors of the current theme. The first koi carry [labels],
 * and [waterTint] colors the water. A koi that swims off the edge calls [onLapped] with its position in [labels], so
 * a new label can be ready when it comes back in on the other side. It shows nothing when [appTheme] is null, which
 * by default is when the theme has no scenery or decorations are turned off.
 */
@Composable
fun KoiPond(
    modifier: Modifier = Modifier,
    labels: List<PondLabel> = emptyList(),
    onLapped: (Int) -> Unit = {},
    waterTint: Color? = null,
    appTheme: AppTheme? = LocalDecoratedTheme.current,
) {
    if (appTheme == null) return
    val colors = MaterialTheme.colorScheme
    val koi = koiFor(appTheme)
    val transition = rememberInfiniteTransition(label = "koi")
    val lap = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = POND_LAP_MILLIS, easing = LinearEasing)),
        label = "lap",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(PondHeight)
            .clip(RoundedCornerShape(bottomStart = PondCorner, bottomEnd = PondCorner))
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.surface))),
    ) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }

        if (waterTint != null) Box(modifier = Modifier.fillMaxSize().background(waterTint))
        BubbleField(modifier = Modifier.fillMaxSize())
        koi.forEachIndexed { index, fish ->
            val label = labels.getOrNull(index)
            val body = label?.body ?: fish.body
            val stripes = label?.stripes ?: fish.stripes
            if (label != null) {
                val currentOnLapped by rememberUpdatedState(onLapped)
                LaunchedEffect(index) {
                    var previous = 0f
                    snapshotFlow { (lap.value * fish.laps + fish.phase) % 1f }.collect { progress ->
                        // The progress starts over once the koi is off the edge, so the swap is never seen
                        if (progress < previous) currentOnLapped(index)
                        previous = progress
                    }
                }
            }
            Column(
                modifier = Modifier
                    .padding(top = fish.top)
                    .graphicsLayer {
                        val travel = widthPx + size.width
                        val progress = (lap.value * fish.laps + fish.phase) % 1f
                        val along = if (fish.rightward) progress else 1f - progress
                        translationX = along * travel - size.width
                    }
                    .then(
                        if (label == null) {
                            Modifier
                        } else {
                            Modifier.pointerInput(label.mangaId) { detectTapGestures { label.onOpen() } }
                        },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val look = Modifier
                    .then(if (appTheme == AppTheme.GLOW) Modifier.glowBehind(colors.primary) else Modifier)
                    // The fish is drawn facing left, and the faces look the same both ways
                    .graphicsLayer { if (fish.face == null && fish.rightward) scaleX = -1f }
                if (fish.face != null) {
                    SwimmerFace(face = fish.face, width = fish.width, color = body, modifier = look)
                } else {
                    FishLogo(
                        modifier = look.width(fish.width),
                        bodyColor = body,
                        markColor = fish.eye,
                        showMark = false,
                        stripeColor = stripes,
                    )
                }
                if (label != null) {
                    Text(
                        text = label.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = LabelWidth),
                    )
                }
            }
        }
        PondEdge(appTheme, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

internal val LabelWidth = 84.dp

/**
 * The faces a theme swims in place of fish, or null when it swims fish. A theme that swims something else adds its
 * own list here, and both the pond at the top of Anime and the living pond pick it up.
 */
internal fun swimmerFaces(appTheme: AppTheme?): List<String>? = GlowFaces.takeIf { appTheme == AppTheme.GLOW }

/** A face swimming in place of a fish, about as wide as a fish of [width] and glowing in the theme's color. */
@Composable
internal fun SwimmerFace(
    face: String,
    width: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    sizeRatio: Float = FACE_SIZE_RATIO,
) {
    Text(
        text = face,
        modifier = modifier,
        color = color,
        softWrap = false,
        style = MaterialTheme.typography.titleMedium.copy(
            fontSize = with(LocalDensity.current) { width.toSp() * sizeRatio },
            shadow = Shadow(color = MaterialTheme.colorScheme.primary, blurRadius = FACE_GLOW_BLUR),
        ),
    )
}

internal fun Modifier.glowBehind(color: Color): Modifier = drawBehind {
    val radius = size.maxDimension
    drawCircle(
        brush = Brush.radialGradient(listOf(color.copy(alpha = GLOW_ALPHA), Color.Transparent), radius = radius),
        radius = radius,
    )
}

private const val GLOW_ALPHA = 0.35f
private const val FACE_SIZE_RATIO = 0.5f
private const val FACE_GLOW_BLUR = 18f

/** The water's edge: waves for Aquatic, clownfish stripes for Clownfish and a glowing line for Glow. */
@Composable
internal fun PondEdge(appTheme: AppTheme, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val primary = colors.primary
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(EdgeHeight),
    ) {
        when (appTheme) {
            AppTheme.CLOWNFISH -> {
                val band = STRIPE_BAND.toPx()
                var left = 0f
                var orange = true
                while (left < size.width) {
                    drawRect(
                        color = if (orange) KoiOrange else Color.White,
                        topLeft = Offset(left, size.height * 0.4f),
                        size = Size(band, size.height * 0.6f),
                    )
                    left += band
                    orange = !orange
                }
            }
            AppTheme.GLOW -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color.Transparent, primary.copy(alpha = 0.35f))),
                    size = size,
                )
                drawRect(
                    color = primary,
                    topLeft = Offset(0f, size.height - 2.dp.toPx()),
                    size = Size(size.width, 2.dp.toPx()),
                )
            }
            else -> {
                val wave = Path()
                val amplitude = size.height * 0.3f
                wave.moveTo(0f, size.height / 2f)
                var x = 0f
                while (x <= size.width) {
                    wave.lineTo(x, size.height / 2f + sin(x / WAVE_LENGTH.toPx() * 2.0 * PI).toFloat() * amplitude)
                    x += 4.dp.toPx()
                }
                drawPath(wave, primary.copy(alpha = 0.6f), style = Stroke(width = 2.dp.toPx()))
            }
        }
    }
}

private val STRIPE_BAND = 14.dp
private val WAVE_LENGTH = 36.dp

/** Bubbles rising behind a resting fish, for the empty screens of the Aquatic theme. */
@Composable
fun BubblyFish(fish: @Composable () -> Unit) {
    Box(modifier = Modifier.width(96.dp).height(132.dp), contentAlignment = Alignment.BottomCenter) {
        BubbleField(modifier = Modifier.fillMaxSize())
        fish()
    }
}
