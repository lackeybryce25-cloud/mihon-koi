package eu.kanade.presentation.more.settings.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.nemo.PondDecorationDensity
import eu.kanade.domain.nemo.PondDecorationTint
import eu.kanade.domain.nemo.PondEggNames
import eu.kanade.domain.nemo.PondSize
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.theme.AQUARIUM_MAX_FISH
import eu.kanade.tachiyomi.data.backup.create.BackupCreateWorker
import eu.kanade.tachiyomi.data.backup.create.BackupCreator
import eu.kanade.tachiyomi.data.backup.create.BackupOptions
import eu.kanade.tachiyomi.data.backup.restore.BackupRestoreWorker
import eu.kanade.tachiyomi.data.backup.restore.RestoreOptions
import eu.kanade.tachiyomi.data.nemo.NewEpisodeWorker
import eu.kanade.tachiyomi.data.nemo.OfflineCompanionWorker
import eu.kanade.tachiyomi.util.system.launchOrToast
import eu.kanade.tachiyomi.util.system.toast
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.AnilistLibrarySyncRoute
import mihon.core.navigation.DiscoverHiddenRoute
import mihon.core.navigation.DiscoverShelvesRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.PondDecorationsRoute
import mihon.core.navigation.PondNodsRoute
import mihon.core.navigation.StreamingSitesRoute
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Serializable
data object SettingsNemoScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = MR.strings.pref_category_nemo

    @Composable
    override fun getPreferences(): List<Preference> {
        val context = LocalContext.current
        val navigator = LocalNavigator.current
        val trackPreferences = remember { context.appGraph.trackPreferences }
        val nemoPreferences = remember { context.appGraph.nemoPreferences }
        val showAnime by nemoPreferences.showAnime.collectAsState()
        val offlineCompanion by nemoPreferences.offlineCompanion.collectAsState()
        val livingPond by nemoPreferences.livingPond.collectAsState()
        val pondDecorations by nemoPreferences.pondDecorations.collectAsState()
        val sourceManager = remember { context.appGraph.sourceManager }

        val saveSettings = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/*")) {
            if (it == null) return@rememberLauncherForActivityResult
            BackupCreateWorker.startNow(context, it, settingsBackup)
        }
        val chooseSettings = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
            if (it == null) return@rememberLauncherForActivityResult
            BackupRestoreWorker.start(context.workManager, it, settingsRestore)
            context.toast(MR.strings.pref_nemo_settings_restoring)
        }

        val onlineSources by produceState(initialValue = emptyList()) { value = sourceManager.getOnlineSources() }
        val sourceEntries = buildMap {
            put(NO_SOURCE, stringResource(MR.strings.none))
            onlineSources
                .sortedBy { it.name.lowercase() }
                .forEach { put(it.id, "${it.name} (${it.lang})") }
        }

        return listOf(
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_category_tracking),
                preferenceItems = listOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = trackPreferences.twoWaySync,
                        title = stringResource(MR.strings.pref_two_way_track_sync),
                        subtitle = stringResource(MR.strings.pref_two_way_track_sync_summary),
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_category_reader),
                preferenceItems = listOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.autoLongStrip,
                        title = stringResource(MR.strings.pref_nemo_auto_long_strip),
                        subtitle = stringResource(MR.strings.pref_nemo_auto_long_strip_summary),
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_category_pond),
                preferenceItems = listOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.livingPond,
                        title = stringResource(MR.strings.pref_nemo_living_pond),
                        subtitle = stringResource(MR.strings.pref_nemo_living_pond_summary),
                    ),
                    Preference.PreferenceItem.SliderPreference(
                        preference = nemoPreferences.aquariumFish,
                        valueRange = 1..AQUARIUM_MAX_FISH,
                        title = stringResource(MR.strings.pref_nemo_aquarium_fish),
                        subtitle = stringResource(MR.strings.pref_nemo_aquarium_fish_summary),
                        visible = livingPond,
                    ),
                    Preference.PreferenceItem.EditTextPreference(
                        preference = nemoPreferences.pondEggs,
                        title = stringResource(MR.strings.pref_nemo_pond_eggs),
                        subtitle = stringResource(MR.strings.pref_nemo_pond_eggs_summary, PondEggNames.joinToString()),
                        visible = livingPond,
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = nemoPreferences.pondSize,
                        entries = PondSize.entries.associateWith { stringResource(it.titleRes()) },
                        title = stringResource(MR.strings.pref_nemo_pond_size),
                        visible = livingPond,
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.pondVisitors,
                        title = stringResource(MR.strings.pref_nemo_pond_visitors),
                        subtitle = stringResource(MR.strings.pref_nemo_pond_visitors_summary),
                        visible = livingPond,
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.pondDecorations,
                        title = stringResource(MR.strings.pref_nemo_pond_decorations),
                        subtitle = stringResource(MR.strings.pref_nemo_pond_decorations_summary),
                        visible = livingPond,
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = nemoPreferences.pondDecorationDensity,
                        entries = PondDecorationDensity.entries.associateWith { stringResource(it.titleRes()) },
                        title = stringResource(MR.strings.pref_nemo_pond_decoration_density),
                        visible = livingPond && pondDecorations,
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = nemoPreferences.pondDecorationTint,
                        entries = PondDecorationTint.entries.associateWith { stringResource(it.titleRes()) },
                        title = stringResource(MR.strings.pref_nemo_pond_decoration_tint),
                        visible = livingPond && pondDecorations,
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.pref_nemo_pond_decorations_choose),
                        subtitle = stringResource(MR.strings.pref_nemo_pond_decorations_choose_summary),
                        visible = livingPond && pondDecorations,
                        onClick = { navigator.push(PondDecorationsRoute) },
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.pref_nemo_pond_nods),
                        subtitle = stringResource(MR.strings.pref_nemo_pond_nods_summary),
                        visible = livingPond,
                        onClick = { navigator.push(PondNodsRoute) },
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.anime_watchlist),
                preferenceItems = listOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.showAnime,
                        title = stringResource(MR.strings.pref_nemo_show_anime),
                        subtitle = stringResource(MR.strings.pref_nemo_show_anime_summary),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.episodeAlerts,
                        title = stringResource(MR.strings.pref_nemo_episode_alerts),
                        subtitle = stringResource(MR.strings.pref_nemo_episode_alerts_summary),
                        visible = showAnime,
                        onValueChanged = {
                            // The new value is only stored once this returns, so the task is set up from it
                            NewEpisodeWorker.setupTask(context, enabled = it)
                            true
                        },
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.streaming_sites),
                        subtitle = stringResource(MR.strings.streaming_sites_summary),
                        visible = showAnime,
                        onClick = { navigator.push(StreamingSitesRoute) },
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.discover),
                preferenceItems = listOf(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.discover_shelves_title),
                        subtitle = stringResource(MR.strings.discover_shelves_summary),
                        onClick = { navigator.push(DiscoverShelvesRoute) },
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.discover_hidden_title),
                        subtitle = stringResource(MR.strings.discover_hidden_summary),
                        onClick = { navigator.push(DiscoverHiddenRoute) },
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_anilist_library_sync),
                preferenceItems = listOf(
                    Preference.PreferenceItem.ListPreference(
                        preference = trackPreferences.anilistDefaultSource,
                        entries = sourceEntries,
                        title = stringResource(MR.strings.pref_anilist_default_source),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.offlineCompanion,
                        title = stringResource(MR.strings.pref_nemo_offline_companion),
                        subtitle = stringResource(MR.strings.pref_nemo_offline_companion_summary),
                        onValueChanged = {
                            OfflineCompanionWorker.setupTask(context, enabled = it)
                            true
                        },
                    ),
                    Preference.PreferenceItem.SliderPreference(
                        preference = nemoPreferences.offlineChapterCount,
                        valueRange = 1..20,
                        title = stringResource(MR.strings.pref_nemo_offline_chapter_count),
                        visible = offlineCompanion,
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = nemoPreferences.skipFinishedInUpdates,
                        title = stringResource(MR.strings.pref_nemo_skip_finished_in_updates),
                        subtitle = stringResource(MR.strings.pref_nemo_skip_finished_in_updates_summary),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = trackPreferences.anilistQuickSync,
                        title = stringResource(MR.strings.pref_anilist_quick_sync),
                        subtitle = stringResource(MR.strings.pref_anilist_quick_sync_summary),
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.pref_anilist_library_sync),
                        subtitle = stringResource(MR.strings.pref_anilist_library_sync_summary),
                        onClick = { navigator.push(AnilistLibrarySyncRoute) },
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_nemo_settings_backup),
                preferenceItems = listOf(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.pref_nemo_settings_save),
                        subtitle = stringResource(MR.strings.pref_nemo_settings_save_summary),
                        onClick = { saveSettings.launchOrToast(context, BackupCreator.getFilename()) },
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.pref_nemo_settings_restore),
                        subtitle = stringResource(MR.strings.pref_nemo_settings_restore_summary),
                        onClick = { chooseSettings.launchOrToast(context, arrayOf("*/*")) },
                    ),
                ),
            ),
        )
    }

    private const val NO_SOURCE = -1L

    private fun PondSize.titleRes(): StringResource = when (this) {
        PondSize.COMPACT -> MR.strings.pond_size_compact
        PondSize.HALF -> MR.strings.pond_size_half
        PondSize.FULL -> MR.strings.pond_size_full
    }

    private fun PondDecorationTint.titleRes(): StringResource = when (this) {
        PondDecorationTint.NATURAL -> MR.strings.pond_tint_natural
        PondDecorationTint.THEMED -> MR.strings.pond_tint_themed
        PondDecorationTint.SOFT -> MR.strings.pond_tint_soft
    }

    private fun PondDecorationDensity.titleRes(): StringResource = when (this) {
        PondDecorationDensity.LIGHT -> MR.strings.pond_density_light
        PondDecorationDensity.NORMAL -> MR.strings.pond_density_normal
        PondDecorationDensity.LUSH -> MR.strings.pond_density_lush
    }

    /** Only the app settings, which hold the fork's own choices, and never the private ones like sign-ins. */
    private val settingsBackup = BackupOptions(
        libraryEntries = false,
        categories = false,
        chapters = false,
        tracking = false,
        history = false,
        readEntries = false,
        appSettings = true,
        extensionStores = false,
        sourceSettings = false,
        privateSettings = false,
    )

    private val settingsRestore = RestoreOptions(
        libraryEntries = false,
        categories = false,
        appSettings = true,
        extensionStores = false,
        sourceSettings = false,
    )
}
