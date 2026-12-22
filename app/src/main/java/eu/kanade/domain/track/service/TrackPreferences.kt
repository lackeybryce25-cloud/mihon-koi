package eu.kanade.domain.track.service

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.domain.track.model.AutoTrackState
import eu.kanade.tachiyomi.data.track.Tracker
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.kitsu.Kitsu
import eu.kanade.tachiyomi.data.track.mangabaka.MangaBaka
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore
import tachiyomi.core.common.preference.getEnum

@Inject
@SingleIn(AppScope::class)
class TrackPreferences(
    private val preferenceStore: PreferenceStore,
) {

    fun trackUsername(tracker: Tracker) = preferenceStore.getString(
        Preference.privateKey("pref_mangasync_username_${tracker.id}"),
        "",
    )

    fun trackDisplayUsername(tracker: Tracker) = preferenceStore.getString(
        Preference.privateKey("pref_mangasync_displayname_${tracker.id}"),
        "",
    )

    fun trackPassword(tracker: Tracker) = preferenceStore.getString(
        Preference.privateKey("pref_mangasync_password_${tracker.id}"),
        "",
    )

    fun trackAuthExpired(tracker: Tracker) = preferenceStore.getBoolean(
        Preference.privateKey("pref_tracker_auth_expired_${tracker.id}"),
        false,
    )

    fun setCredentials(tracker: Tracker, username: String, password: String) {
        trackUsername(tracker).set(username)
        trackPassword(tracker).set(password)
        trackAuthExpired(tracker).set(false)
    }

    fun trackToken(tracker: Tracker) = preferenceStore.getString(Preference.privateKey("track_token_${tracker.id}"), "")

    val anilistScoreType: Preference<String> = preferenceStore.getString("anilist_score_type", Anilist.POINT_10)

    val kitsuScoreType: Preference<String> = preferenceStore.getString("kitsu_score_type", Kitsu.RATING_ADVANCED)

    val mangabakaDefaultStatus: Preference<String> = preferenceStore.getString(
        "mangabaka_default_status",
        MangaBaka.PREF_PTR,
    )
    val mangabakaScoreType: Preference<String> = preferenceStore.getString("mangabaka_score_type", MangaBaka.STEP_1)

    val autoUpdateTrack: Preference<Boolean> = preferenceStore.getBoolean("pref_auto_update_manga_sync_key", true)

    val twoWaySync: Preference<Boolean> = preferenceStore.getBoolean("pref_two_way_track_sync", true)

    val anilistDefaultSource: Preference<Long> = preferenceStore.getLong("pref_anilist_default_source", -1L)

    /**
     * "mangaId:status" for each manga the AniList library sync last put in line with AniList. Never restored from a
     * backup, as the ids belong to the library the backup came from.
     */
    val anilistSyncedStatuses: Preference<Set<String>> = preferenceStore.getStringSet(
        ANILIST_SYNCED_STATUSES_KEY,
        emptySet(),
    )

    /** Whether the AniList library sync reuses the matches it found last time instead of searching again. */
    val anilistQuickSync: Preference<Boolean> = preferenceStore.getBoolean("pref_anilist_quick_sync", true)

    /** The matches the AniList library sync last offered to add, as [eu.kanade.domain.track.model.FoundMatch]. */
    val anilistFoundMatches: Preference<Set<String>> = preferenceStore.getStringSet(
        "pref_anilist_found_matches",
        emptySet(),
    )

    val autoUpdateTrackOnMarkRead: Preference<AutoTrackState> = preferenceStore.getEnum(
        "pref_auto_update_manga_on_mark_read",
        AutoTrackState.ALWAYS,
    )

    companion object {
        const val ANILIST_SYNCED_STATUSES_KEY = "pref_anilist_synced_statuses"
    }
}
