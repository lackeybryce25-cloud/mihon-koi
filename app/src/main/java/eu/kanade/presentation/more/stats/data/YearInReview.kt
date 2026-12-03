package eu.kanade.presentation.more.stats.data

import androidx.compose.runtime.Immutable
import eu.kanade.tachiyomi.data.track.anilist.AnilistYearEntry
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tachiyomi.domain.history.model.HistoryWithRelations

/**
 * One year of reading and watching. AniList keeps no progress per day, so titles are counted by the year they were
 * started or finished and episodes are worked out from the titles. Chapters and the streak come from the history,
 * where a chapter counts on the day it was last read.
 */
@Immutable
data class YearInReview(
    val year: Int,
    val animeStarted: Int,
    val animeFinished: Int,
    /** Of the shows started or finished in the year, and so an estimate. */
    val episodesWatched: Int,
    val minutesWatched: Int,
    val mangaStarted: Int,
    val mangaFinished: Int,
    val chaptersRead: Int,
    val readDuration: Long,
    val longestStreak: Int,
    /** Out of 100, or null when nothing finished in the year was scored. */
    val meanScore: Double?,
    val topGenres: List<String>,
) {

    val isEmpty: Boolean
        get() = animeStarted + animeFinished + mangaStarted + mangaFinished + chaptersRead == 0

    companion object {
        const val TOP_GENRES = 5
        const val DEFAULT_EPISODE_MINUTES = 24

        fun from(
            entries: List<AnilistYearEntry>,
            history: List<HistoryWithRelations>,
            year: Int,
            zone: TimeZone,
        ): YearInReview {
            val inYear = entries.filter { it.startedAt.isIn(year) || it.completedAt.isIn(year) }
            val anime = inYear.filter { it.isAnime }
            val manga = inYear.filterNot { it.isAnime }
            val finished = inYear.filter { it.completedAt.isIn(year) }

            val episodes = anime.sumOf { it.watchedEpisodes(year) }
            val minutes = anime.sumOf { it.watchedEpisodes(year) * (it.duration ?: DEFAULT_EPISODE_MINUTES) }

            val scores = finished.map { it.score }.filter { it > 0 }
            val reads = history.mapNotNull { item ->
                item.readAt?.let { it.toLocalDateTime(zone).date to item.readDuration }
            }.filter { (date, _) -> date.year == year }

            return YearInReview(
                year = year,
                animeStarted = anime.count { it.startedAt.isIn(year) },
                animeFinished = anime.count { it.completedAt.isIn(year) },
                episodesWatched = episodes,
                minutesWatched = minutes,
                mangaStarted = manga.count { it.startedAt.isIn(year) },
                mangaFinished = manga.count { it.completedAt.isIn(year) },
                chaptersRead = reads.size,
                readDuration = reads.sumOf { (_, duration) -> duration },
                longestStreak = ReadingActivity.longestStreak(reads.map { (date, _) -> date }.toSet()),
                meanScore = scores.takeIf { it.isNotEmpty() }?.average(),
                topGenres = inYear
                    .flatMap { it.genres }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                    .take(TOP_GENRES)
                    .map { it.key },
            )
        }

        private fun LocalDate?.isIn(year: Int) = this?.year == year

        /** A show finished in the year counts whole, one only started counts as far as it got. */
        private fun AnilistYearEntry.watchedEpisodes(year: Int): Int {
            return if (completedAt.isIn(year)) episodes ?: progress else progress
        }
    }
}
