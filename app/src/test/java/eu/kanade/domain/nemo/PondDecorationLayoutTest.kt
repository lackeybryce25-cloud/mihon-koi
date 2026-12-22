package eu.kanade.domain.nemo

import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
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
    fun `every drawing has a key of its own`() {
        val keys = decorationSpots(PondDecoration.entries, PondDecorationDensity.LUSH, bands = 4).map { it.key }

        keys.distinct().size shouldBe keys.size
    }

    @Test
    fun `only the drawing that was moved changes place`() {
        val spots = decorationSpots(PondDecoration.entries, PondDecorationDensity.LUSH, bands = 3)
        val target = spots.last()

        val moved = spots.movedTo(mapOf(target.key to 0.4f))

        moved.last() shouldBe target.copy(x = 0.4f)
        moved.dropLast(1) shouldBe spots.dropLast(1)
    }

    @Test
    fun `a place for a drawing the pond doesn't have changes nothing`() {
        val spots = decorationSpots(PondDecoration.entries, PondDecorationDensity.NORMAL, bands = 1)

        spots.movedTo(mapOf("CORAL:3:0" to 0.4f)) shouldBe spots
    }

    @Test
    fun `saved places are read back and kept inside the pond`() {
        val places = mapOf("CORAL:0:0" to 0.25f, "LANTERN:1:0" to 0.75f)

        parseDecorationPlaces(encodeDecorationPlaces(places)) shouldBe places
        parseDecorationPlaces(setOf("CORAL:0:0|7", "LANTERN:0:0|-2")) shouldBe
            mapOf("CORAL:0:0" to 0.97f, "LANTERN:0:0" to 0.03f)
        parseDecorationPlaces(setOf("CORAL:0:0", "LANTERN:0:0|x", "PEBBLES:0:0|NaN", "")) shouldBe emptyMap()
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
    fun `the first stretch has every decoration at its slot and at the usual size`() {
        val all = PondDecoration.entries
        val spots = decorationSpots(all, PondDecorationDensity.NORMAL, bands = 3).take(all.size)

        spots.map { it.decoration } shouldBe all
        spots.zip(all).forEach { (spot, decoration) -> (spot.x * 3f) shouldBe (decoration.slot plusOrMinus 0.0001f) }
        spots.all { it.size == 1f && !it.flipped } shouldBe true
    }

    @Test
    fun `later stretches are mirrored across the pond and varied`() {
        val spots = decorationSpots(listOf(PondDecoration.CORAL), PondDecorationDensity.NORMAL, bands = 2)

        spots.size shouldBe 2
        val mirroredSlot = 1f - PondDecoration.CORAL.slot
        (spots[1].x * 2f - 1f) shouldBe (mirroredSlot plusOrMinus 0.061f)
        (spots[1].size in 0.85f..1.15f) shouldBe true
    }

    @Test
    fun `later stretches are not a copy of the first`() {
        val spots = decorationSpots(everything, PondDecorationDensity.NORMAL, bands = 4)
        val inStretch = spots.groupBy { (it.x * 4f).toInt().coerceAtMost(3) }

        val first = inStretch.getValue(0).map { it.decoration to it.size }
        (1..3).forEach { stretch ->
            inStretch.getValue(stretch).map { it.decoration to it.size } shouldNotBe first
        }
        spots.drop(everything.size).any { it.flipped } shouldBe true
    }

    @Test
    fun `ground cover is in every stretch and the first stretch keeps everything`() {
        val all = PondDecoration.entries
        val spots = decorationSpots(all, PondDecorationDensity.NORMAL, bands = 4)

        listOf(PondDecoration.PEBBLES, PondDecoration.SEAWEED, PondDecoration.CORAL).forEach { cover ->
            spots.count { it.decoration == cover } shouldBe 4
        }
        all.forEach { decoration -> spots.any { it.decoration == decoration } shouldBe true }
    }

    @Test
    fun `some stretches leave out decorations that stand alone`() {
        val spots = decorationSpots(everything, PondDecorationDensity.NORMAL, bands = 4)

        spots.size shouldBeLessThan everything.size * 4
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
    fun `nothing is drawn with decorations off`() {
        decorationSpots(everything, PondDecorationDensity.OFF, bands = 3) shouldBe emptyList()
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
