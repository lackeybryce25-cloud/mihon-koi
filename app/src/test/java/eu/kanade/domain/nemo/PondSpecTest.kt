package eu.kanade.domain.nemo

import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondSpecTest {

    @Test
    fun `the same title always makes the same fish`() {
        pondSpecFor(42L) shouldBe pondSpecFor(42L)
    }

    @Test
    fun `mixes ids the way SplitMix64 does`() {
        // Pinned, because a different mixing would reshuffle the fish of everyone's pond
        pondSeed(0L) shouldBe 0xE220A8397B1DCDAFUL.toLong()
        pondSeed(1L) shouldBe 0x910A2DEC89025CC1UL.toLong()
    }

    @Test
    fun `hashes names the way FNV-1a does`() {
        stableHash("") shouldBe 0xCBF29CE484222325UL.toLong()
        stableHash("body.koi") shouldBe 0x136879C13A9415DEL
    }

    @Test
    fun `moves a title only onto a species that was added`() {
        val before = PondSpecies.all
        val after = before + "body.added"

        (1L..1_000L).map(::pondSeed).forEach { seed ->
            val picked = pickSpecies(seed, after)
            (picked == pickSpecies(seed, before) || picked == "body.added") shouldBe true
        }
    }

    @Test
    fun `picks the same species as before for known titles`() {
        // Pinned, so a change that would turn existing fish into other species fails here
        pondSpecFor(1L).species shouldBe PondSpecies.SWORDFISH
        pondSpecFor(2L).species shouldBe PondSpecies.SHARK
        pondSpecFor(42L).species shouldBe PondSpecies.KOI
    }

    @Test
    fun `a nod changes the species and leaves the build alone`() {
        val chance = pondSpecFor(1L)
        val own = pondSpecFor(1L, PondSpecies.SAWFISH)

        own.species shouldBe PondSpecies.SAWFISH
        own.traits shouldBe chance.traits
        PondSpecies.tailsOf(own.species) shouldContain own.tail
        PondSpecies.all.none { it in PondSpecies.special } shouldBe true
    }

    @Test
    fun `fish of the first six species keep the patterns they had`() {
        // Pinned, because the pick goes by place in the list
        PondSpecies.patternsOf(PondSpecies.KOI) shouldBe listOf(
            PondPatterns.PATCHES,
            PondPatterns.SPECKLES,
            PondPatterns.HEAD_DOT,
            PondPatterns.SPLIT,
            PondPatterns.BANDS,
            PondPatterns.SADDLE,
            PondPatterns.BELLY,
        )
    }

    @Test
    fun `gives different ids different seeds`() {
        val seeds = (1L..1_000L).map(::pondSeed).toSet()

        seeds.size shouldBe 1_000
    }

    @Test
    fun `gives every species a fair share of a library`() {
        val counts = (1L..600L).groupingBy { pondSpecFor(it).species }.eachCount()

        PondSpecies.all.forEach { species -> (counts.getValue(species) > 30) shouldBe true }
    }

    @Test
    fun `keeps every trait in its range and every part suited to its species`() {
        (1L..1_000L).map { id -> pondSpecFor(id) }.forEach { spec ->
            val traits = spec.traits
            (traits.length in PondTraits.LENGTH) shouldBe true
            (traits.fatness in PondTraits.FATNESS) shouldBe true
            (traits.eyeSize in PondTraits.EYE_SIZE) shouldBe true
            (traits.tailLength in PondTraits.TAIL_LENGTH) shouldBe true
            (traits.finSize in PondTraits.FIN_SIZE) shouldBe true
            PondSpecies.tailsOf(spec.species) shouldContain spec.tail
            (spec.pattern == PondPatterns.NONE || spec.pattern in PondSpecies.patternsOf(spec.species)) shouldBe true
        }
    }

    @Test
    fun `keeps plain fish rare`() {
        val plain = (1L..1_000L).count { pondSpecFor(it).pattern == PondPatterns.NONE }

        (plain in 20..90) shouldBe true
    }

    @Test
    fun `makes fractions between 0 and 1`() {
        (1L..1_000L).forEach { seed ->
            val fraction = pondFraction(seed, 3L)
            (fraction >= 0f && fraction < 1f) shouldBe true
        }
    }

    @Test
    fun `names a known species for any id`() {
        val ids = listOf(0L, 1L, -1L, Long.MAX_VALUE, Long.MIN_VALUE, 123_456_789_012L)

        ids.forEach { id -> PondSpecies.all shouldContain pondSpecFor(id).species }
    }
}
