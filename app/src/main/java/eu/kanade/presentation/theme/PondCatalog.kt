package eu.kanade.presentation.theme

import eu.kanade.domain.nemo.PondSpecies
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat

/** A spot on a fish, in its own 120 by 80 units facing left, that accessories and auras are attached to. */
internal data class PondAnchor(val x: Float, val y: Float)

internal enum class PondAnchorPoint { HEAD_TOP, EYE, BACK, TAIL_ROOT }

/** How one species is drawn, in the same 120 by 80 units. */
internal class PondSpeciesArt(
    /** The outline, as an SVG path. */
    val body: String,
    val eye: PondAnchor,
    val eyeRadius: Float,
    /** The left edge and width of each band across the body. */
    val stripes: List<Pair<Float, Float>>,
    val headTop: PondAnchor,
    val back: PondAnchor,
    val tailRoot: PondAnchor,
) {
    fun anchor(point: PondAnchorPoint): PondAnchor = when (point) {
        PondAnchorPoint.HEAD_TOP -> headTop
        PondAnchorPoint.EYE -> eye
        PondAnchorPoint.BACK -> back
        PondAnchorPoint.TAIL_ROOT -> tailRoot
    }
}

internal const val POND_FISH_WIDTH = 120f
internal const val POND_FISH_HEIGHT = 80f

/** Maps each species id to its drawing, so a new species is one new entry. */
internal object PondCatalog {
    /** The accessories and auras are drawn for this fish, and moved by the distance between anchors for the others. */
    val koi = PondSpeciesArt(
        // Copied from FishLogo, which is also drawn on other screens, so the pond's fish can change without it
        body = "M10,40 C22,16 50,8 74,14 C88,18 98,30 102,40 L116,24 C112,32 110,36 110,40 C110,44 112,48 116,56 " +
            "L102,40 C98,50 88,62 74,66 C50,72 22,64 10,40 Z",
        eye = PondAnchor(24f, 36f),
        eyeRadius = 3f,
        stripes = listOf(44f to 9f, 72f to 7f),
        headTop = PondAnchor(30f, 19f),
        back = PondAnchor(60f, 12f),
        tailRoot = PondAnchor(102f, 40f),
    )

    private val species = mapOf(PondSpecies.KOI to koi)

    fun has(id: String): Boolean = id in species

    /** The drawing for [id], or the koi's with a line in the log, so a missing part never crashes the pond. */
    fun artFor(id: String): PondSpeciesArt {
        return species[id] ?: koi.also { logcat(LogPriority.DEBUG) { "No pond drawing for $id, using the koi" } }
    }
}
