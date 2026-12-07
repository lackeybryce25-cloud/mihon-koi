package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondSwimTest {

    @Test
    fun `the same title always swims the same way`() {
        pondSwimFor(42L) shouldBe pondSwimFor(42L)
    }

    @Test
    fun `keeps every trait in its range`() {
        (1L..1_000L).map(::pondSwimFor).forEach { swim ->
            (swim.reachX in PondSwim.REACH_X) shouldBe true
            (swim.reachY in PondSwim.REACH_Y) shouldBe true
            (swim.bobs in PondSwim.BOBS) shouldBe true
            (swim.phase >= 0f && swim.phase < 1f) shouldBe true
        }
    }

    @Test
    fun `gives a library every tempo and every bob count`() {
        val swims = (1L..200L).map(::pondSwimFor)

        swims.map { it.tempo }.toSet() shouldBe PondTempo.entries.toSet()
        swims.map { it.bobs }.toSet() shouldBe PondSwim.BOBS.toSet()
    }

    @Test
    fun `names a swim for any id`() {
        val ids = listOf(0L, 1L, -1L, Long.MAX_VALUE, Long.MIN_VALUE, 123_456_789_012L)

        ids.forEach { id -> (pondSwimFor(id).reachX in PondSwim.REACH_X) shouldBe true }
    }
}
