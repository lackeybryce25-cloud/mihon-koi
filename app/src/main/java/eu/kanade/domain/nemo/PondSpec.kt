package eu.kanade.domain.nemo

/** The part ids of the pond's fish bodies. An id ends up in logs, so it is never renamed once shipped. */
object PondSpecies {
    const val KOI = "body.koi"
    const val GOLDFISH = "body.goldfish"
    const val PUFFERFISH = "body.pufferfish"
    const val ANGELFISH = "body.angelfish"
    const val CLOWNFISH = "body.clownfish"
    const val BETTA = "body.betta"
    const val SHARK = "body.shark"
    const val ANGLERFISH = "body.anglerfish"
    const val LIONFISH = "body.lionfish"
    const val SWORDFISH = "body.swordfish"
    const val AROWANA = "body.arowana"
    const val AXOLOTL = "body.axolotl"

    // The ones only a title's own nod gives
    const val APEFISH = "body.apefish"
    const val SAWFISH = "body.sawfish"
    const val COWFISH = "body.cowfish"
    const val BATFISH = "body.batfish"
    const val FLYING_FISH = "body.flying_fish"
    const val APARTMENT = "body.apartment"
    const val GAR = "body.gar"
    const val MORAY = "body.moray"
    const val BUMPHEAD = "body.bumphead"
    const val PINEAPPLEFISH = "body.pineapplefish"
    const val GEMFISH = "body.gemfish"
    const val DINOFISH = "body.dinofish"
    const val KRAKENFISH = "body.krakenfish"
    const val INVADERFISH = "body.invaderfish"
    const val SHIPFISH = "body.shipfish"
    const val VOLCANOFISH = "body.volcanofish"
    const val RUINFISH = "body.ruinfish"
    const val CHIMERA = "body.chimera"

    /** The species a title can get by chance. */
    val all = listOf(
        KOI,
        GOLDFISH,
        PUFFERFISH,
        ANGELFISH,
        CLOWNFISH,
        BETTA,
        SHARK,
        ANGLERFISH,
        LIONFISH,
        SWORDFISH,
        AROWANA,
        AXOLOTL,
    )

    /** The species only a nod gives, which are kept out of [all] so no other title turns into one. */
    val special = listOf(
        APEFISH,
        SAWFISH,
        COWFISH,
        BATFISH,
        FLYING_FISH,
        APARTMENT,
        GAR,
        MORAY,
        BUMPHEAD,
        PINEAPPLEFISH,
        GEMFISH,
        DINOFISH,
        KRAKENFISH,
        INVADERFISH,
        SHIPFISH,
        VOLCANOFISH,
        RUINFISH,
        CHIMERA,
    )

    /** The tails that suit a species, so a betta never gets a stubby tail. */
    fun tailsOf(species: String): List<String> = when (species) {
        KOI -> listOf(PondTails.FORK, PondTails.FAN, PondTails.VEIL)
        GOLDFISH -> listOf(PondTails.FAN, PondTails.VEIL, PondTails.FORK)
        PUFFERFISH -> listOf(PondTails.ROUND, PondTails.FAN)
        ANGELFISH -> listOf(PondTails.FORK, PondTails.VEIL)
        CLOWNFISH -> listOf(PondTails.ROUND, PondTails.FAN)
        BETTA -> listOf(PondTails.VEIL, PondTails.FAN)
        SHARK -> listOf(PondTails.CRESCENT)
        ANGLERFISH -> listOf(PondTails.ROUND, PondTails.FAN)
        LIONFISH -> listOf(PondTails.FAN, PondTails.ROUND)
        SWORDFISH -> listOf(PondTails.CRESCENT, PondTails.FORK)
        AROWANA -> listOf(PondTails.FAN, PondTails.ROUND)
        AXOLOTL -> listOf(PondTails.PADDLE)
        APEFISH, RUINFISH -> listOf(PondTails.ROUND, PondTails.FAN)
        SAWFISH -> listOf(PondTails.CRESCENT, PondTails.FORK)
        COWFISH -> listOf(PondTails.ROUND, PondTails.FORK)
        BATFISH, FLYING_FISH, GEMFISH, CHIMERA -> listOf(PondTails.FORK, PondTails.CRESCENT)
        APARTMENT, BUMPHEAD, PINEAPPLEFISH, VOLCANOFISH -> listOf(PondTails.FAN, PondTails.ROUND)
        GAR -> listOf(PondTails.PADDLE)
        MORAY, DINOFISH -> listOf(PondTails.PADDLE, PondTails.ROUND)
        KRAKENFISH -> listOf(PondTails.VEIL, PondTails.FAN)
        INVADERFISH -> listOf(PondTails.CRESCENT)
        SHIPFISH -> listOf(PondTails.FAN, PondTails.FORK)
        else -> listOf(PondTails.FORK)
    }

    /** The patterns that suit a species. The ones with their own bands only get patterns that don't fight them. */
    fun patternsOf(species: String): List<String> = when (species) {
        ANGELFISH, CLOWNFISH -> listOf(
            PondPatterns.SPECKLES,
            PondPatterns.HEAD_DOT,
            PondPatterns.SADDLE,
            PondPatterns.BELLY,
        )
        SHARK -> listOf(PondPatterns.BELLY, PondPatterns.SPECKLES, PondPatterns.SADDLE, PondPatterns.BANDS)
        ANGLERFISH -> listOf(PondPatterns.SPECKLES, PondPatterns.PATCHES, PondPatterns.BELLY)
        LIONFISH -> listOf(PondPatterns.SPECKLES, PondPatterns.SADDLE, PondPatterns.BELLY)
        SWORDFISH -> listOf(PondPatterns.BELLY, PondPatterns.SADDLE, PondPatterns.RACING_STRIPE)
        AROWANA -> listOf(PondPatterns.SCALES, PondPatterns.RACING_STRIPE, PondPatterns.SPLIT)
        AXOLOTL -> listOf(PondPatterns.SPECKLES, PondPatterns.PATCHES, PondPatterns.BELLY)
        APEFISH -> listOf(PondPatterns.SADDLE, PondPatterns.BELLY)
        SAWFISH -> listOf(PondPatterns.BELLY, PondPatterns.SADDLE, PondPatterns.SPECKLES)
        COWFISH -> listOf(PondPatterns.SADDLE, PondPatterns.BELLY, PondPatterns.BANDS)
        BATFISH, BUMPHEAD -> listOf(PondPatterns.BELLY, PondPatterns.SPECKLES, PondPatterns.SADDLE)
        FLYING_FISH -> listOf(PondPatterns.BELLY, PondPatterns.RACING_STRIPE)
        APARTMENT -> listOf(PondPatterns.BANDS, PondPatterns.BELLY)
        GAR -> listOf(PondPatterns.BELLY, PondPatterns.BANDS, PondPatterns.SCALES)
        MORAY -> listOf(PondPatterns.SPECKLES, PondPatterns.BANDS, PondPatterns.BELLY)
        DINOFISH -> listOf(PondPatterns.SPECKLES, PondPatterns.BANDS)
        KRAKENFISH, VOLCANOFISH, RUINFISH -> listOf(PondPatterns.SPECKLES, PondPatterns.BELLY)
        INVADERFISH -> listOf(PondPatterns.BELLY, PondPatterns.BANDS)
        SHIPFISH -> listOf(PondPatterns.BELLY)
        // Their whole body is covered already
        PINEAPPLEFISH, GEMFISH, CHIMERA -> listOf(PondPatterns.NONE)
        // The pick goes by place in the list, so adding a pattern here would change the fish people already have
        else -> listOf(
            PondPatterns.PATCHES,
            PondPatterns.SPECKLES,
            PondPatterns.HEAD_DOT,
            PondPatterns.SPLIT,
            PondPatterns.BANDS,
            PondPatterns.SADDLE,
            PondPatterns.BELLY,
        )
    }
}

/** The part ids of the tails, which any species can name. */
object PondTails {
    const val FORK = "tail.fork"
    const val FAN = "tail.fan"
    const val ROUND = "tail.round"
    const val VEIL = "tail.veil"
    const val CRESCENT = "tail.crescent"
    const val PADDLE = "tail.paddle"

    val all = listOf(FORK, FAN, ROUND, VEIL, CRESCENT, PADDLE)
}

/** The part ids of the patterns drawn over a body in the cover's second color. */
object PondPatterns {
    const val NONE = "pattern.none"
    const val PATCHES = "pattern.patches"
    const val SPECKLES = "pattern.speckles"
    const val HEAD_DOT = "pattern.head_dot"
    const val SPLIT = "pattern.split"
    const val BANDS = "pattern.bands"
    const val SADDLE = "pattern.saddle"
    const val BELLY = "pattern.belly"
    const val SCALES = "pattern.scales"
    const val RACING_STRIPE = "pattern.racing_stripe"

    val all = listOf(NONE, PATCHES, SPECKLES, HEAD_DOT, SPLIT, BANDS, SADDLE, BELLY, SCALES, RACING_STRIPE)
}

/** How a fish differs from the others of its species, each a factor on the species' own drawing. */
data class PondTraits(
    val length: Float,
    val fatness: Float,
    val eyeSize: Float,
    val tailLength: Float,
    val finSize: Float,
) {
    /** The traits as they look at [stage]: a baby is stubby with a big eye, an elder long with long fins. */
    fun at(stage: PondStage): PondTraits = when (stage) {
        PondStage.BABY -> copy(
            length = length * 0.85f,
            eyeSize = eyeSize * 1.35f,
            tailLength = tailLength * 0.85f,
            finSize = finSize * 0.8f,
        )
        PondStage.ADULT -> this
        PondStage.ELDER -> copy(length = length * 1.05f, finSize = finSize * 1.15f)
    }

    companion object {
        val LENGTH = 0.9f..1.1f
        val FATNESS = 0.85f..1.15f
        val EYE_SIZE = 1f..1.25f
        val TAIL_LENGTH = 0.85f..1.2f
        val FIN_SIZE = 0.8f..1.3f
    }
}

/** How grown a title's fish is, worked out from how far through the title is. */
enum class PondStage { BABY, ADULT, ELDER }

/**
 * A title barely started is a baby, and a long series nearly read is an elder. A title with no chapter count is an
 * adult, since there is no telling.
 */
fun pondStageFor(readCount: Long, totalChapters: Long): PondStage {
    if (totalChapters <= 0) return PondStage.ADULT
    val read = readCount.toFloat() / totalChapters
    return when {
        read < BABY_BELOW -> PondStage.BABY
        totalChapters >= ELDER_MIN_CHAPTERS && read > ELDER_ABOVE -> PondStage.ELDER
        else -> PondStage.ADULT
    }
}

private const val BABY_BELOW = 0.15f
private const val ELDER_ABOVE = 0.85f
private const val ELDER_MIN_CHAPTERS = 100

/** What a title's fish is, which stays the same however it is dressed or grown. */
data class PondSpec(
    val species: String,
    val tail: String,
    val pattern: String,
    /** Where the pattern's patches and speckles fall. */
    val patternSeed: Long,
    val traits: PondTraits,
    /** How a pack draws [species], or null for one the app draws. */
    val drawing: PackFish? = null,
)

/**
 * The fish of the title with [titleId], which is the same in every build and on every launch. A title whose nod gives
 * it a fish of its own is [ownSpecies], drawn as [drawing] when it comes from a pack, and still gets its own build and
 * pattern.
 */
fun pondSpecFor(titleId: Long, ownSpecies: String? = null, drawing: PackFish? = null): PondSpec {
    val seed = pondSeed(titleId)
    val species = ownSpecies ?: pickSpecies(seed, PondSpecies.all)

    // Each choice is salted with its own name, so changing how one is made leaves the others alone
    fun fraction(name: String) = pondFraction(seed, stableHash(name))
    fun ClosedFloatingPointRange<Float>.pick(name: String) = start + (endInclusive - start) * fraction(name)

    val pattern = if (fraction("pattern.none") < PLAIN_FISH_CHANCE) {
        PondPatterns.NONE
    } else {
        (drawing?.patternIds ?: PondSpecies.patternsOf(species)).pickBy(fraction("pattern.kind"))
    }
    return PondSpec(
        species = species,
        tail = (drawing?.tailIds ?: PondSpecies.tailsOf(species)).pickBy(fraction("trait.tail")),
        pattern = pattern,
        patternSeed = pondSeed(seed xor stableHash("pattern.place")),
        traits = PondTraits(
            length = PondTraits.LENGTH.pick("trait.length"),
            fatness = PondTraits.FATNESS.pick("trait.fatness"),
            eyeSize = PondTraits.EYE_SIZE.pick("trait.eye"),
            tailLength = PondTraits.TAIL_LENGTH.pick("trait.tailLen"),
            finSize = PondTraits.FIN_SIZE.pick("trait.fins"),
        ),
        drawing = drawing,
    )
}

/** Plain fish are kept rare, so a pond is mostly patterned. */
private const val PLAIN_FISH_CHANCE = 0.05f

private fun <T> List<T>.pickBy(fraction: Float): T = this[(fraction * size).toInt().coerceAtMost(lastIndex)]

/** A number from 0 up to but not including 1, the same every time for the same [seed] and [salt]. */
internal fun pondFraction(seed: Long, salt: Long): Float {
    return (pondSeed(seed xor salt) ushr FRACTION_SHIFT).toFloat() / FRACTION_STEPS
}

private const val FRACTION_SHIFT = 40
private const val FRACTION_STEPS = 16_777_216f

/**
 * Every species scores the title and the best one wins, so a species added later only takes the titles it scores best
 * on, and every other fish keeps its species.
 */
internal fun pickSpecies(seed: Long, species: List<String>): String {
    return species.maxBy { pondSeed(seed xor stableHash(it)) }
}

/**
 * Spreads a number into well mixed bits (SplitMix64). It is written out here because `Random` and `hashCode` are
 * not promised to give the same numbers in a later build, which would reshuffle every pond.
 */
internal fun pondSeed(titleId: Long): Long {
    var mixed = titleId + 0x9E3779B97F4A7C15UL.toLong()
    mixed = (mixed xor (mixed ushr 30)) * 0xBF58476D1CE4E5B9UL.toLong()
    mixed = (mixed xor (mixed ushr 27)) * 0x94D049BB133111EBUL.toLong()
    return mixed xor (mixed ushr 31)
}

/** A number for [text] that stays the same in every build (FNV-1a), for the same reason as [pondSeed]. */
internal fun stableHash(text: String): Long {
    var hash = 0xCBF29CE484222325UL.toLong()
    text.forEach { char -> hash = (hash xor char.code.toLong()) * 0x100000001B3L }
    return hash
}
