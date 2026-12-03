package eu.kanade.tachiyomi.data.track.anilist

/** A show or manga AniList suggests, for the Discover screen. */
data class AnilistDiscoverItem(
    val mediaId: Long,
    val title: String,
    val coverUrl: String?,
    /** Out of 100, or null when nobody scored it yet. */
    val averageScore: Int?,
    val genres: List<String>,
    /** Whether it is on the user's AniList list already. */
    val onList: Boolean,
)
