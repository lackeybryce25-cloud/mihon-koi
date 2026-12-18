package eu.kanade.domain.nemo

import tachiyomi.domain.track.model.Track

/** What a title in Discover already is to you, from the most to the least that it can be. */
enum class DiscoverMarker { IN_LIBRARY, PLANNING, ON_LIST, NONE }

/** The marker for the title of AniList id [mediaId], given the AniList ids [libraryIds] of the library's titles. */
fun discoverMarkerFor(mediaId: Long, libraryIds: Set<Long>, onList: Boolean, planning: Boolean): DiscoverMarker {
    return when {
        mediaId in libraryIds -> DiscoverMarker.IN_LIBRARY
        planning -> DiscoverMarker.PLANNING
        onList -> DiscoverMarker.ON_LIST
        else -> DiscoverMarker.NONE
    }
}

/** The AniList ids of the library titles that are tracked on AniList, from the saved tracker link of each. */
fun libraryAniListIds(libraryMangaIds: Set<Long>, tracks: Collection<Track>, aniListTrackerId: Long): Set<Long> {
    return tracks
        .filter { it.trackerId == aniListTrackerId && it.mangaId in libraryMangaIds }
        .mapTo(HashSet()) { it.remoteId }
}

/** A title the user hid from Discover, kept with its name so the list of hidden titles can show it. */
data class HiddenDiscover(val mediaId: Long, val title: String) {

    fun encode(): String = "$mediaId$SEPARATOR$title"

    companion object {
        private const val SEPARATOR = '|'

        /** The hidden titles in [saved], by name. A line that is not an id and a name is skipped. */
        fun parseAll(saved: Set<String>): List<HiddenDiscover> {
            return saved
                .mapNotNull { line ->
                    val mediaId = line.substringBefore(SEPARATOR).toLongOrNull() ?: return@mapNotNull null
                    HiddenDiscover(mediaId, line.substringAfter(SEPARATOR, missingDelimiterValue = ""))
                }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
        }
    }
}

/** [saved] with [hidden] added, so a title hidden twice is held once. */
fun withHiddenDiscover(saved: Set<String>, hidden: HiddenDiscover): Set<String> {
    return HiddenDiscover.parseAll(saved).filter { it.mediaId != hidden.mediaId }.map { it.encode() }.toSet() +
        hidden.encode()
}

/** [saved] without the titles of [mediaIds]. */
fun withoutHiddenDiscover(saved: Set<String>, mediaIds: Set<Long>): Set<String> {
    return HiddenDiscover.parseAll(saved).filter { it.mediaId !in mediaIds }.map { it.encode() }.toSet()
}
