package eu.kanade.domain.nemo

import io.kotest.matchers.collections.shouldBeMonotonicallyIncreasing
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondSizeTest {

    @Test
    fun `the living pond and the aquarium grow with the size`() {
        PondSize.entries.map { it.livingHeightDp }.shouldBeMonotonicallyIncreasing()
        PondSize.entries.map { it.aquariumHeightDp }.shouldBeMonotonicallyIncreasing()
    }

    @Test
    fun `the half size is the pond as it was before the setting`() {
        PondSize.HALF.livingHeightDp shouldBe 168
        PondSize.HALF.aquariumHeightDp shouldBe 84
    }

    @Test
    fun `the decoration cap is three, five and six`() {
        PondSize.entries.map { it.decorationCap } shouldBe listOf(3, 5, 6)
    }

    @Test
    fun `a smaller pond draws the newest decorations that fit`() {
        val compact = decorationsToDraw(level = PondMaxLevel, hidden = emptySet(), cap = PondSize.COMPACT.decorationCap)
        val full = decorationsToDraw(level = PondMaxLevel, hidden = emptySet(), cap = PondSize.FULL.decorationCap)

        compact.size shouldBe 3
        full.takeLast(3) shouldBe compact
    }
}
