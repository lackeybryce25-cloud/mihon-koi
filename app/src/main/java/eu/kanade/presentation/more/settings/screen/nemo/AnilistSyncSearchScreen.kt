package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.result.LocalResultEventBus
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.presentation.browse.MigrateSearchScreen
import eu.kanade.tachiyomi.extension.ExtensionManager
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.SearchItemResult
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.SearchViewModel
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.interactor.NetworkToLocalManga
import tachiyomi.domain.source.service.SourceManager

/** The title the user picked in [AnilistSyncSearchScreen] for the AniList entry [mediaId]. */
data class AnilistSyncPickEvent(val mediaId: Long, val mangaId: Long)

/** Searches every source the migration screen would, default source first, for a title the sync couldn't match. */
@Composable
fun AnilistSyncSearchScreen(mediaId: Long, query: String) {
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current

    val viewModel = assistedMetroViewModel<AnilistSyncSearchViewModel, AnilistSyncSearchViewModel.Factory> {
        create(query = query)
    }
    val state by viewModel.state.collectAsState()

    MigrateSearchScreen(
        state = state,
        fromSourceId = null,
        navigateUp = navigator::pop,
        onChangeSearchQuery = viewModel::updateSearchQuery,
        onSearch = { viewModel.search() },
        getManga = { viewModel.getManga(it) },
        onChangeSearchFilter = viewModel::setSourceFilter,
        onToggleResults = viewModel::toggleFilterResults,
        onClickSource = {},
        onClickItem = {
            resultEventBus.sendResult(result = AnilistSyncPickEvent(mediaId = mediaId, mangaId = it.id))
            navigator.pop()
        },
        onLongClickItem = { navigator.push(MangaRoute(it.id, true)) },
    )
}

@AssistedInject
class AnilistSyncSearchViewModel(
    @Assisted query: String,
    sourcePreferences: SourcePreferences,
    extensionManager: ExtensionManager,
    networkToLocalManga: NetworkToLocalManga,
    getManga: GetManga,
    preferences: SourcePreferences,
    trackPreferences: TrackPreferences,
    private val sourceManager: SourceManager,
) : SearchViewModel(
    sourcePreferences = sourcePreferences,
    sourceManager = sourceManager,
    extensionManager = extensionManager,
    networkToLocalManga = networkToLocalManga,
    getManga = getManga,
    preferences = preferences,
) {
    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(query: String): AnilistSyncSearchViewModel
    }

    private val defaultSourceId = trackPreferences.anilistDefaultSource.get()
    private val migrationSources = sourcePreferences.migrationSources.get()

    override val sortComparator = { map: Map<Source, SearchItemResult> ->
        compareBy<Source>(
            { it.id != defaultSourceId },
            { (map[it] as? SearchItemResult.Success)?.isEmpty ?: true },
            { "${it.id}" !in pinnedSources },
            { "${it.name.lowercase()} (${it.lang})" },
            // The map is keyed by this order, so two sources must never compare equal
            { it.id },
        )
    }

    init {
        updateState { it.copy(searchQuery = query) }
        search()
    }

    override suspend fun getEnabledSources(): List<Source> {
        val defaultSource = sourceManager.get(defaultSourceId)
        val others = migrationSources
            .mapNotNull { sourceManager.get(it) }
            .ifEmpty { super.getEnabledSources() }
        return (listOfNotNull(defaultSource) + others).distinctBy { it.id }
    }
}
