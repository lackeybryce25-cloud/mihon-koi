package eu.kanade.tachiyomi.data.track.anilist

/** One entry of the user's AniList anime list. */
data class AnilistAnimeEntry(
    val libraryId: Long,
    val mediaId: Long,
    val title: String,
    val status: Long,
    val progress: Int,
    val episodes: Int?,
    val coverUrl: String?,
    val streamingLinks: List<StreamingLink>,
) {

    /** A legal streaming site AniList lists for the anime. */
    data class StreamingLink(
        val site: String,
        val url: String,
    )
}
