package eu.kanade.presentation.theme

import androidx.compose.ui.graphics.Color
import eu.kanade.domain.nemo.PondSpecies
import eu.kanade.domain.nemo.PondTails
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat

/** A spot on a fish, in its own 120 by 80 units facing left. */
internal data class PondAnchor(val x: Float, val y: Float)

/** The spots accessories and auras are attached to. */
internal enum class PondAnchorPoint { HEAD_TOP, EYE, BACK, SPINE, MOUTH }

/** A fin, drawn behind the body unless it is [front], and grown or shrunk around its [pivot]. */
internal class PondFinArt(val path: String, val pivot: PondAnchor, val front: Boolean)

/** What a [PondDetailArt] is made of, which sets its color. The last three are shades of the body's own color. */
internal enum class PondDetailTone {
    INK,
    TOOTH,
    BLUSH,
    STEEL,
    STONE,
    GOLD,
    RED,
    BONE,
    LIT,
    ORANGE,
    GREEN,
    VIOLET,
    MINT,
    WOOD,
    SHADE,
    LIGHT,
    GLINT,
}

/** A small mark over the body, such as gills or teeth: a line [line] thick, or filled in when that is null. */
internal class PondDetailArt(
    val path: String,
    val tone: PondDetailTone,
    val line: Float?,
    /** A color of its own instead of [tone], which the drawings of a pack have. */
    val color: Color? = null,
)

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
    /** The highest spot of the back fin, which what floats around the fish hangs over. */
    val back: PondAnchor,
    /** Where the back fin meets the body, for what grows out of the fish. */
    val spine: PondAnchor,
    /** Where the tail is attached. */
    val tailRoot: PondAnchor,
    /** The tip of the snout, where an elder's whiskers grow. */
    val mouth: PondAnchor,
    /** How big the tails are on this species. */
    val tailScale: Float,
    val details: List<PondDetailArt> = emptyList(),
    /** A small light on the species, such as an anglerfish's lure. */
    val light: PondAnchor? = null,
) {
    fun anchor(point: PondAnchorPoint): PondAnchor = when (point) {
        PondAnchorPoint.HEAD_TOP -> headTop
        PondAnchorPoint.EYE -> eye
        PondAnchorPoint.BACK -> back
        PondAnchorPoint.SPINE -> spine
        PondAnchorPoint.MOUTH -> mouth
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
        spine = PondAnchor(62f, 14f),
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
        spine = PondAnchor(54f, 15f),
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
        spine = PondAnchor(56f, 6f),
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
        spine = PondAnchor(56f, 17f),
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
        spine = PondAnchor(56f, 15f),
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
        spine = PondAnchor(60f, 32f),
        tailRoot = PondAnchor(80f, 40f),
        mouth = PondAnchor(11f, 40f),
        tailScale = 1.5f,
    )

    private val shark = PondSpeciesArt(
        body = "M5,40 C20,27 44,19 66,21 C84,23 96,32 104,38 L104,43 C92,51 74,58 54,58 C38,58 26,54 18,49 " +
            "Q10,46 5,40 Z",
        fins = listOf(
            PondFinArt("M46,22 C54,16 58,8 62,0 C66,8 68,16 77,24 Z", pivot = PondAnchor(60f, 22f), front = false),
            PondFinArt("M84,31 L94,23 L96,35 Z", pivot = PondAnchor(90f, 32f), front = false),
            PondFinArt("M42,49 C48,56 54,66 62,74 C64,64 60,54 56,48 Z", pivot = PondAnchor(49f, 49f), front = true),
        ),
        eye = PondAnchor(24f, 36f),
        eyeRadius = 2.6f,
        stripes = emptyList(),
        headTop = PondAnchor(32f, 25f),
        back = PondAnchor(62f, 6f),
        spine = PondAnchor(60f, 20f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(8f, 42f),
        tailScale = 1.05f,
        details = listOf(
            PondDetailArt("M36,33 Q33,39 36,45", PondDetailTone.INK, line = 1.3f),
            PondDetailArt("M41,32 Q38,39 41,46", PondDetailTone.INK, line = 1.3f),
            PondDetailArt("M46,32 Q43,39 46,46", PondDetailTone.INK, line = 1.3f),
            PondDetailArt(
                "M14,46 L17,49 L19,47 L22,51 L24,49 L27,52 L29,49 Q21,48 14,46 Z",
                PondDetailTone.TOOTH,
                line = null,
            ),
        ),
    )

    private val anglerfish = PondSpeciesArt(
        body = "M20,46 C12,26 32,13 56,14 C76,15 90,27 94,40 C90,56 76,68 56,69 C38,70 22,68 12,56 L32,52 Z",
        fins = listOf(
            PondFinArt("M54,15 L60,6 L66,15 L73,8 L77,20 Z", pivot = PondAnchor(66f, 16f), front = false),
            PondFinArt("M52,46 C62,46 68,54 70,62 C60,62 54,56 52,46 Z", pivot = PondAnchor(54f, 48f), front = true),
        ),
        eye = PondAnchor(36f, 32f),
        eyeRadius = 3.4f,
        stripes = emptyList(),
        headTop = PondAnchor(44f, 16f),
        back = PondAnchor(66f, 8f),
        spine = PondAnchor(60f, 14f),
        tailRoot = PondAnchor(92f, 41f),
        mouth = PondAnchor(13f, 56f),
        tailScale = 0.8f,
        details = listOf(
            PondDetailArt(
                "M22,47 L25,53.5 L27,48.5 L30,53.5 L32,49 L34,53 L36,50 Z",
                PondDetailTone.TOOTH,
                line = null,
            ),
            PondDetailArt("M14,57 L18,51 L21,58 L25,51.5 L28,59 Z", PondDetailTone.TOOTH, line = null),
            PondDetailArt("M44,15 C42,2 28,-4 18,6", PondDetailTone.INK, line = 1.6f),
        ),
        light = PondAnchor(17f, 8f),
    )

    private val lionfish = PondSpeciesArt(
        body = "M12,42 C18,28 32,22 48,21 C66,20 82,29 92,38 L92,43 C82,54 68,60 52,60 C34,60 20,54 12,42 Z",
        fins = listOf(
            PondFinArt(
                "M32,25 L26,3 L39,20 L38,-2 L48,18 L51,-4 L58,18 L64,-1 L67,20 L76,5 L78,28 Z",
                pivot = PondAnchor(54f, 22f),
                front = false,
            ),
            PondFinArt(
                "M44,58 L42,76 L52,61 L56,78 L61,60 L70,74 L72,56 Z",
                pivot = PondAnchor(56f, 58f),
                front = false,
            ),
            PondFinArt(
                "M42,44 L70,38 L58,46 L76,48 L58,51 L72,59 L54,55 L58,66 L46,56 Z",
                pivot = PondAnchor(44f, 48f),
                front = true,
            ),
        ),
        eye = PondAnchor(26f, 37f),
        eyeRadius = 3f,
        stripes = listOf(20f to 3f, 33f to 4f, 44f to 3f, 55f to 4f, 67f to 3f, 78f to 4f),
        headTop = PondAnchor(32f, 25f),
        back = PondAnchor(56f, 4f),
        spine = PondAnchor(56f, 20f),
        tailRoot = PondAnchor(90f, 40f),
        mouth = PondAnchor(13f, 43f),
        tailScale = 0.95f,
        details = listOf(
            PondDetailArt("M13,46 Q12,52 8,55", PondDetailTone.INK, line = 1.1f),
            PondDetailArt("M16,48 Q17,54 14,59", PondDetailTone.INK, line = 1.1f),
        ),
    )

    private val swordfish = PondSpeciesArt(
        body = "M1,37 L30,33 C46,25 74,27 104,38 L104,42 C76,52 50,54 34,46 Q28,43 26,40 Z",
        fins = listOf(
            PondFinArt(
                "M40,30 C38,16 44,6 54,4 C62,6 66,12 70,18 C74,22 80,26 86,31 Z",
                pivot = PondAnchor(60f, 29f),
                front = false,
            ),
            PondFinArt("M44,47 C48,54 54,62 62,66 C60,58 58,52 56,48 Z", pivot = PondAnchor(49f, 48f), front = true),
        ),
        eye = PondAnchor(36f, 37f),
        eyeRadius = 2.8f,
        stripes = emptyList(),
        headTop = PondAnchor(42f, 29f),
        back = PondAnchor(60f, 8f),
        spine = PondAnchor(64f, 27f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(27f, 41f),
        tailScale = 1.05f,
        details = listOf(
            PondDetailArt("M26,40 Q32,43 38,43", PondDetailTone.INK, line = 1.1f),
            PondDetailArt("M46,33 Q43,39 46,46", PondDetailTone.INK, line = 1.2f),
        ),
    )

    private val arowana = PondSpeciesArt(
        body = "M10,32 C26,26 62,23 104,36 L104,44 C74,57 38,58 20,49 Q12,43 10,32 Z",
        fins = listOf(
            PondFinArt("M68,28 C76,15 92,16 102,35 Z", pivot = PondAnchor(86f, 31f), front = false),
            PondFinArt("M60,54 C72,69 94,66 102,45 Z", pivot = PondAnchor(82f, 52f), front = false),
            PondFinArt("M36,51 C42,58 50,66 60,68 C56,58 50,52 44,49 Z", pivot = PondAnchor(40f, 50f), front = true),
        ),
        eye = PondAnchor(25f, 36f),
        eyeRadius = 3.1f,
        stripes = emptyList(),
        headTop = PondAnchor(34f, 28f),
        back = PondAnchor(66f, 18f),
        spine = PondAnchor(60f, 25f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(11f, 34f),
        tailScale = 0.95f,
        details = listOf(
            PondDetailArt("M12,38 Q4,40 2,48", PondDetailTone.INK, line = 1.4f),
            PondDetailArt("M15,41 Q9,45 9,53", PondDetailTone.INK, line = 1.4f),
            PondDetailArt("M36,31 Q32,40 37,50", PondDetailTone.INK, line = 1.2f),
        ),
    )

    private val axolotl = PondSpeciesArt(
        body = "M9,41 C8,26 20,19 34,20 C46,21 52,29 66,31 C84,32 96,36 104,39 L104,42 C94,48 82,52 66,53 " +
            "C54,54 48,61 34,61 C18,61 10,54 9,41 Z",
        fins = listOf(
            PondFinArt("M36,23 C36,12 42,4 50,1 C52,9 48,18 44,26 Z", pivot = PondAnchor(40f, 24f), front = false),
            PondFinArt("M42,27 C46,17 55,10 65,10 C64,19 56,26 49,31 Z", pivot = PondAnchor(46f, 28f), front = false),
            PondFinArt("M47,33 C54,26 64,22 74,25 C70,33 60,36 51,36 Z", pivot = PondAnchor(49f, 33f), front = false),
            PondFinArt(
                "M42,57 C41,64 43,71 48,74 L52,71 L55,73 C55,66 53,60 51,54 Z",
                pivot = PondAnchor(46f, 56f),
                front = true,
            ),
            PondFinArt(
                "M72,50 C72,57 75,63 80,65 L83,62 L86,63 C86,56 84,52 81,48 Z",
                pivot = PondAnchor(76f, 50f),
                front = true,
            ),
        ),
        eye = PondAnchor(22f, 38f),
        eyeRadius = 2.8f,
        stripes = emptyList(),
        headTop = PondAnchor(26f, 20f),
        back = PondAnchor(66f, 24f),
        spine = PondAnchor(66f, 31f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(10f, 43f),
        tailScale = 1f,
        details = listOf(
            PondDetailArt("M11,46 Q18,52 28,48", PondDetailTone.INK, line = 1.3f),
            PondDetailArt("M27,45 L31,45", PondDetailTone.BLUSH, line = 2.6f),
        ),
    )

    private val species = mapOf(
        PondSpecies.KOI to koi,
        PondSpecies.GOLDFISH to goldfish,
        PondSpecies.PUFFERFISH to pufferfish,
        PondSpecies.ANGELFISH to angelfish,
        PondSpecies.CLOWNFISH to clownfish,
        PondSpecies.BETTA to betta,
        PondSpecies.SHARK to shark,
        PondSpecies.ANGLERFISH to anglerfish,
        PondSpecies.LIONFISH to lionfish,
        PondSpecies.SWORDFISH to swordfish,
        PondSpecies.AROWANA to arowana,
        PondSpecies.AXOLOTL to axolotl,
        PondSpecies.APEFISH to PondSpecialFish.apefish,
        PondSpecies.SAWFISH to PondSpecialFish.sawfish,
        PondSpecies.COWFISH to PondSpecialFish.cowfish,
        PondSpecies.BATFISH to PondSpecialFish.batfish,
        PondSpecies.FLYING_FISH to PondSpecialFish.flyingFish,
        PondSpecies.APARTMENT to PondSpecialFish.apartment,
        PondSpecies.GAR to PondSpecialFish.gar,
        PondSpecies.MORAY to PondSpecialFish.moray,
        PondSpecies.BUMPHEAD to PondSpecialFish.bumphead,
        PondSpecies.PINEAPPLEFISH to PondSpecialFish.pineapplefish,
        PondSpecies.GEMFISH to PondSpecialFish.gemfish,
        PondSpecies.DINOFISH to PondSpecialFish.dinofish,
        PondSpecies.KRAKENFISH to PondSpecialFish.krakenfish,
        PondSpecies.INVADERFISH to PondSpecialFish.invaderfish,
        PondSpecies.SHIPFISH to PondSpecialFish.shipfish,
        PondSpecies.VOLCANOFISH to PondSpecialFish.volcanofish,
        PondSpecies.RUINFISH to PondSpecialFish.ruinfish,
        PondSpecies.CHIMERA to PondSpecialFish.chimera,
    )

    /** Each tail starts at the tail root and points away from the head, at the size of a koi's. */
    private val tails = mapOf(
        PondTails.FORK to "M-4,-3 L14,-16 L9,0 L14,16 L-4,3 Z",
        PondTails.FAN to "M-4,-3 C6,-18 18,-20 18,-12 C14,-4 14,4 18,12 C18,20 6,18 -4,3 Z",
        PondTails.ROUND to "M-4,-4 C8,-14 18,-10 18,0 C18,10 8,14 -4,4 Z",
        PondTails.VEIL to "M-4,-4 C10,-20 26,-24 28,-14 C24,-4 24,4 28,14 C26,24 10,20 -4,4 Z",
        PondTails.CRESCENT to "M-4,-3 C4,-8 10,-16 15,-26 C16,-14 9,-6 9,0 C9,6 13,12 14,19 C8,12 2,7 -4,3 Z",
        PondTails.PADDLE to "M-4,-3 C4,-13 18,-14 28,0 C18,12 4,11 -4,3 Z",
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
