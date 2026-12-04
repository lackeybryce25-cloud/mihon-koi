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
        pondSpecFor(1L).species shouldBe PondSpecies.GOLDFISH
        pondSpecFor(2L).species shouldBe PondSpecies.BETTA
        pondSpecFor(42L).species shouldBe PondSpecies.KOI
    }

    @Test
    fun `gives different ids different seeds`() {
        val seeds = (1L..1_000L).map(::pondSeed).toSet()

        seeds.size shouldBe 1_000
    }

    @Test
    fun `gives every species a fair share of a library`() {
        val counts = (1L..600L).groupingBy { pondSpecFor(it).species }.eachCount()

        PondSpecies.all.forEach { species -> (counts.getValue(species) > 60) shouldBe true }
    }

    @Test
    fun `names a known species for any id`() {
        val ids = listOf(0L, 1L, -1L, Long.MAX_VALUE, Long.MIN_VALUE, 123_456_789_012L)

        ids.forEach { id -> PondSpecies.all shouldContain pondSpecFor(id).species }
    }
}
