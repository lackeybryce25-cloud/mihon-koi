package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondFoodTest {

    @Test
    fun `nobody goes when the pond is empty`() {
        fishForFood(emptyList()) shouldBe emptyList()
    }

    @Test
    fun `a lone fish goes`() {
        fishForFood(listOf(500f)) shouldBe listOf(0)
    }

    @Test
    fun `only the nearest goes when the others are far behind`() {
        fishForFood(listOf(400f, 40f, 300f)) shouldBe listOf(1)
    }

    @Test
    fun `the second nearest joins when it is nearly as close`() {
        fishForFood(listOf(120f, 100f, 400f)) shouldBe listOf(1, 0)
    }

    @Test
    fun `a pellet right on top of one fish still lets a fish just beside it join`() {
        fishForFood(listOf(0f, 20f, 300f)) shouldBe listOf(0, 1)
    }

    @Test
    fun `never sends more than two`() {
        fishForFood(listOf(10f, 10f, 10f, 10f)).size shouldBe 2
    }

    @Test
    fun `a pellet starts where it was dropped and ends on the floor`() {
        foodHeightAt(startY = 20f, floor = 120f, elapsedMillis = 0, sinkMillis = 2_000) shouldBe 20f
        foodHeightAt(startY = 20f, floor = 120f, elapsedMillis = 2_000, sinkMillis = 2_000) shouldBe 120f
    }

    @Test
    fun `a pellet is halfway down at half the time and never goes past the floor`() {
        foodHeightAt(20f, 120f, 1_000, 2_000) shouldBe 70f
        foodHeightAt(20f, 120f, 9_000, 2_000) shouldBe 120f
    }
}
