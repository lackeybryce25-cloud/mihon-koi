package eu.kanade.tachiyomi.data.track.anilist

import kotlin.time.Instant

/** One entry of the user's AniList anime list. */
data class AnilistAnimeEntry(
    val libraryId: Long,
    val mediaId: Long,
    val title: String,
    val status: Long,
    val progress: Int,
    val episodes: Int?,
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
