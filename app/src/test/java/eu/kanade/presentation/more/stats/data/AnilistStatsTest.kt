package eu.kanade.presentation.more.stats.data

import eu.kanade.tachiyomi.data.track.anilist.AnilistYearEntry
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AnilistStatsTest {

    private fun entry(isAnime: Boolean, score: Int = 0, vararg genres: String) = AnilistYearEntry(
        isAnime = isAnime,
        progress = 0,
        score = score,
        startedAt = null,
        completedAt = null,
        episodes = null,
        duration = null,
        genres = genres.toList(),
    )

    @Test
    fun `keeps anime and manga apart`() {
        val stats = AnilistStats.from(
            listOf(
                entry(isAnime = true, score = 80, "Action"),
                entry(isAnime = false, score = 60, "Drama"),
                entry(isAnime = false, score = 70, "Drama", "Action"),
            ),
        )

        stats.anime.titles shouldBe 1
        stats.manga.titles shouldBe 2
        stats.anime.meanScore shouldBe 80.0
        stats.manga.meanScore shouldBe 65.0
    }

    @Test
    fun `leaves unscored titles out of the mean`() {
        val stats = AnilistStats.from(listOf(entry(true, 90), entry(true, 0), entry(true, 70)))

        stats.anime.meanScore shouldBe 80.0
    }

    @Test
    fun `has no mean when nothing is scored`() {
        AnilistStats.from(listOf(entry(true))).anime.meanScore shouldBe null
        AnilistStats.from(emptyList()).manga.meanScore shouldBe null
    }

    @Test
    fun `ranks genres by titles then name and keeps six`() {
        val stats = AnilistStats.from(
            listOf(
                entry(true, 0, "Drama", "Action", "Comedy", "Horror"),
                entry(true, 0, "Drama", "Comedy", "Sports", "Music", "Mecha"),
                entry(true, 0, "Drama"),
            ),
        )

        stats.anime.genres shouldBe listOf(
            AnilistStats.GenreCount("Drama", 3),
            AnilistStats.GenreCount("Comedy", 2),
            AnilistStats.GenreCount("Action", 1),
            AnilistStats.GenreCount("Horror", 1),
            AnilistStats.GenreCount("Mecha", 1),
            AnilistStats.GenreCount("Music", 1),
        )
    }
}
