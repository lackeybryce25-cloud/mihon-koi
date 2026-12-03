package eu.kanade.domain.nemo

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

@Inject
@SingleIn(AppScope::class)
class NemoPreferences(
    private val preferenceStore: PreferenceStore,
) {

    /** Anime features are still being built, so they stay out of the way until the user asks for them. */
    val showAnime: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_show_anime", false)

    /** Sites the user added, as [StreamingSite.encode]. */
    val streamingSites: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_streaming_sites", emptySet())

    /** Links the user saved for single anime, as [SavedStreamingLink.encode]. */
    val savedStreamingLinks: Preference<Set<String>> = preferenceStore.getStringSet(
        "pref_nemo_saved_streaming_links",
        emptySet(),
    )

    val watchlistSortByAiring: Preference<Boolean> = preferenceStore.getBoolean(
        "pref_nemo_watchlist_sort_by_airing",
        false,
    )
}
