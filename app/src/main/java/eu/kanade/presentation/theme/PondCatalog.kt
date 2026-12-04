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

    private val goldfish = PondSpeciesArt(
        body = "M12,42 C14,24 34,14 54,15 C70,16 82,26 88,38 L106,20 C118,16 118,26 112,40 " +
            "C118,54 118,66 106,62 L88,46 C82,58 70,68 54,69 C34,70 14,60 12,42 Z",
        eye = PondAnchor(26f, 36f),
        eyeRadius = 3.2f,
        stripes = emptyList(),
        headTop = PondAnchor(32f, 17f),
        back = PondAnchor(58f, 14f),
        tailRoot = PondAnchor(88f, 42f),
    )

    private val pufferfish = PondSpeciesArt(
        body = "M14,42 C14,20 32,6 54,6 C74,6 88,20 88,38 L106,28 C108,36 108,44 106,52 " +
            "L88,46 C86,64 72,74 54,74 C32,74 14,62 14,42 Z",
        eye = PondAnchor(28f, 32f),
        eyeRadius = 3.4f,
        stripes = emptyList(),
        headTop = PondAnchor(34f, 10f),
        back = PondAnchor(58f, 6f),
        tailRoot = PondAnchor(88f, 42f),
    )

    private val angelfish = PondSpeciesArt(
        body = "M12,40 C20,32 32,24 44,18 C54,12 62,6 72,0 C72,10 72,20 76,28 L84,36 L104,26 " +
            "C110,36 110,44 104,54 L84,44 L76,52 C72,60 72,70 72,80 C62,74 54,68 44,62 " +
            "C32,56 20,48 12,40 Z",
        eye = PondAnchor(26f, 38f),
        eyeRadius = 2.8f,
        stripes = listOf(38f to 5f, 52f to 5f),
        headTop = PondAnchor(34f, 22f),
        back = PondAnchor(64f, 6f),
        tailRoot = PondAnchor(88f, 40f),
    )

    private val clownfish = PondSpeciesArt(
        body = "M12,40 C16,24 30,16 40,16 C44,8 62,6 72,16 C80,22 86,30 90,36 L96,34 L112,28 " +
            "C116,38 116,42 112,52 L96,46 L90,44 C84,56 72,64 58,64 C38,66 16,58 12,40 Z",
        eye = PondAnchor(24f, 36f),
        eyeRadius = 3f,
        stripes = listOf(32f to 8f, 56f to 10f, 88f to 7f),
        headTop = PondAnchor(30f, 18f),
        back = PondAnchor(56f, 9f),
        tailRoot = PondAnchor(92f, 40f),
    )

    private val betta = PondSpeciesArt(
        body = "M10,40 C18,33 32,31 46,33 L60,18 L70,30 L82,32 C90,22 100,12 112,10 C108,22 " +
            "112,32 116,40 C112,48 108,58 112,70 C100,68 90,58 82,48 L70,50 L60,60 L46,50 " +
            "C32,52 18,48 10,40 Z",
        eye = PondAnchor(22f, 38f),
        eyeRadius = 2.8f,
        stripes = emptyList(),
        headTop = PondAnchor(28f, 31f),
        back = PondAnchor(58f, 28f),
        tailRoot = PondAnchor(84f, 40f),
    )

    private val species = mapOf(
        PondSpecies.KOI to koi,
        PondSpecies.GOLDFISH to goldfish,
        PondSpecies.PUFFERFISH to pufferfish,
        PondSpecies.ANGELFISH to angelfish,
        PondSpecies.CLOWNFISH to clownfish,
        PondSpecies.BETTA to betta,
    )

    fun has(id: String): Boolean = id in species

    /** The drawing for [id], or the koi's with a line in the log, so a missing part never crashes the pond. */
    fun artFor(id: String): PondSpeciesArt {
        return species[id] ?: koi.also { logcat(LogPriority.DEBUG) { "No pond drawing for $id, using the koi" } }
    }
}
