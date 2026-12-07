package eu.kanade.domain.nemo

/** How a title's fish moves, which is the same in every build and on every launch. */
data class PondSwim(
    /** How far the fish sways sideways, as a factor on the pond's own drift distance. */
    val reachX: Float,
    /** How far it bobs up and down, as a factor on the pond's own drift distance. */
    val reachY: Float,
    val tempo: PondTempo,
    /** How many times it bobs for each sway, from a gentle arc to a wave. */
    val bobs: Int,
    /** Where in its loop the fish starts, from 0 up to but not including 1. */
    val phase: Float,
) {
    companion object {
        val REACH_X = 1f..2.2f
        val REACH_Y = 0.25f..1.1f
        val BOBS = 1..3
    }
}

/** How long the fish takes over one sway. */
enum class PondTempo { SLOW, STEADY, QUICK }

fun pondSwimFor(titleId: Long): PondSwim {
    val seed = pondSeed(titleId)

    // Each choice is salted with its own name, as in pondSpecFor
    fun fraction(name: String) = pondFraction(seed, stableHash(name))
    fun ClosedFloatingPointRange<Float>.pick(name: String) = start + (endInclusive - start) * fraction(name)

    val tempoFraction = fraction("swim.tempo")
    val bobSteps = PondSwim.BOBS.last - PondSwim.BOBS.first + 1
    val bobIndex = (fraction("swim.bobs") * bobSteps).toInt().coerceAtMost(bobSteps - 1)
    return PondSwim(
        reachX = PondSwim.REACH_X.pick("swim.reachX"),
        reachY = PondSwim.REACH_Y.pick("swim.reachY"),
        tempo = when {
            tempoFraction < SLOW_SHARE -> PondTempo.SLOW
            tempoFraction < SLOW_SHARE + STEADY_SHARE -> PondTempo.STEADY
            else -> PondTempo.QUICK
        },
        bobs = PondSwim.BOBS.first + bobIndex,
        phase = fraction("swim.phase"),
    )
}

private const val SLOW_SHARE = 0.3f
private const val STEADY_SHARE = 0.4f
