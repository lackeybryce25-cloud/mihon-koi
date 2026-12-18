package eu.kanade.domain.nemo

import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class EpisodeWheelTest {

    @Test
    fun `a show with a known count runs from zero to the last episode`() {
        episodeWheelRange(progress = 3, episodes = 12) shouldBe 0..12
    }

    @Test
    fun `a progress above the count stays on the wheel`() {
        episodeWheelRange(progress = 14, episodes = 12) shouldBe 0..14
    }

    @Test
    fun `an unknown count leaves room past the progress`() {
        val range = episodeWheelRange(progress = 1100, episodes = null)

        range.first shouldBe 0
        range.last shouldBeGreaterThan 1100
    }

    @Test
    fun `an unknown count has a useful wheel from the start`() {
        episodeWheelRange(progress = 0, episodes = null).last shouldBeGreaterThan 1000
        episodeWheelRange(progress = 0, episodes = 0).last shouldBeGreaterThan 1000
    }
}
