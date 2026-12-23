package eu.kanade.domain.nemo

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore
import tachiyomi.core.common.preference.getEnum

@Inject
@SingleIn(AppScope::class)
class NemoPreferences(
    private val preferenceStore: PreferenceStore,
) {

    /** Anime features are still being built, so they stay out of the way until the user asks for them. */
    val showAnime: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_show_anime", false)

    /** Whether a notification comes when a show being watched airs its next episode. */
    val episodeAlerts: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_episode_alerts", true)

    /** Whether the next unread chapters of what is being read are downloaded in the background on Wi-Fi. */
    val offlineCompanion: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_offline_companion", false)

    /** How many unread chapters the offline companion keeps downloaded for each title. */
    val offlineChapterCount: Preference<Int> = preferenceStore.getInt("pref_nemo_offline_chapter_count", 5)

    /** The bottom tabs the user hid by holding the bar, by name. More is never in it. */
    val hiddenTabs: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_hidden_tabs", emptySet())

    /** Whether the library shows a pond: the living pond for Reading and the aquarium for the other categories. */
    val livingPond: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_living_pond", false)

    /** Whether the library pond is folded away to a thin strip. */
    val livingPondCollapsed: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_living_pond_collapsed", false)

    /** The titles hidden from Discover, each as the AniList id, a bar and the name. */
    val hiddenDiscover: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_discover_hidden", emptySet())

    /** The Discover filters last used on the anime tab, as [DiscoverFilters.encode] writes them. */
    val discoverFiltersAnime: Preference<String> = preferenceStore.getString("pref_nemo_discover_filters_anime", "")

    /** The Discover filters last used on the manga tab, as [DiscoverFilters.encode] writes them. */
    val discoverFiltersManga: Preference<String> = preferenceStore.getString("pref_nemo_discover_filters_manga", "")

    /** Whether the turtle, the jellyfish and the golden koi visit the pond. */
    val pondVisitors: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_pond_visitors", true)

    /** The order of the Discover shelves and which are off, as [parseShelfSettings] reads it. */
    val discoverShelves: Preference<String> = preferenceStore.getString("pref_nemo_discover_shelves", "")

    /** How much of the screen the pond takes, in the library and on the Anime tab. */
    val pondSize: Preference<PondSize> = preferenceStore.getEnum("pref_nemo_pond_size", PondSize.HALF)

    /** How many of the unlocked decorations the pond draws, from none to clusters. */
    val pondDecorationDensity: Preference<PondDecorationDensity> = preferenceStore.getEnum(
        "pref_nemo_pond_decoration_density",
        PondDecorationDensity.NORMAL,
    )

    /** The colors the decorations are drawn in. */
    val pondDecorationTint: Preference<PondDecorationTint> = preferenceStore.getEnum(
        "pref_nemo_pond_decoration_tint",
        PondDecorationTint.NATURAL,
    )

    /** The decorations the user unticked in the gallery, by [PondDecoration] name. */
    val hiddenPondDecorations: Preference<Set<String>> = preferenceStore.getStringSet(
        "pref_nemo_hidden_pond_decorations",
        emptySet(),
    )

    /** Where the user moved decorations to, as [encodeDecorationPlaces] writes them. */
    val pondDecorationPlaces: Preference<Set<String>> = preferenceStore.getStringSet(
        "pref_nemo_pond_decoration_places",
        emptySet(),
    )

    /** The ids of the titles that wait in the pond as eggs until their first chapter is read. Not in backups. */
    val unhatchedEggs: Preference<Set<String>> = preferenceStore.getStringSet(
        Preference.appStateKey("pref_nemo_unhatched_eggs"),
        emptySet(),
    )

    /** The highest pond level reached, so the level never drops when titles are removed. Not in backups. */
    val pondLevel: Preference<Int> = preferenceStore.getInt(Preference.appStateKey("pref_nemo_pond_level"), 0)

    /** How many fish swim through the aquarium of a category that isn't being read. */
    val aquariumFish: Preference<Int> = preferenceStore.getInt("pref_nemo_aquarium_fish", 3)

    /** The user's own pond easter eggs, as `keyword = name` pairs. */
    val pondEggs: Preference<String> = preferenceStore.getString("pref_nemo_pond_eggs", "")

    /** The nod packs the user imported, as [encodePondPacks] writes them. */
    val pondPacks: Preference<String> = preferenceStore.getString("pref_nemo_pond_packs", "")

    /** Where the user dragged each fish of the living pond, as `id|x|y` with x and y from 0 to 1. Not in backups. */
    val pondPositions: Preference<Set<String>> = preferenceStore.getStringSet(
        Preference.appStateKey("pref_nemo_pond_positions"),
        emptySet(),
    )

    /** The fish food in the bank, earned by reading and spent by feeding the pond. Not in backups. */
    val pondPellets: Preference<Int> = preferenceStore.getInt(Preference.appStateKey("pref_nemo_pond_pellets"), 3)

    /** The day, as `yyyy-mm-dd`, that [pondPelletsClaimed] counts for. Not in backups. */
    val pondPelletDay: Preference<String> = preferenceStore.getString(
        Preference.appStateKey("pref_nemo_pond_pellet_day"),
        "",
    )

    /** How many of that day's chapters have already been paid with a pellet. Not in backups. */
    val pondPelletsClaimed: Preference<Int> = preferenceStore.getInt(
        Preference.appStateKey("pref_nemo_pond_pellets_claimed"),
        0,
    )

    /** Where the user dragged each fish of the Anime tab's living pond, as `id|x|y`. Not in backups. */
    val animePondPositions: Preference<Set<String>> = preferenceStore.getStringSet(
        Preference.appStateKey("pref_nemo_anime_pond_positions"),
        emptySet(),
    )

    /** The colors read from each cover, as `id|cover version|body|stripes`, so it is read once. Not in backups. */
    val pondColors: Preference<Set<String>> = preferenceStore.getStringSet(
        Preference.appStateKey("pref_nemo_pond_colors"),
        emptySet(),
    )

    /** The episodes the last check expected, so the next check knows which ones aired. Not part of backups. */
    val episodeSnapshot: Preference<Set<String>> = preferenceStore.getStringSet(
        Preference.appStateKey("pref_nemo_episode_snapshot"),
        emptySet(),
    )

    /** The shows airing soonest, kept for the home screen widget. Not part of backups. */
    val airingSoon: Preference<String> = preferenceStore.getString(Preference.appStateKey("pref_nemo_airing_soon"), "")

    /** Whether library updates leave out the categories of AniList statuses with nothing left to wait for. */
    val skipFinishedInUpdates: Preference<Boolean> = preferenceStore.getBoolean(
        "pref_nemo_skip_finished_in_updates",
        true,
    )

    /** Set once the AniList categories got their starting sort, so the user's own changes are kept after that. */
    val anilistSortDefaultsApplied: Preference<Boolean> = preferenceStore.getBoolean(
        "pref_nemo_anilist_sort_defaults_applied",
        false,
    )

    /** Whether the reader picks long strip for titles that look made for it, unless the title has its own mode. */
    val autoLongStrip: Preference<Boolean> = preferenceStore.getBoolean("pref_nemo_auto_long_strip", true)

    /** Sites the user added, as [StreamingSite.encode]. */
    val streamingSites: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_streaming_sites", emptySet())

    /** Links the user saved for single anime, as [SavedStreamingLink.encode]. */
    val savedStreamingLinks: Preference<Set<String>> = preferenceStore.getStringSet(
        "pref_nemo_saved_streaming_links",
        emptySet(),
    )

    /** Chips the user hid or brought back for single anime, as [ChipChoice.encode]. */
    val chipChoices: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_chip_choices", emptySet())

    /** Diary entries for manga and anime, as [DiaryEntry.encode]. */
    val diaryEntries: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_diary_entries", emptySet())

    /** The library ids of titles finished in the app whose score hasn't been asked for yet. */
    val titlesToScore: Preference<Set<String>> = preferenceStore.getStringSet(
        Preference.appStateKey("pref_nemo_titles_to_score"),
        emptySet(),
    )

    /** Notes for single anime, as [AnimeNote.encode]. */
    val animeNotes: Preference<Set<String>> = preferenceStore.getStringSet("pref_nemo_anime_notes", emptySet())

    val watchlistSortByAiring: Preference<Boolean> = preferenceStore.getBoolean(
        "pref_nemo_watchlist_sort_by_airing",
        false,
    )

    val animeDisplayMode: Preference<AnimeDisplayMode> = preferenceStore.getEnum(
        "pref_nemo_anime_display_mode",
        AnimeDisplayMode.CompactGrid,
    )

    /** Titles per row in the grid display modes, or 0 to fit as many as the screen allows. */
    val animeColumns: Preference<Int> = preferenceStore.getInt("pref_nemo_anime_columns", 0)

    init {
        // Decorations had a switch of their own before OFF was one of the amounts. Not an app migration, as those only
        // run when the version code changes, which it doesn't between releases of the fork
        val oldSwitch = preferenceStore.getBoolean("pref_nemo_pond_decorations", true)
        if (oldSwitch.isSet()) {
            if (!oldSwitch.get()) pondDecorationDensity.set(PondDecorationDensity.OFF)
            oldSwitch.delete()
        }
    }
}
