package eu.kanade.presentation.more.stats

import androidx.compose.runtime.Immutable
import eu.kanade.presentation.more.stats.data.ReadingActivity
import eu.kanade.presentation.more.stats.data.StatsData
import eu.kanade.presentation.more.stats.data.YearInReview

sealed interface YearInReviewState {
    /** Nothing to show: not logged in to AniList, still loading, or the lists could not be loaded. */
    @Immutable
    data object Hidden : YearInReviewState

    @Immutable
    data class Ready(val review: YearInReview) : YearInReviewState
}

sealed interface StatsScreenState {
    @Immutable
    data object Loading : StatsScreenState

    @Immutable
    data class Success(
        val overview: StatsData.Overview,
        val titles: StatsData.Titles,
        val chapters: StatsData.Chapters,
        val trackers: StatsData.Trackers,
        val activity: ReadingActivity,
    ) : StatsScreenState
}
