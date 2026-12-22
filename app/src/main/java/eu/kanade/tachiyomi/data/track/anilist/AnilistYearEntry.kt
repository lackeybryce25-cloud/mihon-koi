package eu.kanade.tachiyomi.data.track.anilist

import kotlinx.datetime.LocalDate

/** What the statistics and the list of finished titles need of one entry on the user's AniList lists. */
data class AnilistYearEntry(
    val isAnime: Boolean,
    val progress: Int,
    /** Out of 100, and 0 when unscored. */
    val score: Int,
    val startedAt: LocalDate?,
    val completedAt: LocalDate?,
    val episodes: Int?,
    /** Minutes per episode. */
    val duration: Int?,
    val genres: List<String>,
    val title: String = "",
    val isCompleted: Boolean = false,
)
