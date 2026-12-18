package eu.kanade.domain.nemo

import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondDecorationLayoutTest {

    private val everything = decorationsToDraw(level = PondMaxLevel, hidden = emptySet())

    @Test
    fun `a phone is one stretch and a tablet is more`() {
        decorationBandsFor(360f) shouldBe 1
        decorationBandsFor(411f) shouldBe 1
        decorationBandsFor(600f) shouldBe 2
        decorationBandsFor(800f) shouldBe 2
        decorationBandsFor(1000f) shouldBe 3
    }

    @Test
    fun `no pond is drawn in more than four stretches or fewer than one`() {
        decorationBandsFor(5000f) shouldBe 4
        decorationBandsFor(0f) shouldBe 1
        decorationBandsFor(-10f) shouldBe 1
    }

    @Test
    fun `decorations keep their size up to a phone and grow a little on a wide pond`() {
        decorationScaleFor(300f) shouldBe 1f
        decorationScaleFor(360f) shouldBe 1f
        decorationScaleFor(540f) shouldBe (1.1f plusOrMinus 0.0001f)
        decorationScaleFor(720f) shouldBe (1.2f plusOrMinus 0.0001f)
        decorationScaleFor(3000f) shouldBe (1.2f plusOrMinus 0.0001f)
    }

    @Test
    fun `light draws one of each at their slots whatever the width`() {
        val spots = decorationSpots(everything, PondDecorationDensity.LIGHT, bands = 3)

        spots.map { it.decoration } shouldBe everything
        spots.map { it.x } shouldBe everything.map { it.slot }
        spots.all { it.size == 1f } shouldBe true
    }

    @Test
    fun `normal on a phone is the same as light`() {
        decorationSpots(everything, PondDecorationDensity.NORMAL, bands = 1) shouldBe
            decorationSpots(everything, PondDecorationDensity.LIGHT, bands = 1)
    }

    @Test
    fun `normal repeats the decorations for every stretch and mirrors every second one`() {
        val spots = decorationSpots(listOf(PondDecoration.CORAL), PondDecorationDensity.NORMAL, bands = 2)

        spots.size shouldBe 2
        spots[0].x shouldBe (PondDecoration.CORAL.slot / 2f plusOrMinus 0.0001f)
        spots[1].x shouldBe ((1f + 1f - PondDecoration.CORAL.slot) / 2f plusOrMinus 0.0001f)
    }

    @Test
    fun `lush adds copies beside the decorations that grow in groups`() {
        fun copies(decoration: PondDecoration) = decorationSpots(
            decorations = listOf(decoration),
            amount = PondDecorationDensity.LUSH,
            bands = 1,
        ).size

        copies(PondDecoration.PEBBLES) shouldBe 4
        copies(PondDecoration.SEAWEED) shouldBe 3
        copies(PondDecoration.LILY_PAD) shouldBe 3
        copies(PondDecoration.LOTUS) shouldBe 3
        copies(PondDecoration.DRIFTWOOD) shouldBe 1
        copies(PondDecoration.TREASURE_CHEST) shouldBe 1
        copies(PondDecoration.CORAL) shouldBe 3
        copies(PondDecoration.LANTERN) shouldBe 2
        copies(PondDecoration.ROCK_ARCH) shouldBe 1
        copies(PondDecoration.SUNKEN_SHIP) shouldBe 1
    }

    @Test
    fun `the first copy is full size and the ones beside it are smaller`() {
        val spots = decorationSpots(listOf(PondDecoration.PEBBLES), PondDecorationDensity.LUSH, bands = 1)

        spots.first().x shouldBe PondDecoration.PEBBLES.slot
        spots.first().size shouldBe 1f
        spots.drop(1).all { it.size < 1f && it.size > 0f } shouldBe true
    }

    @Test
    fun `every spot stays inside the pond`() {
        PondDecorationDensity.entries.forEach { amount ->
            (1..4).forEach { bands ->
                decorationSpots(PondDecoration.entries, amount, bands).all { it.x in 0.01f..0.99f } shouldBe true
            }
        }
    }

    @Test
    fun `the same pond is laid out the same way each time`() {
        decorationSpots(everything, PondDecorationDensity.LUSH, bands = 3) shouldBe
            decorationSpots(everything, PondDecorationDensity.LUSH, bands = 3)
    }

    @Test
    fun `nothing is drawn when nothing is unlocked or shown`() {
        decorationSpots(emptyList(), PondDecorationDensity.LUSH, bands = 4) shouldBe emptyList()
    }

    @Test
    fun `a band count outside the range is held to it`() {
        decorationSpots(listOf(PondDecoration.PEBBLES), PondDecorationDensity.NORMAL, bands = 9).size shouldBe 4
        decorationSpots(listOf(PondDecoration.PEBBLES), PondDecorationDensity.NORMAL, bands = 0).size shouldBe 1
    }
}
