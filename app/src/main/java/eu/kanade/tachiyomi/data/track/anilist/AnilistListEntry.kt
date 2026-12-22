package eu.kanade.tachiyomi.data.track.anilist

import eu.kanade.tachiyomi.data.database.models.Track

/**
 * One entry of the user's AniList manga list.
 *
 * @property titles every name AniList knows the manga by, for matching it against a source.
 * @property isNovel whether it is a novel, which AniList keeps in the same list and often under the title of its manga.
 */
data class AnilistListEntry(
    val track: Track,
    val titles: List<String>,
    val isNovel: Boolean = false,
)
