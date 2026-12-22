package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import eu.kanade.domain.nemo.DecorationSpot
import eu.kanade.domain.nemo.PondDecoration
import eu.kanade.domain.nemo.PondDecorationDensity
import eu.kanade.domain.nemo.PondDecorationTint
import eu.kanade.domain.nemo.PondMaxLevel
import eu.kanade.domain.nemo.PondSize
import eu.kanade.domain.nemo.decorationBandsFor
import eu.kanade.domain.nemo.decorationScaleFor
import eu.kanade.domain.nemo.decorationSpots
import eu.kanade.domain.nemo.decorationsToDraw
import eu.kanade.domain.nemo.movedTo
import eu.kanade.domain.nemo.parseDecorationPlaces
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
internal data class ShownDecorations(
    val decorations: List<PondDecoration>,
    val amount: PondDecorationDensity,
    val tint: PondDecorationTint = PondDecorationTint.NATURAL,
    val places: Map<String, Float> = emptyMap(),
) {
    companion object {
        val None = ShownDecorations(emptyList(), PondDecorationDensity.NORMAL)
    }
}

/**
 * The decorations of the pond, drawn behind its fish, with the one [mover] holds lifted off its place. They have no
 * touch handling of their own, which is [movableDecorations], so the water under them still feeds. [heightShare] is
 * how much of the pond's height the tallest decoration may take. A wide pond gets the decorations again for every
 * stretch of about a phone's width, and a little larger.
 */
@Composable
internal fun PondDecorations(
    shown: ShownDecorations,
    heightShare: Float,
    mover: DecorationMover,
    modifier: Modifier = Modifier,
) {
    if (shown.decorations.isEmpty()) return

    val filter = tintFilter(shown.tint, MaterialTheme.colorScheme.primary)
    Canvas(modifier = modifier) {
        val held = mover.held
        val placed = placeDecorations(shown, heightShare, size, density, held)
        drawWithFilter(filter) {
            placed.forEach { (spot, anchor, unit) ->
                if (held?.lifted == true && held.key == spot.key) {
                    val lifted = anchor.copy(y = anchor.y - size.height * LIFT_SHARE)
                    drawDecoration(spot.decoration, lifted, unit * LIFTED_SIZE, spot.flipped)
                } else {
                    drawDecoration(spot.decoration, anchor, unit, spot.flipped)
                }
            }
        }
    }
}

/** A drawing of a decoration in a pond, standing on or floating at [anchor], at [unit] pixels a drawing unit. */
internal data class PlacedDecoration(val spot: DecorationSpot, val anchor: Offset, val unit: Float) {

    /** Roughly what the drawing covers. */
    val bounds: Rect
        get() {
            val halfWidth = spot.decoration.widthUnits() * unit / 2f
            return Rect(
                left = anchor.x - halfWidth,
                top = anchor.y - spot.decoration.unitsAbove() * unit,
                right = anchor.x + halfWidth,
                bottom = anchor.y + if (spot.decoration.onSurface) FLOATING_DEPTH_UNITS * unit else 0f,
            )
        }
}

/** Every decoration of a pond of [size] pixels, in the order they are drawn, with [held] where it is held. */
internal fun placeDecorations(
    shown: ShownDecorations,
    heightShare: Float,
    size: Size,
    density: Float,
    held: HeldDecoration?,
): List<PlacedDecoration> {
    val widthDp = size.width / density
    val unit = size.height * heightShare / TALLEST_UNITS * decorationScaleFor(widthDp)
    val places = if (held == null) shown.places else shown.places + (held.key to held.x)
    return decorationSpots(shown.decorations, shown.amount, decorationBandsFor(widthDp))
        .movedTo(places)
        .map { spot ->
            val resting = if (spot.decoration.onSurface) SURFACE_LINE else FLOOR_LINE
            PlacedDecoration(spot, Offset(size.width * spot.x, size.height * resting), unit * spot.size)
        }
}

/** The decoration at [touch] or within [reach] pixels of it, the one with the nearest middle where some overlap. */
internal fun List<PlacedDecoration>.decorationAt(touch: Offset, reach: Float): PlacedDecoration? {
    return filter { it.bounds.inflate(reach).contains(touch) }
        .minByOrNull { (it.bounds.center - touch).getDistance() }
}

private fun tintFilter(tint: PondDecorationTint, themeColor: Color): ColorFilter? = when (tint) {
    PondDecorationTint.NATURAL -> null
    PondDecorationTint.THEMED -> ColorFilter.tint(themeColor.copy(alpha = THEMED_STRENGTH), BlendMode.SrcAtop)
    PondDecorationTint.SOFT -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(SOFT_SATURATION) })
}

/** Draws [content] through [filter] together, so the colors change once for the whole decoration layer. */
private fun DrawScope.drawWithFilter(filter: ColorFilter?, content: DrawScope.() -> Unit) {
    if (filter == null) {
        content()
        return
    }

    drawIntoCanvas { canvas ->
        val paint = Paint().apply { colorFilter = filter }
        canvas.saveLayer(Rect(Offset.Zero, size), paint)
        content()
        canvas.restore()
    }
}

/** A decoration drawn alone and as large as the canvas allows, for the gallery. */
internal fun DrawScope.drawDecorationSample(decoration: PondDecoration) {
    val unit = minOf(size.height * SAMPLE_FILL / TALLEST_UNITS, size.width * SAMPLE_FILL / decoration.widthUnits())
    val resting = if (decoration.onSurface) SAMPLE_SURFACE_LINE else SAMPLE_FLOOR_LINE
    drawDecoration(decoration, anchor = Offset(size.width / 2f, size.height * resting), unit = unit)
}

/**
 * Draws [decoration] with its middle over [anchor.x] and its foot on [anchor.y], or for the lily pad the water line,
 * at [unit] pixels for each drawing unit. The drawings share one coordinate space, with the foot near y = 85.
 */
private fun DrawScope.drawDecoration(
    decoration: PondDecoration,
    anchor: Offset,
    unit: Float,
    flipped: Boolean = false,
) {
    translate(anchor.x, anchor.y) {
        scale(if (flipped) -unit else unit, unit, pivot = Offset.Zero) {
            translate(-decoration.middleX(), -decoration.footY()) {
                when (decoration) {
                    PondDecoration.PEBBLES -> pebbles()
                    PondDecoration.SEAWEED -> seaweed()
                    PondDecoration.DRIFTWOOD -> driftwood()
                    PondDecoration.LILY_PAD -> lilyPad()
                    PondDecoration.LOTUS -> lotus()
                    PondDecoration.ROCK_ARCH -> rockArch()
                    PondDecoration.TREASURE_CHEST -> treasureChest()
                    PondDecoration.CORAL -> coral()
                    PondDecoration.LANTERN -> lantern()
                    PondDecoration.SUNKEN_SHIP -> sunkenShip()
                }
            }
        }
    }
}

private fun PondDecoration.middleX(): Float = when (this) {
    PondDecoration.SEAWEED, PondDecoration.CORAL -> 76f
    PondDecoration.SUNKEN_SHIP -> 170f
    PondDecoration.DRIFTWOOD -> 82f
    else -> 80f
}

private fun PondDecoration.footY(): Float = when (this) {
    PondDecoration.LILY_PAD, PondDecoration.LOTUS -> 34f
    PondDecoration.LANTERN -> 84f
    PondDecoration.SUNKEN_SHIP -> 96f
    else -> 86f
}

private fun PondDecoration.widthUnits(): Float = when (this) {
    PondDecoration.PEBBLES -> 54f
    PondDecoration.SEAWEED -> 70f
    PondDecoration.DRIFTWOOD -> 108f
    PondDecoration.LILY_PAD -> 60f
    PondDecoration.LOTUS -> 64f
    PondDecoration.ROCK_ARCH -> 84f
    PondDecoration.TREASURE_CHEST -> 72f
    PondDecoration.CORAL -> 84f
    PondDecoration.LANTERN -> 48f
    PondDecoration.SUNKEN_SHIP -> 180f
}

/** How far the drawing reaches above its foot, or for a floating one above the water line. */
private fun PondDecoration.unitsAbove(): Float = when (this) {
    PondDecoration.PEBBLES -> 11f
    PondDecoration.SEAWEED -> 52f
    PondDecoration.DRIFTWOOD -> 41f
    PondDecoration.LILY_PAD -> 15f
    PondDecoration.LOTUS -> 28f
    PondDecoration.ROCK_ARCH -> 46f
    PondDecoration.TREASURE_CHEST -> 36f
    PondDecoration.CORAL -> 50f
    PondDecoration.LANTERN -> 56f
    PondDecoration.SUNKEN_SHIP -> 72f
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

private fun DrawScope.driftwood() {
    val bark = Color(0xFF8B6B4A)
    fill(bark) {
        moveTo(30f, 84f)
        quadraticTo(34f, 74f, 52f, 72f)
        lineTo(118f, 70f)
        quadraticTo(132f, 72f, 134f, 82f)
        lineTo(130f, 86f)
        lineTo(36f, 86f)
        close()
    }
    stroke(Color(0xFF6F5238), 5f) {
        moveTo(96f, 72f)
        lineTo(104f, 56f)
        lineTo(112f, 50f)
        moveTo(104f, 56f)
        lineTo(98f, 46f)
    }
    stroke(Color(0xFF6F5238), 1f) {
        moveTo(46f, 78f)
        lineTo(84f, 77f)
        moveTo(58f, 83f)
        lineTo(112f, 82f)
    }
    oval(Color(0xFFC9AA7C), 132f, 80f, 3.5f, 5f)
    oval(Color(0xFF5E9A4A), 78f, 71f, 11f, 2.5f)
    oval(Color(0xFF5E9A4A), 50f, 73f, 6f, 2f)
}

private fun DrawScope.lotus() {
    stroke(Color(0xFF3F7F4A), 2f) {
        moveTo(80f, 38f)
        cubicTo(76f, 54f, 84f, 70f, 80f, 86f)
    }
    oval(Color(0xFF5FAE4A), 56f, 36f, 10f, 3f)
    oval(Color(0xFF4F9D58), 82f, 35f, 24f, 5f)
    val outer = Color(0xFFF6C1D9)
    fill(outer) {
        moveTo(80f, 32f)
        quadraticTo(66f, 24f, 64f, 12f)
        quadraticTo(78f, 16f, 80f, 32f)
    }
    fill(outer) {
        moveTo(80f, 32f)
        quadraticTo(94f, 24f, 96f, 12f)
        quadraticTo(82f, 16f, 80f, 32f)
    }
    fill(Color(0xFFF28BB0)) {
        moveTo(80f, 32f)
        quadraticTo(72f, 18f, 80f, 6f)
        quadraticTo(88f, 18f, 80f, 32f)
    }
    drawCircle(Color(0xFFF7D77A), 2.5f, Offset(80f, 31f))
}

private fun DrawScope.treasureChest() {
    val gold = Color(0xFFD4A93C)
    drawRect(Color(0xFF8A5A2B), Offset(56f, 64f), Size(48f, 22f))
    fill(Color(0xFF9C6A34)) {
        moveTo(56f, 64f)
        quadraticTo(56f, 50f, 80f, 50f)
        quadraticTo(104f, 50f, 104f, 64f)
        close()
    }
    drawRect(gold, Offset(56f, 62f), Size(48f, 4f))
    drawRect(gold, Offset(62f, 56f), Size(4f, 30f))
    drawRect(gold, Offset(94f, 56f), Size(4f, 30f))
    drawRect(gold, Offset(75f, 60f), Size(10f, 10f))
    drawCircle(Color(0xFF4A3018), 1.6f, Offset(80f, 65f))
    oval(gold, 110f, 84f, 4f, 2f)
    oval(Color(0xFFE8C45A), 117f, 85f, 3f, 1.8f)
    oval(gold, 108f, 86f, 3f, 1.5f)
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
    val tint by preferences.pondDecorationTint.collectAsState()
    val savedPlaces by preferences.pondDecorationPlaces.collectAsState()
    val level = rememberPondLevel(announce = switchedOn)

    return remember(level, switchedOn, hidden, amount, tint, savedPlaces, size) {
        val drawn = if (switchedOn) decorationsToDraw(level, hidden, size.decorationCap) else emptyList()
        ShownDecorations(drawn, amount, tint, parseDecorationPlaces(savedPlaces))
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
private const val THEMED_STRENGTH = 0.4f
private const val SOFT_SATURATION = 0.5f

// Where the foot of a decoration and the pad sit, as a share of the pond's height
private const val FLOOR_LINE = 0.97f
private const val SURFACE_LINE = 0.2f

private const val FLOATING_DEPTH_UNITS = 9f
private const val LIFT_SHARE = 0.04f
private const val LIFTED_SIZE = 1.12f

private const val SAMPLE_FILL = 0.85f
private const val SAMPLE_FLOOR_LINE = 0.92f
private const val SAMPLE_SURFACE_LINE = 0.5f

internal const val LIVING_POND_DECORATION_SHARE = 0.16f
internal const val AQUARIUM_DECORATION_SHARE = 0.28f
