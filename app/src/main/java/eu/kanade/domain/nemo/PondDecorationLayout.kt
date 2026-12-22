package eu.kanade.domain.nemo

import kotlin.math.roundToInt

/** How many of the unlocked decorations the pond draws. */
enum class PondDecorationDensity {
    /** None. The pond level keeps counting. */
    OFF,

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

/**
 * Where one drawing of a decoration goes: [x] across the pond from 0 to 1, its [size] next to the usual one, and
 * whether it is drawn [flipped] left to right. It is the drawing number [copy] of the decoration in its [stretch].
 */
data class DecorationSpot(
    val decoration: PondDecoration,
    val x: Float,
    val size: Float,
    val flipped: Boolean = false,
    val stretch: Int = 0,
    val copy: Int = 0,
) {
    /** What the place the user moved this drawing to is saved under. */
    val key: String get() = "${decoration.name}:$stretch:$copy"
}

/** The number of stretches of about 360dp that a pond [widthDp] wide is drawn in, from 1. */
fun decorationBandsFor(widthDp: Float): Int = (widthDp / BAND_DP).roundToInt().coerceIn(1, MAX_BANDS)

/** How much larger than usual the decorations are on a pond [widthDp] wide, which is none up to a phone's width. */
fun decorationScaleFor(widthDp: Float): Float {
    return 1f + MAX_WIDTH_GROWTH * ((widthDp - BAND_DP) / BAND_DP).coerceIn(0f, 1f)
}

/**
 * Every drawing of [decorations] for a pond made of [bands] stretches. The first stretch has every decoration at its
 * slot. The others are mirrored across the pond and each decoration in them is nudged, resized and flipped a little
 * differently, and the ones that stand alone are left out of some stretches, so a wide pond does not repeat itself.
 * [PondDecorationDensity.LUSH] adds smaller copies beside the decorations that grow in groups, each varied the same
 * way. Nothing is random: the same decoration in the same stretch is always laid out the same, so nothing moves when
 * a decoration is hidden or the pond is redrawn.
 */
fun decorationSpots(
    decorations: List<PondDecoration>,
    amount: PondDecorationDensity,
    bands: Int,
): List<DecorationSpot> {
    if (amount == PondDecorationDensity.OFF) return emptyList()
    val stretches = if (amount == PondDecorationDensity.LIGHT) 1 else bands.coerceIn(1, MAX_BANDS)

    return buildList {
        repeat(stretches) { stretch ->
            val mirrored = stretch % 2 == 1
            decorations.forEach { decoration ->
                if (stretch > 0 && decoration.leftOutOf(stretch)) return@forEach

                val copies = if (amount == PondDecorationDensity.LUSH) decoration.lushCopies() else 1
                repeat(copies) { copy ->
                    val neighbour = Neighbours.getOrNull(copy - 1)
                    val varied = stretch > 0 || copy > 0
                    val slot = decoration.slot + (neighbour?.shift ?: 0f) + if (varied) {
                        decoration.variation(stretch, copy, Salt.SHIFT) * MAX_SHIFT
                    } else {
                        0f
                    }
                    val inStretch = (if (mirrored) 1f - slot else slot).coerceIn(EDGE, 1f - EDGE)
                    val size = (neighbour?.size ?: 1f) * if (varied) {
                        1f + decoration.variation(stretch, copy, Salt.SIZE) * MAX_SIZE_CHANGE
                    } else {
                        1f
                    }
                    val flipped = varied && decoration.variation(stretch, copy, Salt.FLIP) > 0f
                    add(DecorationSpot(decoration, (stretch + inStretch) / stretches, size, flipped, stretch, copy))
                }
            }
        }
    }
}

/** These drawings with the ones the user moved at their own places, which are how far across the pond by [key]. */
fun List<DecorationSpot>.movedTo(places: Map<String, Float>): List<DecorationSpot> {
    if (places.isEmpty()) return this
    return map { spot -> places[spot.key]?.let { spot.copy(x = decorationPlace(it)) } ?: spot }
}

/** [x] across the pond, kept far enough from the sides that a decoration there can still be picked up. */
fun decorationPlace(x: Float): Float = x.coerceIn(PLACE_EDGE, 1f - PLACE_EDGE)

/** The saved places by [DecorationSpot.key], leaving out what can't be read. */
fun parseDecorationPlaces(saved: Set<String>): Map<String, Float> {
    return saved.mapNotNull { line ->
        val key = line.substringBefore('|')
        val x = line.substringAfter('|', "").toFloatOrNull()?.takeIf { it.isFinite() }
        x?.let { key to decorationPlace(it) }
    }.toMap()
}

fun encodeDecorationPlaces(places: Map<String, Float>): Set<String> {
    return places.map { (key, x) -> "$key|$x" }.toSet()
}

/** Whether [this] is missing from [stretch]. Only the ones that stand alone are, and the first stretch keeps all. */
private fun PondDecoration.leftOutOf(stretch: Int): Boolean {
    if (!standsAlone()) return false
    return (variation(stretch, copy = 0, Salt.LEAVE_OUT) + 1f) / 2f < LEAVE_OUT_SHARE
}

private fun PondDecoration.standsAlone(): Boolean = when (this) {
    PondDecoration.PEBBLES, PondDecoration.SEAWEED, PondDecoration.CORAL -> false
    PondDecoration.DRIFTWOOD,
    PondDecoration.LILY_PAD,
    PondDecoration.LOTUS,
    PondDecoration.ROCK_ARCH,
    PondDecoration.TREASURE_CHEST,
    PondDecoration.LANTERN,
    PondDecoration.SUNKEN_SHIP,
    -> true
}

private enum class Salt { SHIFT, SIZE, FLIP, LEAVE_OUT }

/** A fixed number from -1 to 1 for this decoration, stretch, copy and [salt], so a layout never changes. */
private fun PondDecoration.variation(stretch: Int, copy: Int, salt: Salt): Float {
    var hash = ordinal * 7_919 + stretch * 104_729 + copy * 1_299_709 + salt.ordinal * 15_485_863
    hash = (hash xor (hash ushr 15)) * MIX_ONE
    hash = (hash xor (hash ushr 13)) * MIX_TWO
    hash = hash xor (hash ushr 16)
    return (hash and 0xFFFF) / 32_767.5f - 1f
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
private const val PLACE_EDGE = 0.03f
private const val MAX_SHIFT = 0.06f
private const val MAX_SIZE_CHANGE = 0.15f
private const val LEAVE_OUT_SHARE = 0.35f
private const val MIX_ONE = -2_048_144_789
private const val MIX_TWO = -1_028_477_387
