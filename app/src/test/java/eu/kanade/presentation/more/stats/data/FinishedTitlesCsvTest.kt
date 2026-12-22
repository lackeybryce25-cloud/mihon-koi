package eu.kanade.presentation.more.stats.data

import eu.kanade.tachiyomi.data.track.anilist.AnilistYearEntry
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test

class FinishedTitlesCsvTest {

    @Test
    fun `only finished titles are listed, the newest first and undated ones last`() {
        val rows = rows(
            entry("Undated", finished = null),
            entry("Older", finished = LocalDate(2025, 3, 1)),
            entry("Newer", finished = LocalDate(2026, 3, 1)),
            entry("Still reading", finished = null, isCompleted = false),
        )

        rows.drop(1).map { it.split(",")[1] } shouldBe listOf("Newer", "Older", "Undated")
    }

    @Test
    fun `commas and quotes in a title stay in one cell`() {
        rows(entry("Goodbye, \"Eri\"", finished = LocalDate(2026, 1, 2)))[1] shouldBe
            "Manga,\"Goodbye, \"\"Eri\"\"\",85,,2026-01-02,12,\"Drama, Romance\""
    }

    private fun rows(vararg entries: AnilistYearEntry): List<String> {
        return entries.toList().toFinishedTitlesCsv().removePrefix("\uFEFF").split("\r\n")
    }

    private fun entry(title: String, finished: LocalDate?, isCompleted: Boolean = true) = AnilistYearEntry(
        isAnime = false,
        progress = 12,
        score = 85,
        startedAt = null,
        completedAt = finished,
        episodes = null,
        duration = null,
        genres = listOf("Drama", "Romance"),
        title = title,
        isCompleted = isCompleted,
    )
}
