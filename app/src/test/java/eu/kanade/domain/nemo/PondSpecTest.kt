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
