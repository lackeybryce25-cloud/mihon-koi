package eu.kanade.presentation.more.stats.data

import eu.kanade.tachiyomi.data.track.anilist.AnilistYearEntry
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.jupiter.api.Test
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.manga.model.MangaCover
import kotlin.time.Instant

class YearInReviewTest {

    private fun entry(
        isAnime: Boolean = true,
        progress: Int = 0,
        score: Int = 0,
        started: LocalDate? = null,
        completed: LocalDate? = null,
        episodes: Int? = null,
        duration: Int? = null,
        genres: List<String> = emptyList(),
    ) = AnilistYearEntry(isAnime, progress, score, started, completed, episodes, duration, genres)

    private fun read(date: String, duration: Long): HistoryWithRelations {
        return HistoryWithRelations(
            id = 1,
            chapterId = 1,
            mangaId = 1,
            title = "Title",
            chapterNumber = 1.0,
            readAt = Instant.parse("${date}T12:00:00Z"),
            readDuration = duration,
            coverData = MangaCover(mangaId = 1, sourceId = 1, isMangaFavorite = true, url = null, lastModified = null),
        )
    }

    private fun review(vararg entries: AnilistYearEntry) =
        YearInReview.from(entries.toList(), history = emptyList(), year = 2026, zone = TimeZone.UTC)

    @Test
    fun `counts titles by the year they were started and finished`() {
        val result = review(
            entry(started = LocalDate(2026, 1, 5), completed = LocalDate(2026, 2, 1)),
            entry(started = LocalDate(2025, 12, 30), completed = LocalDate(2026, 1, 2)),
            entry(started = LocalDate(2026, 6, 1)),
            entry(started = LocalDate(2025, 3, 1), completed = LocalDate(2025, 4, 1)),
            entry(isAnime = false, started = LocalDate(2026, 3, 3), completed = LocalDate(2026, 3, 9)),
        )

        result.animeStarted shouldBe 2
        result.animeFinished shouldBe 2
        result.mangaStarted shouldBe 1
        result.mangaFinished shouldBe 1
    }

    @Test
    fun `counts a finished show whole and an unfinished one as far as it got`() {
        val result = review(
            entry(progress = 12, episodes = 12, duration = 20, completed = LocalDate(2026, 5, 1)),
            entry(progress = 3, episodes = 24, duration = 25, started = LocalDate(2026, 5, 1)),
        )

        result.episodesWatched shouldBe 15
        result.minutesWatched shouldBe 12 * 20 + 3 * 25
    }

    @Test
    fun `uses a default length for episodes without one and the progress for shows without a count`() {
        val result = review(entry(progress = 10, completed = LocalDate(2026, 5, 1)))

        result.episodesWatched shouldBe 10
        result.minutesWatched shouldBe 10 * YearInReview.DEFAULT_EPISODE_MINUTES
    }

    @Test
    fun `averages only scored titles finished in the year`() {
        val result = review(
            entry(score = 80, completed = LocalDate(2026, 1, 1)),
            entry(score = 60, completed = LocalDate(2026, 2, 1)),
            entry(score = 0, completed = LocalDate(2026, 3, 1)),
            entry(score = 100, completed = LocalDate(2025, 3, 1)),
        )

        result.meanScore shouldBe 70.0
    }

    @Test
    fun `has no mean score when nothing was scored`() {
        review(entry(completed = LocalDate(2026, 1, 1))).meanScore shouldBe null
    }

    @Test
    fun `ranks genres by count then name and keeps five`() {
        val result = review(
            entry(started = LocalDate(2026, 1, 1), genres = listOf("Drama", "Action", "Comedy")),
            entry(started = LocalDate(2026, 1, 2), genres = listOf("Drama", "Comedy", "Horror", "Sports", "Music")),
            entry(started = LocalDate(2026, 1, 3), genres = listOf("Drama")),
            entry(started = LocalDate(2025, 1, 3), genres = listOf("Mecha")),
        )

        result.topGenres shouldBe listOf("Drama", "Comedy", "Action", "Horror", "Music")
    }

    @Test
    fun `takes chapters and the streak from the history of the year only`() {
        val history = listOf("2025-12-31", "2026-01-01", "2026-01-02", "2026-01-02", "2026-03-01")
            .map { read(it, duration = 1000L) }

        val result = YearInReview.from(emptyList(), history, year = 2026, zone = TimeZone.UTC)

        result.chaptersRead shouldBe 4
        result.readDuration shouldBe 4000L
        result.longestStreak shouldBe 2
    }

    @Test
    fun `is empty when nothing happened in the year`() {
        review(entry(started = LocalDate(2024, 1, 1))).isEmpty shouldBe true
    }
}
