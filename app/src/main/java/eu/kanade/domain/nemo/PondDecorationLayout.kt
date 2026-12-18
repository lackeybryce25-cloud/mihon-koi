package eu.kanade.domain.nemo

import kotlin.math.roundToInt

/** How many of the unlocked decorations the pond draws. */
enum class PondDecorationDensity {
    /** One of each across the whole pond, however wide it is. */
    LIGHT,

    /** One of each for every stretch of about 360dp, so a wide pond is as full as a phone's. */
    NORMAL,

    /** As [NORMAL], with a small cluster of the decorations that grow in groups. */
    LUSH,
}

/** The colors the decorations are drawn in. */
enum class PondDecorationTint {
    /** The colors each decoration was drawn in. */
    NATURAL,

    /** The natural colors with the theme's own color washed over them, so the pond matches the app. */
    THEMED,

    /** The natural colors with half their strength, so the decorations stay in the background. */
    SOFT,
}

/** Where one drawing of a decoration goes: [x] across the pond from 0 to 1, and its [size] next to the usual one. */
data class DecorationSpot(val decoration: PondDecoration, val x: Float, val size: Float)

/** The number of stretches of about 360dp that a pond [widthDp] wide is drawn in, from 1. */
fun decorationBandsFor(widthDp: Float): Int = (widthDp / BAND_DP).roundToInt().coerceIn(1, MAX_BANDS)

/** How much larger than usual the decorations are on a pond [widthDp] wide, which is none up to a phone's width. */
fun decorationScaleFor(widthDp: Float): Float {
    return 1f + MAX_WIDTH_GROWTH * ((widthDp - BAND_DP) / BAND_DP).coerceIn(0f, 1f)
}

/**
 * Every drawing of [decorations] for a pond made of [bands] stretches. Each stretch has the same decorations in the
 * same slots, and every second stretch is mirrored so a wide pond does not repeat itself. [PondDecorationDensity.LUSH]
 * adds smaller copies beside the decorations that grow in groups. The slots are fixed, so nothing moves when a
 * decoration is hidden or the pond is redrawn.
 */
fun decorationSpots(
    decorations: List<PondDecoration>,
    amount: PondDecorationDensity,
    bands: Int,
): List<DecorationSpot> {
    val stretches = if (amount == PondDecorationDensity.LIGHT) 1 else bands.coerceIn(1, MAX_BANDS)

    return buildList {
        repeat(stretches) { stretch ->
            val mirrored = stretch % 2 == 1
            decorations.forEach { decoration ->
                val copies = if (amount == PondDecorationDensity.LUSH) decoration.lushCopies() else 1
                repeat(copies) { copy ->
                    val neighbour = Neighbours.getOrNull(copy - 1)
                    val slot = decoration.slot + (neighbour?.shift ?: 0f)
                    val inStretch = (if (mirrored) 1f - slot else slot).coerceIn(EDGE, 1f - EDGE)
                    add(DecorationSpot(decoration, (stretch + inStretch) / stretches, neighbour?.size ?: 1f))
                }
            }
        }
    }
}

/** A copy that stands beside the first: [shift] across a stretch, from -1 to 1, and its [size] next to the first. */
private data class Neighbour(val shift: Float, val size: Float)

private val Neighbours = listOf(
    Neighbour(shift = -0.07f, size = 0.8f),
    Neighbour(shift = 0.07f, size = 0.7f),
    Neighbour(shift = -0.13f, size = 0.6f),
)

private fun PondDecoration.lushCopies(): Int = when (this) {
    PondDecoration.PEBBLES -> 4
    PondDecoration.SEAWEED, PondDecoration.LILY_PAD, PondDecoration.LOTUS, PondDecoration.CORAL -> 3
    PondDecoration.LANTERN -> 2
    PondDecoration.ROCK_ARCH,
    PondDecoration.SUNKEN_SHIP,
    PondDecoration.DRIFTWOOD,
    PondDecoration.TREASURE_CHEST,
    -> 1
}

private const val BAND_DP = 360f
private const val MAX_BANDS = 4
private const val MAX_WIDTH_GROWTH = 0.2f
private const val EDGE = 0.05f
