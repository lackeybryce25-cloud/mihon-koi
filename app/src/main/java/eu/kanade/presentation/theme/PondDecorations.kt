package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import eu.kanade.domain.nemo.PondDecoration
import eu.kanade.domain.nemo.PondDecorationDensity
import eu.kanade.domain.nemo.PondMaxLevel
import eu.kanade.domain.nemo.decorationBandsFor
import eu.kanade.domain.nemo.decorationScaleFor
import eu.kanade.domain.nemo.decorationSpots
import eu.kanade.domain.nemo.PondSize
import eu.kanade.domain.nemo.decorationsToDraw
import eu.kanade.domain.nemo.pondLevelToShow
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.util.collectAsState

/** The decorations to draw and how many of them, as the pond shows them now. */
internal data class ShownDecorations(val decorations: List<PondDecoration>, val amount: PondDecorationDensity) {
    companion object {
        val None = ShownDecorations(emptyList(), PondDecorationDensity.NORMAL)
    }
}

/**
 * The decorations of the pond, drawn behind its fish. They have no tap handling, so the water under them still feeds.
 * [heightShare] is how much of the pond's height the tallest decoration may take. A wide pond gets the decorations
 * again for every stretch of about a phone's width, and a little larger.
 */
@Composable
internal fun PondDecorations(
    shown: ShownDecorations,
    heightShare: Float,
    modifier: Modifier = Modifier,
) {
    if (shown.decorations.isEmpty()) return

    Canvas(modifier = modifier) {
        val widthDp = size.width / density
        val unit = size.height * heightShare / TALLEST_UNITS * decorationScaleFor(widthDp)
        decorationSpots(shown.decorations, shown.amount, decorationBandsFor(widthDp)).forEach { spot ->
            val resting = if (spot.decoration == PondDecoration.LILY_PAD) SURFACE_LINE else FLOOR_LINE
            val anchor = Offset(size.width * spot.x, size.height * resting)
            drawDecoration(spot.decoration, anchor, unit * spot.size)
        }
    }
}

/** A decoration drawn alone and as large as the canvas allows, for the gallery. */
internal fun DrawScope.drawDecorationSample(decoration: PondDecoration) {
    val unit = minOf(size.height * SAMPLE_FILL / TALLEST_UNITS, size.width * SAMPLE_FILL / decoration.widthUnits())
    val resting = if (decoration == PondDecoration.LILY_PAD) SAMPLE_SURFACE_LINE else SAMPLE_FLOOR_LINE
    drawDecoration(decoration, anchor = Offset(size.width / 2f, size.height * resting), unit = unit)
}

/**
 * Draws [decoration] with its middle over [anchor.x] and its foot on [anchor.y], or for the lily pad the water line,
 * at [unit] pixels for each drawing unit. The drawings share one coordinate space, with the foot near y = 85.
 */
private fun DrawScope.drawDecoration(decoration: PondDecoration, anchor: Offset, unit: Float) {
    translate(anchor.x - decoration.middleX() * unit, anchor.y - decoration.footY() * unit) {
        scale(unit, unit, pivot = Offset.Zero) {
            when (decoration) {
                PondDecoration.PEBBLES -> pebbles()
                PondDecoration.SEAWEED -> seaweed()
                PondDecoration.LILY_PAD -> lilyPad()
                PondDecoration.ROCK_ARCH -> rockArch()
                PondDecoration.CORAL -> coral()
                PondDecoration.LANTERN -> lantern()
                PondDecoration.SUNKEN_SHIP -> sunkenShip()
            }
        }
    }
}

private fun PondDecoration.middleX(): Float = when (this) {
    PondDecoration.SEAWEED, PondDecoration.CORAL -> 76f
    PondDecoration.SUNKEN_SHIP -> 170f
    else -> 80f
}

private fun PondDecoration.footY(): Float = when (this) {
    PondDecoration.LILY_PAD -> 34f
    PondDecoration.LANTERN -> 84f
    PondDecoration.SUNKEN_SHIP -> 96f
    else -> 86f
}

private fun PondDecoration.widthUnits(): Float = when (this) {
    PondDecoration.PEBBLES -> 54f
    PondDecoration.SEAWEED -> 70f
    PondDecoration.LILY_PAD -> 60f
    PondDecoration.ROCK_ARCH -> 84f
    PondDecoration.CORAL -> 84f
    PondDecoration.LANTERN -> 48f
    PondDecoration.SUNKEN_SHIP -> 180f
}

private fun DrawScope.oval(color: Color, centerX: Float, centerY: Float, radiusX: Float, radiusY: Float) {
    drawOval(color, Offset(centerX - radiusX, centerY - radiusY), Size(radiusX * 2f, radiusY * 2f))
}

private fun DrawScope.stroke(color: Color, width: Float, build: Path.() -> Unit) {
    val style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(Path().apply(build), color, style = style)
}

private fun DrawScope.fill(color: Color, build: Path.() -> Unit) {
    drawPath(Path().apply(build), color)
}

private fun DrawScope.pebbles() {
    oval(Color(0xFF9A9A94), 62f, 84f, 12f, 7f)
    oval(Color(0xFFB8B6AC), 82f, 86f, 9f, 5f)
    oval(Color(0xFF8A8A84), 98f, 83f, 7f, 4.5f)
    oval(Color(0xFFC9C7BC), 74f, 79f, 6f, 3.5f)
    oval(Color(0xFFB5B3A8), 60f, 81f, 5f, 2.5f)
}

private fun DrawScope.seaweed() {
    stroke(Color(0xFF3E8E41), 5f) {
        moveTo(46f, 86f)
        cubicTo(38f, 76f, 54f, 66f, 46f, 56f)
        cubicTo(40f, 48f, 48f, 42f, 46f, 36f)
    }
    stroke(Color(0xFF58A94A), 5f) {
        moveTo(66f, 86f)
        cubicTo(74f, 74f, 58f, 64f, 66f, 52f)
        cubicTo(72f, 44f, 64f, 40f, 66f, 34f)
    }
    stroke(Color(0xFF7DBD5C), 4f) {
        moveTo(88f, 86f)
        cubicTo(80f, 76f, 94f, 68f, 88f, 58f)
        cubicTo(84f, 52f, 90f, 48f, 88f, 44f)
    }
    stroke(Color(0xFF3E8E41), 4f) {
        moveTo(108f, 86f)
        cubicTo(114f, 78f, 102f, 72f, 108f, 64f)
    }
}

private fun DrawScope.lilyPad() {
    stroke(Color(0xFF4A8F3C), 2f) {
        moveTo(70f, 40f)
        cubicTo(66f, 56f, 74f, 70f, 68f, 86f)
    }
    // A pad with a notch cut out of its right side
    fill(Color(0xFF5FAE4A)) {
        moveTo(80f, 34f)
        lineTo(106f, 30.7f)
        arcTo(Rect(52f, 25f, 108f, 43f), startAngleDegrees = -21.5f, sweepAngleDegrees = -317f, forceMoveTo = false)
        close()
    }
    drawLine(Color(0xFF3E8E41), Offset(80f, 34f), Offset(56f, 34f), strokeWidth = 0.8f)
    val petal = Color(0xFFF4A9C0)
    drawCircle(petal, 4f, Offset(62f, 27f))
    drawCircle(petal, 4f, Offset(68f, 27f))
    drawCircle(petal, 4f, Offset(65f, 23f))
    drawCircle(Color(0xFFF7D77A), 2.5f, Offset(65f, 26f))
}

private fun DrawScope.rockArch() {
    val arch = Path().apply {
        moveTo(40f, 86f)
        lineTo(40f, 62f)
        quadraticTo(40f, 40f, 80f, 40f)
        quadraticTo(120f, 40f, 120f, 62f)
        lineTo(120f, 86f)
        lineTo(100f, 86f)
        lineTo(100f, 64f)
        quadraticTo(100f, 56f, 80f, 56f)
        quadraticTo(60f, 56f, 60f, 64f)
        lineTo(60f, 86f)
        close()
    }
    drawPath(arch, Color(0xFF8E9197))
    drawPath(arch, Color(0xFF6B6E73), style = Stroke(width = 1f))
    stroke(Color(0xFFB3B6BB), 2f) {
        moveTo(46f, 62f)
        quadraticTo(48f, 46f, 80f, 45f)
    }
    oval(Color(0xFF5E9A4A), 48f, 76f, 5f, 3f)
    oval(Color(0xFF5E9A4A), 108f, 72f, 4f, 2.5f)
}

private fun DrawScope.coral() {
    oval(Color(0xFFF2A07B), 36f, 84f, 9f, 6f)

    val branching = Color(0xFFE8735A)
    stroke(branching, 6f) {
        moveTo(70f, 86f)
        lineTo(70f, 64f)
        moveTo(70f, 72f)
        lineTo(55f, 56f)
        lineTo(52f, 44f)
        moveTo(70f, 64f)
        lineTo(70f, 42f)
        moveTo(70f, 68f)
        lineTo(86f, 54f)
        lineTo(90f, 42f)
    }
    drawCircle(branching, 4f, Offset(52f, 42f))
    drawCircle(branching, 4f, Offset(70f, 40f))
    drawCircle(branching, 4f, Offset(90f, 40f))

    val small = Color(0xFFD4537E)
    stroke(small, 5f) {
        moveTo(106f, 86f)
        lineTo(106f, 70f)
        lineTo(98f, 60f)
        moveTo(106f, 74f)
        lineTo(116f, 62f)
    }
    drawCircle(small, 3.5f, Offset(98f, 58f))
    drawCircle(small, 3.5f, Offset(116f, 60f))
}

private fun DrawScope.lantern() {
    val stone = Color(0xFF9C9C95)
    val roof = Color(0xFF6F7074)
    drawCircle(Color(0xFFFFD76A).copy(alpha = 0.22f), 20f, Offset(80f, 54f))
    drawRect(Color(0xFF8F8F89), Offset(64f, 76f), Size(32f, 8f))
    drawRect(stone, Offset(74f, 62f), Size(12f, 14f))
    drawRect(Color(0xFFA9A9A2), Offset(66f, 46f), Size(28f, 16f))
    drawRect(Color(0xFFFFD76A), Offset(72f, 50f), Size(16f, 8f))
    fill(roof) {
        moveTo(58f, 47f)
        lineTo(80f, 33f)
        lineTo(102f, 47f)
        close()
    }
    drawCircle(roof, 3f, Offset(80f, 31f))
}

private fun DrawScope.sunkenShip() {
    val wood = Color(0xFF5C3D22)
    rotate(degrees = -7f, pivot = Offset(170f, 80f)) {
        drawRect(wood, Offset(166f, 24f), Size(6f, 42f))
        val sail = Path().apply {
            moveTo(172f, 26f)
            lineTo(214f, 32f)
            lineTo(210f, 40f)
            lineTo(214f, 48f)
            lineTo(208f, 58f)
            lineTo(172f, 56f)
            close()
        }
        drawPath(sail, Color(0xFFE9E2CE))
        drawPath(sail, Color(0xFFB9B19A), style = Stroke(width = 1f))
        fill(Color(0xFF7A5230)) {
            moveTo(96f, 64f)
            lineTo(244f, 64f)
            lineTo(226f, 90f)
            lineTo(114f, 90f)
            close()
        }
        stroke(wood, 3f) {
            moveTo(244f, 64f)
            lineTo(266f, 56f)
        }
        stroke(wood, 1f) {
            moveTo(104f, 72f)
            lineTo(236f, 72f)
            moveTo(110f, 80f)
            lineTo(230f, 80f)
        }
        listOf(130f, 160f, 190f).forEach { x ->
            drawCircle(Color(0xFF9FD3E6), 4f, Offset(x, 76f))
            drawCircle(Color(0xFF4A3018), 4f, Offset(x, 76f), style = Stroke(width = 1f))
        }
    }
    // Sand over the keel, so the ship looks half buried
    fill(Color(0xFFE8D9A8)) {
        moveTo(104f, 92f)
        quadraticTo(170f, 80f, 236f, 92f)
        lineTo(236f, 96f)
        lineTo(104f, 96f)
        close()
    }
}

/** The decorations to draw now, which is none with the switch off, and the same in every pond. */
@Composable
internal fun rememberPondDecorations(size: PondSize): ShownDecorations {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val switchedOn by preferences.pondDecorations.collectAsState()
    val hidden by preferences.hiddenPondDecorations.collectAsState()
    val amount by preferences.pondDecorationDensity.collectAsState()
    val level = rememberPondLevel(announce = switchedOn)

    return remember(level, switchedOn, hidden, amount, size) {
        val drawn = if (switchedOn) decorationsToDraw(level, hidden, size.decorationCap) else emptyList()
        ShownDecorations(drawn, amount)
    }
}

/**
 * The pond's level, from the highest level saved at once and checked against the chapters read each time the app comes
 * back. The level is counted even with [announce] off, which only decides whether a rise says so.
 */
@Composable
internal fun rememberPondLevel(announce: Boolean): Int {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val saved by preferences.pondLevel.collectAsState()
    val announcing by rememberUpdatedState(announce)

    var resumes by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumes++ }
    LaunchedEffect(resumes) {
        if (resumes > 0) raisePondLevel(context, announcing)
    }

    return saved.coerceIn(1, PondMaxLevel)
}

/** The chapters read across the library, counting each title once like the Statistics screen does. Null if unread. */
internal suspend fun readLifetimeChapters(context: Context): Int? = withContext(Dispatchers.IO) {
    // The level is only decoration, so a library that can't be read just means it stays where it was
    try {
        context.appGraph.getLibraryManga.await().distinctBy { it.id }.sumOf { it.readCount }.toInt()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        context.logcat(LogPriority.ERROR, e) { "Could not count the chapters read for the pond level" }
        null
    }
}

/** Saves a higher pond level when the chapters read reach one, and says so when a level was already saved. */
private suspend fun raisePondLevel(context: Context, announce: Boolean) {
    // Each library page has a pond, and a count of the whole library is not cheap, so it is not repeated at once
    val now = System.currentTimeMillis()
    if (now - lastLevelCheckMillis < LEVEL_CHECK_GAP_MILLIS) return
    lastLevelCheckMillis = now

    val chapters = readLifetimeChapters(context)
    if (chapters == null) {
        lastLevelCheckMillis = 0L
        return
    }

    val preferences = context.appGraph.nemoPreferences
    val saved = preferences.pondLevel.get()
    val reached = pondLevelToShow(chapters, saved)
    if (reached == saved) return

    preferences.pondLevel.set(reached)
    if (announce && saved > 0) {
        withContext(Dispatchers.Main) { context.toast(context.stringResource(MR.strings.pond_level_up, reached)) }
    }
}

private var lastLevelCheckMillis = 0L
private const val LEVEL_CHECK_GAP_MILLIS = 60_000L

// The tallest drawing is about this many units, so a share of the pond's height turns into a size for all of them
private const val TALLEST_UNITS = 60f

// Where the foot of a decoration and the pad sit, as a share of the pond's height
private const val FLOOR_LINE = 0.97f
private const val SURFACE_LINE = 0.2f

private const val SAMPLE_FILL = 0.85f
private const val SAMPLE_FLOOR_LINE = 0.92f
private const val SAMPLE_SURFACE_LINE = 0.5f

internal const val LIVING_POND_DECORATION_SHARE = 0.16f
internal const val AQUARIUM_DECORATION_SHARE = 0.28f
