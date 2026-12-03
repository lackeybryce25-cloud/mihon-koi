package eu.kanade.tachiyomi.data.track.anilist

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** One entry of the user's AniList anime list. */
data class AnilistAnimeEntry(
    val libraryId: Long,
    val mediaId: Long,
    val title: String,
    val status: Long,
    val progress: Int,
    /** Out of 100, whatever score format the user picked on AniList, and 0 when unscored. */
    val score: Int,
    val startedAt: LocalDate?,
    val completedAt: LocalDate?,
    val episodes: Int?,
    val description: String?,
    val genres: List<String>,
    val coverUrl: String?,
    val nextEpisode: NextEpisode?,
    val streamingLinks: List<StreamingLink>,
) {

    /** The next episode to air, which AniList only knows for shows still airing. */
    data class NextEpisode(
        val number: Int,
        val airsAt: Instant,
    )

    /** A legal streaming site AniList lists for the anime. */
    data class StreamingLink(
        val site: String,
        val url: String,
    )
}
