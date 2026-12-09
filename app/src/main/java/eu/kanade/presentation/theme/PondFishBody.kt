package eu.kanade.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import eu.kanade.domain.nemo.PondPatterns
import eu.kanade.domain.nemo.PondSpec
import eu.kanade.domain.nemo.PondStage
import eu.kanade.domain.nemo.PondTraits
import eu.kanade.domain.nemo.pondFraction
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat

/**
 * A fish ready to draw at its life [stage]: its species, where its parts go and its parsed shapes, worked out once per
 * fish.
 */
internal class PondFishLayout(spec: PondSpec, val stage: PondStage) {
    val art = PondCatalog.artFor(spec.species)
    private val whiskerPaths = if (stage == PondStage.ELDER) whiskersAt(art.mouth) else emptyList()
    val geometry = PondFishGeometry(
        art = art,
        traits = spec.traits.at(stage),
        tail = PondCatalog.tailFor(spec.tail),
        extras = whiskerPaths,
    )
    val pattern = patternShapes(spec.pattern, spec.patternSeed, art)

    init {
        if (spec.pattern !in PondPatterns.all) {
            logcat(LogPriority.DEBUG) { "No pond pattern for ${spec.pattern}, leaving the fish plain" }
        }
    }

    val whiskers = whiskerPaths.map(::parsePath)
    val body = parsePath(art.body)
    val tail = parsePath(geometry.tail)
    val backFins = art.fins.filterNot { it.front }.map { it to parsePath(it.path) }
    val frontFins = art.fins.filter { it.front }.map { it to parsePath(it.path) }
}

private fun parsePath(path: String): Path = PathParser().parsePathString(path).toPath()

/** Two whiskers curling down from [mouth]. */
internal fun whiskersAt(mouth: PondAnchor): List<String> {
    val x = mouth.x
    val y = mouth.y
    return listOf(
        "M${x + 2f},${y + 1f} Q${x - 5f},${y + 6f} ${x - 1f},${y + 13f}",
        "M${x + 3f},${y + 2f} Q$x,${y + 7f} ${x + 4f},${y + 11f}",
    )
}

/**
 * The body of a pond fish: its tail and fins, its outline in [bodyColor] with its bands and pattern, and its eye. A
 * [caughtUp] title gets a gold tail and fins, and an elder a silver tail and whiskers. A [ghost] has a thin pale
 * outline and a tail that fades away.
 */
@Composable
internal fun PondFishBody(
    layout: PondFishLayout,
    bodyColor: Color,
    eyeColor: Color,
    stripeColor: Color,
    caughtUp: Boolean,
    modifier: Modifier = Modifier,
    ghost: Boolean = false,
) {
    val art = layout.art
    val geometry = layout.geometry
    val traits = geometry.traits

    Canvas(modifier = modifier.aspectRatio(POND_FISH_WIDTH / POND_FISH_HEIGHT)) {
        val finColor = if (caughtUp) Gold else bodyColor
        val frontFinColor = if (caughtUp) Gold else lerp(bodyColor, Color.Black, FRONT_FIN_SHADE)
        val tailColor = when {
            caughtUp -> Gold
            layout.stage == PondStage.ELDER -> Silver
            else -> bodyColor
        }
        val bellyColor = lerp(bodyColor, Color.White, BELLY_LIGHT)
        scale(size.width / POND_FISH_WIDTH, pivot = Offset.Zero) {
            translate(geometry.offset.x, geometry.offset.y) {
                scale(geometry.fit, pivot = Offset.Zero) {
                    translate(geometry.tailRoot.x, geometry.tailRoot.y) {
                        scale(geometry.tailScaleX, geometry.tailScaleY, pivot = Offset.Zero) {
                            if (ghost) {
                                val reach = layout.tail.getBounds()
                                val fade = Brush.horizontalGradient(
                                    colors = listOf(tailColor, tailColor.copy(alpha = 0f)),
                                    startX = reach.left,
                                    endX = reach.right,
                                )
                                drawPath(layout.tail, fade)
                            } else {
                                drawPath(layout.tail, tailColor)
                            }
                        }
                    }
                    scale(traits.length, traits.fatness, pivot = StretchCenter) {
                        layout.backFins.forEach { (fin, path) ->
                            scale(traits.finSize, pivot = Offset(fin.pivot.x, fin.pivot.y)) {
                                drawPath(path, finColor)
                            }
                        }
                        drawPath(layout.body, bodyColor)
                        if (ghost) drawPath(layout.body, GhostLine, style = GhostStroke)
                        clipPath(layout.body) {
                            art.stripes.forEach { (left, width) ->
                                val band = Size(width, POND_FISH_HEIGHT)
                                drawRect(stripeColor, topLeft = Offset(left, 0f), size = band)
                            }
                            layout.pattern.forEach { shape ->
                                val color = if (shape.light) bellyColor else stripeColor
                                if (shape.oval) {
                                    drawOval(color, topLeft = shape.topLeft, size = shape.size)
                                } else {
                                    drawRect(color, topLeft = shape.topLeft, size = shape.size)
                                }
                            }
                        }
                        layout.frontFins.forEach { (fin, path) ->
                            scale(traits.finSize, pivot = Offset(fin.pivot.x, fin.pivot.y)) {
                                drawPath(path, frontFinColor)
                            }
                        }
                        drawCircle(
                            color = eyeColor,
                            radius = art.eyeRadius * traits.eyeSize,
                            center = Offset(art.eye.x, art.eye.y),
                        )
                        layout.whiskers.forEach { whisker ->
                            drawPath(whisker, eyeColor, style = WhiskerStroke)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Where the parts of a fish go once its [traits] stretch it, in its 120 by 80 box. The whole fish is shrunk if it has
 * to be, so a long tail or big fins never stick out of the box and get cut off.
 */
internal class PondFishGeometry(
    val art: PondSpeciesArt,
    val traits: PondTraits,
    val tail: String,
    /** Other paths on the body, such as whiskers, that the box must also hold. */
    extras: List<String> = emptyList(),
) {
    /** Where the tail starts, inside the shrunk fish. */
    val tailRoot: Offset = stretch(art.tailRoot)
    val tailScaleX = art.tailScale * traits.tailLength
    val tailScaleY = art.tailScale * traits.fatness

    /** Everything the fish covers, before it is shrunk to fit. */
    val extent: Rect
    val fit: Float
    val offset: Offset

    init {
        var covered = stretch(pathBounds(art.body))
        extras.forEach { extra -> covered = covered.union(stretch(pathBounds(extra))) }
        art.fins.forEach { fin ->
            val grown = pathBounds(fin.path).scaledAround(fin.pivot.x, fin.pivot.y, traits.finSize, traits.finSize)
            covered = covered.union(stretch(grown))
        }
        val tailBounds = pathBounds(tail)
        covered = covered.union(
            Rect(
                left = tailRoot.x + tailBounds.left * tailScaleX,
                top = tailRoot.y + tailBounds.top * tailScaleY,
                right = tailRoot.x + tailBounds.right * tailScaleX,
                bottom = tailRoot.y + tailBounds.bottom * tailScaleY,
            ),
        )
        extent = covered
        fit = minOf(
            1f,
            (POND_FISH_WIDTH - 2 * FIT_MARGIN) / covered.width,
            (POND_FISH_HEIGHT - 2 * FIT_MARGIN) / covered.height,
        )
        offset = Offset(
            (POND_FISH_WIDTH - covered.width * fit) / 2f - covered.left * fit,
            (POND_FISH_HEIGHT - covered.height * fit) / 2f - covered.top * fit,
        )
    }

    /** Where [anchor] on the species' drawing ends up in the fish's box. */
    fun place(anchor: PondAnchor): Offset {
        val stretched = stretch(anchor)
        return Offset(offset.x + stretched.x * fit, offset.y + stretched.y * fit)
    }

    private fun stretch(anchor: PondAnchor): Offset = Offset(
        StretchCenter.x + (anchor.x - StretchCenter.x) * traits.length,
        StretchCenter.y + (anchor.y - StretchCenter.y) * traits.fatness,
    )

    private fun stretch(rect: Rect): Rect {
        return rect.scaledAround(StretchCenter.x, StretchCenter.y, traits.length, traits.fatness)
    }
}

private fun Rect.scaledAround(x: Float, y: Float, scaleX: Float, scaleY: Float) = Rect(
    left = x + (left - x) * scaleX,
    top = y + (top - y) * scaleY,
    right = x + (right - x) * scaleX,
    bottom = y + (bottom - y) * scaleY,
)

private fun Rect.union(other: Rect) = Rect(
    left = minOf(left, other.left),
    top = minOf(top, other.top),
    right = maxOf(right, other.right),
    bottom = maxOf(bottom, other.bottom),
)

/** The box around every point of [path], which only uses absolute commands, read straight from its numbers. */
internal fun pathBounds(path: String): Rect {
    val numbers = PathNumber.findAll(path).map { it.value.toFloat() }.toList()
    val xs = numbers.filterIndexed { index, _ -> index % 2 == 0 }
    val ys = numbers.filterIndexed { index, _ -> index % 2 == 1 }
    return Rect(left = xs.min(), top = ys.min(), right = xs.max(), bottom = ys.max())
}

private val PathNumber = Regex("""-?\d+(?:\.\d+)?""")

/** A patch, speckle or band of a pattern, in the units of the species' drawing. [light] ones use a paler body color. */
internal data class PondPatternShape(val oval: Boolean, val topLeft: Offset, val size: Size, val light: Boolean = false)

/** The shapes of [pattern] on [art], placed by [seed] so the same fish always gets the same patches. */
internal fun patternShapes(pattern: String, seed: Long, art: PondSpeciesArt): List<PondPatternShape> {
    val bounds = pathBounds(art.body)
    val left = bounds.left
    val top = bounds.top
    val width = bounds.width
    val height = bounds.height
    fun fraction(shape: Int, part: Int) = pondFraction(seed, (shape * PART_SALT + part).toLong())
    fun oval(centerX: Float, centerY: Float, radiusX: Float, radiusY: Float) = PondPatternShape(
        oval = true,
        topLeft = Offset(centerX - radiusX, centerY - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f),
    )
    fun rect(x: Float, y: Float, rectWidth: Float, rectHeight: Float, light: Boolean = false) = PondPatternShape(
        oval = false,
        topLeft = Offset(x, y),
        size = Size(rectWidth, rectHeight),
        light = light,
    )

    return when (pattern) {
        PondPatterns.NONE -> emptyList()
        PondPatterns.PATCHES -> List(PATCHES) { index ->
            oval(
                centerX = left + width * (0.2f + 0.6f * fraction(index, 0)),
                centerY = top + height * (0.25f + 0.5f * fraction(index, 1)),
                radiusX = width * (0.1f + 0.08f * fraction(index, 2)),
                radiusY = height * (0.14f + 0.1f * fraction(index, 3)),
            )
        }
        PondPatterns.SPECKLES -> List(SPECKLES) { index ->
            val radius = 1.6f + fraction(index, 2)
            oval(
                centerX = left + width * (0.15f + 0.75f * fraction(index, 0)),
                centerY = top + height * (0.15f + 0.7f * fraction(index, 1)),
                radiusX = radius,
                radiusY = radius,
            )
        }
        PondPatterns.HEAD_DOT -> listOf(oval(art.headTop.x + 4f, art.headTop.y + 7f, HEAD_DOT, HEAD_DOT))
        PondPatterns.SPLIT -> {
            val start = left + width * (0.45f + 0.15f * fraction(0, 0))
            listOf(rect(start, top, bounds.right - start, height))
        }
        PondPatterns.BANDS -> listOf(0.36f, 0.62f).map { at -> rect(left + width * at, top, width * 0.08f, height) }
        PondPatterns.SADDLE -> listOf(rect(left, top, width, height * 0.36f))
        PondPatterns.BELLY -> listOf(rect(left, top + height * 0.62f, width, height * 0.38f, light = true))
        else -> emptyList()
    }
}

/** The point fish are stretched around, the middle of their box. */
private val StretchCenter = Offset(POND_FISH_WIDTH / 2f, POND_FISH_HEIGHT / 2f)

private val Gold = Color(0xFFF4C430)
private val Silver = Color(0xFFC9CED6)
private val WhiskerStroke = Stroke(width = 1.2f, cap = StrokeCap.Round)
private val GhostLine = Color(0xFFE6DBFF)
private val GhostStroke = Stroke(width = 2.4f)

private const val FIT_MARGIN = 2f
private const val FRONT_FIN_SHADE = 0.12f
private const val BELLY_LIGHT = 0.55f
private const val PART_SALT = 31
private const val PATCHES = 3
private const val SPECKLES = 9
private const val HEAD_DOT = 6f
