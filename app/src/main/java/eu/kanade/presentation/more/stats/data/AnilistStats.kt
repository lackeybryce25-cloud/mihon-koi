package eu.kanade.presentation.more.stats.data

import androidx.compose.runtime.Immutable
import eu.kanade.tachiyomi.data.track.anilist.AnilistYearEntry

/** The user's whole AniList anime and manga lists, boiled down to a mean score and the genres read most. */
@Immutable
data class AnilistStats(val anime: Media, val manga: Media) {

    @Immutable
    data class Media(
        val titles: Int,
        /** Out of 100, or null when nothing on the list is scored. */
        val meanScore: Double?,
        val genres: List<GenreCount>,
    )

    @Immutable
    data class GenreCount(val genre: String, val titles: Int)

    companion object {
        const val TOP_GENRES = 6

        fun from(entries: List<AnilistYearEntry>): AnilistStats {
            return AnilistStats(
                anime = media(entries.filter { it.isAnime }),
                manga = media(entries.filterNot { it.isAnime }),
            )
        }

        private fun media(entries: List<AnilistYearEntry>): Media {
            val scores = entries.map { it.score }.filter { it > 0 }
            val genres = entries
                .flatMap { it.genres }
                .groupingBy { it }
                .eachCount()
                .map { (genre, titles) -> GenreCount(genre, titles) }
                .sortedWith(compareByDescending<GenreCount> { it.titles }.thenBy { it.genre })
                .take(TOP_GENRES)

            return Media(
                titles = entries.size,
                meanScore = scores.takeIf { it.isNotEmpty() }?.average(),
                genres = genres,
            )
        }
    }
}
