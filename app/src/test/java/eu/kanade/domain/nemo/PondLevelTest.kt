package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondLevelTest {

    @Test
    fun `a library with nothing read is level one`() {
        pondLevelFor(0) shouldBe 1
        pondLevelFor(-5) shouldBe 1
    }

    @Test
    fun `each level starts exactly at its chapters`() {
        pondLevelFor(24) shouldBe 1
        pondLevelFor(25) shouldBe 2
        pondLevelFor(99) shouldBe 2
        pondLevelFor(100) shouldBe 3
        pondLevelFor(999) shouldBe 6
        pondLevelFor(1000) shouldBe 7
        pondLevelFor(1300) shouldBe 7
        pondLevelFor(1450) shouldBe 8
        pondLevelFor(4999) shouldBe 14
        pondLevelFor(5000) shouldBe 15
    }

    @Test
    fun `the level stops at the top`() {
        pondLevelFor(1_000_000) shouldBe PondMaxLevel
        PondMaxLevel shouldBe 15
    }

    @Test
    fun `the chapters only ever go up`() {
        PondLevelChapters.zipWithNext().all { (lower, higher) -> lower < higher } shouldBe true
    }

    @Test
    fun `removing titles never lowers the level`() {
        pondLevelToShow(chaptersRead = 300, highest = 7) shouldBe 7
        pondLevelToShow(chaptersRead = 0, highest = 12) shouldBe 12
    }

    @Test
    fun `reading more raises the level above the saved one`() {
        pondLevelToShow(chaptersRead = 1450, highest = 7) shouldBe 8
        pondLevelToShow(chaptersRead = 1450, highest = 0) shouldBe 8
    }

    @Test
    fun `a saved level outside the range is held to it`() {
        pondLevelToShow(chaptersRead = 0, highest = 99) shouldBe PondMaxLevel
        pondLevelToShow(chaptersRead = 0, highest = -3) shouldBe 1
    }

    @Test
    fun `the next level asks for its chapters and the top asks for none`() {
        chaptersForNextLevel(7) shouldBe 1450
        chaptersForNextLevel(1) shouldBe 25
        chaptersForNextLevel(PondMaxLevel) shouldBe null
    }

    @Test
    fun `decorations unlock one at a time at their levels`() {
        decorationsToDraw(level = 1, hidden = emptySet()) shouldBe listOf(PondDecoration.PEBBLES)
        decorationsToDraw(level = 7, hidden = emptySet()) shouldBe listOf(
            PondDecoration.PEBBLES,
            PondDecoration.SEAWEED,
            PondDecoration.DRIFTWOOD,
            PondDecoration.LILY_PAD,
            PondDecoration.LOTUS,
            PondDecoration.ROCK_ARCH,
        )
    }

    @Test
    fun `a hidden decoration is left out`() {
        decorationsToDraw(level = 7, hidden = setOf("SEAWEED", "ROCK_ARCH", "DRIFTWOOD", "LOTUS")) shouldBe listOf(
            PondDecoration.PEBBLES,
            PondDecoration.LILY_PAD,
        )
    }

    @Test
    fun `the oldest decoration makes way when more are unlocked than the cap`() {
        val drawn = decorationsToDraw(level = PondMaxLevel, hidden = emptySet())
        drawn.size shouldBe POND_MAX_DECORATIONS
        drawn.first() shouldBe PondDecoration.LOTUS
        drawn.last() shouldBe PondDecoration.SUNKEN_SHIP
    }

    @Test
    fun `a smaller cap keeps the newest`() {
        decorationsToDraw(level = 7, hidden = emptySet(), cap = 3) shouldBe listOf(
            PondDecoration.LILY_PAD,
            PondDecoration.LOTUS,
            PondDecoration.ROCK_ARCH,
        )
    }

    @Test
    fun `every decoration sits inside the pond and the floor ones do not crowd each other`() {
        PondDecoration.entries.all { it.slot in 0.05f..0.95f } shouldBe true

        val floorSlots = PondDecoration.entries.filter { !it.onSurface }.map { it.slot }.sorted()
        floorSlots.zipWithNext().all { (left, right) -> right - left >= 0.09f } shouldBe true
    }

    @Test
    fun `every decoration has its own unlock level and the first one is level one`() {
        val levels = PondDecoration.entries.map { it.unlockLevel }
        levels.distinct() shouldBe levels
        levels.sorted() shouldBe levels
        levels.first() shouldBe 1
        levels.all { it in 1..PondMaxLevel } shouldBe true
    }
}
