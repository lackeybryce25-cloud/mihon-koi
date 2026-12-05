package eu.kanade.presentation.theme

import eu.kanade.domain.nemo.PondSpecies
import eu.kanade.domain.nemo.PondTails
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat

/** A spot on a fish, in its own 120 by 80 units facing left. */
internal data class PondAnchor(val x: Float, val y: Float)

/** The spots accessories and auras are attached to. */
internal enum class PondAnchorPoint { HEAD_TOP, EYE, BACK }

/** A fin, drawn behind the body unless it is [front], and grown or shrunk around its [pivot]. */
internal class PondFinArt(val path: String, val pivot: PondAnchor, val front: Boolean)

/**
 * How one species is drawn, in the same 120 by 80 units. Paths only use absolute M, L, C, Q and Z commands, so their
 * size can be read from their numbers.
 */
internal class PondSpeciesArt(
    /** The outline without the tail, as an SVG path. */
    val body: String,
    val fins: List<PondFinArt>,
    val eye: PondAnchor,
    val eyeRadius: Float,
    /** The left edge and width of each band the species always has. */
    val stripes: List<Pair<Float, Float>>,
    val headTop: PondAnchor,
    val back: PondAnchor,
    /** Where the tail is attached. */
    val tailRoot: PondAnchor,
    /** The tip of the snout, where an elder's whiskers grow. */
    val mouth: PondAnchor,
    /** How big the tails are on this species. */
    val tailScale: Float,
) {
    fun anchor(point: PondAnchorPoint): PondAnchor = when (point) {
        PondAnchorPoint.HEAD_TOP -> headTop
        PondAnchorPoint.EYE -> eye
        PondAnchorPoint.BACK -> back
    }
}

internal const val POND_FISH_WIDTH = 120f
internal const val POND_FISH_HEIGHT = 80f

/** Maps each part id to its drawing, so a new species or tail is one new entry. */
internal object PondCatalog {
    private val koi = PondSpeciesArt(
        body = "M10,40 C22,20 50,13 74,18 C88,21 98,31 102,40 C98,49 88,59 74,62 " +
            "C50,67 22,60 10,40 Z",
        fins = listOf(
            PondFinArt("M48,15 C56,6 70,6 78,19 Z", pivot = PondAnchor(62f, 16f), front = false),
            PondFinArt("M42,48 C50,50 58,56 61,62 C53,61 46,55 42,48 Z", pivot = PondAnchor(44f, 50f), front = true),
        ),
        eye = PondAnchor(24f, 37f),
        eyeRadius = 3f,
        stripes = emptyList(),
        headTop = PondAnchor(30f, 21f),
        back = PondAnchor(62f, 8f),
        tailRoot = PondAnchor(100f, 40f),
        mouth = PondAnchor(11f, 40f),
        tailScale = 1f,
    )

    private val goldfish = PondSpeciesArt(
        body = "M12,42 C14,24 34,14 54,15 C70,16 82,26 88,40 C82,58 70,68 54,69 C34,70 " +
            "14,60 12,42 Z",
        fins = listOf(
            PondFinArt("M40,18 C46,2 62,4 68,18 Z", pivot = PondAnchor(54f, 16f), front = false),
            PondFinArt("M40,52 C48,54 55,60 58,66 C50,65 44,59 40,52 Z", pivot = PondAnchor(42f, 54f), front = true),
        ),
        eye = PondAnchor(26f, 36f),
        eyeRadius = 3.2f,
        stripes = emptyList(),
        headTop = PondAnchor(32f, 17f),
        back = PondAnchor(54f, 6f),
        tailRoot = PondAnchor(86f, 41f),
        mouth = PondAnchor(13f, 43f),
        tailScale = 1.15f,
    )

    private val pufferfish = PondSpeciesArt(
        body = "M14,42 C14,20 32,6 54,6 C74,6 88,20 88,40 C86,64 72,74 54,74 C32,74 " +
            "14,62 14,42 Z",
        fins = listOf(
            PondFinArt("M50,8 L56,-1 L62,8 Z", pivot = PondAnchor(56f, 8f), front = false),
            PondFinArt("M44,44 C52,46 58,52 60,58 C52,57 47,52 44,44 Z", pivot = PondAnchor(46f, 46f), front = true),
        ),
        eye = PondAnchor(28f, 32f),
        eyeRadius = 3.4f,
        stripes = emptyList(),
        headTop = PondAnchor(34f, 10f),
        back = PondAnchor(56f, 2f),
        tailRoot = PondAnchor(86f, 40f),
        mouth = PondAnchor(15f, 44f),
        tailScale = 0.8f,
    )

    private val angelfish = PondSpeciesArt(
        body = "M12,40 C20,32 32,24 44,18 C56,16 70,22 80,34 L84,40 L80,46 C70,58 " +
            "56,64 44,62 C32,56 20,48 12,40 Z",
        fins = listOf(
            PondFinArt("M44,19 C54,12 62,6 72,0 C72,10 72,20 76,30 Z", pivot = PondAnchor(58f, 20f), front = false),
            PondFinArt("M44,61 C54,68 62,74 72,80 C72,70 72,60 76,50 Z", pivot = PondAnchor(58f, 60f), front = false),
        ),
        eye = PondAnchor(26f, 38f),
        eyeRadius = 2.8f,
        stripes = listOf(38f to 5f, 54f to 5f),
        headTop = PondAnchor(34f, 24f),
        back = PondAnchor(64f, 6f),
        tailRoot = PondAnchor(82f, 40f),
        mouth = PondAnchor(13f, 40f),
        tailScale = 1f,
    )

    private val clownfish = PondSpeciesArt(
        body = "M12,40 C16,24 30,16 44,15 C64,14 82,26 90,38 L90,42 C84,56 72,64 58,64 " +
            "C38,66 16,58 12,40 Z",
        fins = listOf(
            PondFinArt("M38,17 C42,7 52,7 56,15 C60,9 71,11 75,20 Z", pivot = PondAnchor(56f, 16f), front = false),
            PondFinArt("M40,48 C47,50 54,55 57,60 C50,60 44,55 40,48 Z", pivot = PondAnchor(42f, 50f), front = true),
        ),
        eye = PondAnchor(24f, 36f),
        eyeRadius = 3f,
        stripes = listOf(32f to 8f, 56f to 10f, 80f to 6f),
        headTop = PondAnchor(30f, 18f),
        back = PondAnchor(56f, 8f),
        tailRoot = PondAnchor(88f, 40f),
        mouth = PondAnchor(13f, 41f),
        tailScale = 0.9f,
    )

    private val betta = PondSpeciesArt(
        body = "M10,40 C18,33 32,31 46,33 C60,30 74,32 82,38 L82,42 C74,48 60,50 46,47 " +
            "C32,52 18,48 10,40 Z",
        fins = listOf(
            PondFinArt("M46,34 C52,18 64,8 80,10 C76,20 76,30 80,37 Z", pivot = PondAnchor(60f, 33f), front = false),
            PondFinArt("M46,46 C52,62 64,72 80,70 C76,60 76,50 80,43 Z", pivot = PondAnchor(60f, 47f), front = false),
        ),
        eye = PondAnchor(22f, 38f),
        eyeRadius = 2.8f,
        stripes = emptyList(),
        headTop = PondAnchor(28f, 32f),
        back = PondAnchor(64f, 14f),
        tailRoot = PondAnchor(80f, 40f),
        mouth = PondAnchor(11f, 40f),
        tailScale = 1.5f,
    )

    private val species = mapOf(
        PondSpecies.KOI to koi,
        PondSpecies.GOLDFISH to goldfish,
        PondSpecies.PUFFERFISH to pufferfish,
        PondSpecies.ANGELFISH to angelfish,
        PondSpecies.CLOWNFISH to clownfish,
        PondSpecies.BETTA to betta,
    )

    /** Each tail starts at the tail root and points away from the head, at the size of a koi's. */
    private val tails = mapOf(
        PondTails.FORK to "M-4,-3 L14,-16 L9,0 L14,16 L-4,3 Z",
        PondTails.FAN to "M-4,-3 C6,-18 18,-20 18,-12 C14,-4 14,4 18,12 C18,20 6,18 -4,3 Z",
        PondTails.ROUND to "M-4,-4 C8,-14 18,-10 18,0 C18,10 8,14 -4,4 Z",
        PondTails.VEIL to "M-4,-4 C10,-20 26,-24 28,-14 C24,-4 24,4 28,14 C26,24 10,20 -4,4 Z",
    )

    fun hasSpecies(id: String): Boolean = id in species

    fun hasTail(id: String): Boolean = id in tails

    /** The drawing for [id], or the koi's with a line in the log, so a missing part never crashes the pond. */
    fun artFor(id: String): PondSpeciesArt {
        return species[id] ?: koi.also { logcat(LogPriority.DEBUG) { "No pond drawing for $id, using the koi" } }
    }

    /** The tail for [id], or a forked one with a line in the log. */
    fun tailFor(id: String): String {
        return tails[id] ?: tails.getValue(PondTails.FORK).also {
            logcat(LogPriority.DEBUG) { "No pond tail for $id, using a forked one" }
        }
    }
}
