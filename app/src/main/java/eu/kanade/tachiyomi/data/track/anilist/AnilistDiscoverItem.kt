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
    /** Whether it is on the user's AniList list as Planning, which is also [onList]. */
    val planning: Boolean = false,
    /** The title this one is recommended for being like, on Because you read or watched. */
    val because: String? = null,
)

/** One entry's page on Discover: what AniList says about it and what it recommends next to it. */
data class AnilistDiscoverDetail(
    val item: AnilistDiscoverItem,
    val isAnime: Boolean,
    val description: String?,
    /** Format and status as AniList names them, like TV or FINISHED. */
    val format: String?,
    val status: String?,
    /** Episodes for anime and chapters for manga, when AniList knows them. */
    val count: Int?,
    val year: Int?,
    val studios: List<String>,
    val recommendations: List<AnilistDiscoverItem>,
    /** Everything AniList knows it as, the English and original names first. */
    val names: List<String>,
)

/** One page of [items] of a filtered search, and whether AniList has [hasNextPage] after it. */
data class AnilistDiscoverPage(val items: List<AnilistDiscoverItem>, val hasNextPage: Boolean)
