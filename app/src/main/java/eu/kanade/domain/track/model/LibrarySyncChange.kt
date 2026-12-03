package eu.kanade.domain.track.model

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistListEntry
import eu.kanade.tachiyomi.source.model.SManga
import tachiyomi.domain.track.model.Track

/** The AniList list statuses in the order their library categories are kept, each named like the status. */
enum class AnilistListStatus(val trackStatus: Long, val categoryName: String) {
    READING(Anilist.READING, "Reading"),
    PLANNING(Anilist.PLAN_TO_READ, "Planning"),
    PAUSED(Anilist.ON_HOLD, "Paused"),
    COMPLETED(Anilist.COMPLETED, "Completed"),
    DROPPED(Anilist.DROPPED, "Dropped"),
    REREADING(Anilist.REREADING, "Rereading"),
    ;

    companion object {
        /** Holds manga that are in the library but no longer on the AniList list. */
        const val REMOVED_CATEGORY = "Removed"

        /** Statuses whose categories library updates can skip, as the user isn't reading those titles now. */
        val notBeingRead = listOf(PLANNING, COMPLETED, DROPPED)

        fun fromTrackStatus(status: Long): AnilistListStatus? = entries.firstOrNull { it.trackStatus == status }
    }
}

/** One thing the AniList library sync would do, shown to the user before it does anything. */
sealed interface LibrarySyncChange {

    /** Stable across a sync, so the preview can remember what the user ticked. */
    val key: String

    val title: String

    /** Whether it is ticked when the preview opens. */
    val selectedByDefault: Boolean get() = true

    /** Whether it can be applied at all. */
    val applicable: Boolean get() = true

    /** Adds a manga found in a source. */
    data class Add(
        val entry: AnilistListEntry,
        val sourceId: Long,
        val manga: SManga,
        val score: Double,
        /** Chosen by the user from a search, rather than matched by the app. */
        val picked: Boolean = false,
    ) : LibrarySyncChange {
        override val key = "add:${entry.track.remote_id}"
        override val title get() = entry.track.title
        override val selectedByDefault get() = picked || score >= TitleMatcher.CONFIDENT
    }

    /** Tracks a manga that is already in the library without an AniList entry. */
    data class Link(
        val entry: AnilistListEntry,
        val mangaId: Long,
        val libraryTitle: String,
    ) : LibrarySyncChange {
        override val key = "link:${entry.track.remote_id}"
        override val title get() = entry.track.title
    }

    /** Puts a library manga in the category of its AniList status. */
    data class Move(
        val mangaId: Long,
        val track: Track,
        val entry: AnilistListEntry,
        val from: AnilistListStatus?,
        val to: AnilistListStatus,
    ) : LibrarySyncChange {
        override val key = "move:$mangaId"
        override val title get() = entry.track.title
    }

    /** Sets the AniList status of a manga the user moved to another category in the app. */
    data class Push(
        val mangaId: Long,
        val track: Track,
        val libraryId: Long,
        val from: AnilistListStatus,
        val to: AnilistListStatus,
    ) : LibrarySyncChange {
        override val key = "push:$mangaId"
        override val title get() = track.title
    }

    /** The status changed in the app and on AniList since the last sync, so the user picks the one that stays. */
    data class Conflict(
        val mangaId: Long,
        val track: Track,
        val entry: AnilistListEntry,
        val libraryId: Long,
        val inApp: AnilistListStatus,
        val onAnilist: AnilistListStatus,
    ) : LibrarySyncChange {
        override val key = "conflict:$mangaId"
        override val title get() = entry.track.title
        override val selectedByDefault get() = false

        // Nothing is applied until the user has picked a side
        override val applicable get() = false

        fun keepInApp() = Push(mangaId, track, libraryId, from = onAnilist, to = inApp)

        fun keepOnAnilist() = Move(mangaId, track, entry, from = inApp, to = onAnilist)
    }

    /** Moves a manga that is no longer on the AniList list to the Removed category. */
    data class Remove(
        val mangaId: Long,
        override val title: String,
    ) : LibrarySyncChange {
        override val key = "remove:$mangaId"
    }

    /** An AniList entry with no usable match, listed so nothing is dropped silently. */
    data class Unmatched(
        val entry: AnilistListEntry,
        val reason: Reason,
    ) : LibrarySyncChange {
        override val key = "unmatched:${entry.track.remote_id}"
        override val title get() = entry.track.title
        override val selectedByDefault get() = false
        override val applicable get() = false

        enum class Reason { NoSource, NotFound, SearchFailed }
    }
}
