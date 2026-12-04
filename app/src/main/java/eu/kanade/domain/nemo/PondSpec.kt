package eu.kanade.domain.nemo

/** The part ids of the pond's fish bodies. An id ends up in logs, so it is never renamed once shipped. */
object PondSpecies {
    const val KOI = "body.koi"
    const val GOLDFISH = "body.goldfish"
    const val PUFFERFISH = "body.pufferfish"
    const val ANGELFISH = "body.angelfish"
    const val CLOWNFISH = "body.clownfish"
    const val BETTA = "body.betta"

    val all = listOf(KOI, GOLDFISH, PUFFERFISH, ANGELFISH, CLOWNFISH, BETTA)
}

/** What a title's fish is, which stays the same however it is dressed or grown. */
data class PondSpec(val species: String)

/** The fish of the title with [mangaId], which is the same in every build and on every launch. */
fun pondSpecFor(mangaId: Long): PondSpec {
    val pick = pondSeed(mangaId).mod(PondSpecies.all.size)
    return PondSpec(species = PondSpecies.all[pick])
}

/**
 * Spreads a manga id into well mixed bits (SplitMix64). It is written out here because `Random` and `hashCode` are
 * not promised to give the same numbers in a later build, which would reshuffle every pond.
 */
internal fun pondSeed(mangaId: Long): Long {
    var mixed = mangaId + 0x9E3779B97F4A7C15UL.toLong()
    mixed = (mixed xor (mixed ushr 30)) * 0xBF58476D1CE4E5B9UL.toLong()
    mixed = (mixed xor (mixed ushr 27)) * 0x94D049BB133111EBUL.toLong()
    return mixed xor (mixed ushr 31)
}
