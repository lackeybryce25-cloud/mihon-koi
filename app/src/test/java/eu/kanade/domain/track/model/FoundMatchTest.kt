package eu.kanade.domain.track.model

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class FoundMatchTest {

    @Test
    fun `a match reads back as it was stored`() {
        val match = FoundMatch(
            mediaId = 30013,
            sourceId = 2499283573021220255,
            url = "/manga/one-piece",
            title = "One Piece",
            thumbnailUrl = null,
            score = 0.92,
        )

        FoundMatch.decode(match.encode()) shouldBe match
    }

    @Test
    fun `a title spread over lines is stored on one`() {
        val match = FoundMatch(1, 2, "/a", "Two\nLines", "https://example.com/a.jpg", 0.7)

        FoundMatch.decode(match.encode())?.title shouldBe "Two Lines"
    }

    @Test
    fun `a damaged entry is skipped`() {
        FoundMatch.decode("not a match") shouldBe null
    }
}
