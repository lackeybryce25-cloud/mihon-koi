package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.category.model.Category

class PondFarewellTest {

    private fun category(id: Long, name: String) = Category(id = id, name = name, order = id, flags = 0)

    private val reading = category(1, "Reading")
    private val completed = category(2, "Completed")
    private val paused = category(3, "Paused")

    @Test
    fun `a title that left reading for completed has moved`() {
        hasMovedBetween(listOf(completed), from = 1, to = "Completed") shouldBe true
        hasMovedBetween(listOf(category(9, " completed ")), from = 1, to = "Completed") shouldBe true
    }

    @Test
    fun `a title still in reading has not moved`() {
        hasMovedBetween(listOf(reading, completed), from = 1, to = "Completed") shouldBe false
    }

    @Test
    fun `a title that went anywhere but completed has not moved`() {
        hasMovedBetween(listOf(paused), from = 1, to = "Completed") shouldBe false
        hasMovedBetween(emptyList(), from = 1, to = "Completed") shouldBe false
    }

    @Test
    fun `only the titles that moved say goodbye, in the order they were shown`() {
        farewellsFor(listOf(5, 3, 8, 2), moved = setOf(2L, 3L), alreadySaid = emptySet()) shouldBe listOf(3L, 2L)
    }

    @Test
    fun `a title says goodbye once`() {
        farewellsFor(listOf(3, 2), moved = setOf(2L, 3L), alreadySaid = setOf(3L)) shouldBe listOf(2L)
    }

    @Test
    fun `a sync that moves many titles plays only a few goodbyes`() {
        val shown = (1L..15L).toList()

        farewellsFor(shown, moved = shown.toSet(), alreadySaid = emptySet()) shouldBe listOf(1L, 2L, 3L)
    }

    @Test
    fun `nothing moved means no goodbyes`() {
        farewellsFor(listOf(1, 2), moved = emptySet(), alreadySaid = emptySet()) shouldBe emptyList()
        farewellsFor(emptyList(), moved = setOf(1L), alreadySaid = emptySet()) shouldBe emptyList()
    }

    @Test
    fun `a finished title is a trophy that keeps its own accessory and aura`() {
        val plain = fish(PondEgg())
        val dressed = fish(PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.SIGNAL))

        plain.asFinished(newest = true).egg shouldBe PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.SPARKLES)
        plain.asFinished(newest = false).egg shouldBe PondEgg(aura = PondAura.SPARKLES)
        dressed.asFinished(newest = true).egg shouldBe dressed.egg
        plain.asFinished(newest = false).caughtUp shouldBe true
        fish(PondEgg(), resting = true).asFinished(newest = false).resting shouldBe false
    }

    @Test
    fun `a title finished long ago keeps its own accessory instead of a rain cloud`() {
        val neglected = fish(PondEgg(accessory = PondAccessory.HORNS, quirk = PondQuirk.LOOM), resting = true)

        neglected.shownEgg shouldBe PondEgg(accessory = PondAccessory.RAIN_CLOUD)
        neglected.asFinished(newest = false).shownEgg.accessory shouldBe PondAccessory.HORNS
        fish(PondEgg(), resting = true).asFinished(newest = true).shownEgg.accessory shouldBe PondAccessory.CROWN
    }

    private fun fish(egg: PondEgg, resting: Boolean = false) = PondFish(
        titleId = 1,
        title = "Title",
        progress = 1f,
        hasNewChapters = false,
        caughtUp = false,
        spec = pondSpecFor(1),
        stage = PondStage.ADULT,
        egg = egg,
        resting = resting,
    )
}
