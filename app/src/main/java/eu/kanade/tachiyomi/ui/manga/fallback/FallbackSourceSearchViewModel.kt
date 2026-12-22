package eu.kanade.tachiyomi.ui.manga.fallback

import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.tachiyomi.extension.ExtensionManager
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.ui.browse.source.globalsearch.SearchViewModel
import kotlinx.coroutines.launch
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.interactor.NetworkToLocalManga
import tachiyomi.domain.source.service.SourceManager

/** Searches other sources for a manga, to pick the one its chapters are read from when its own source fails. */
@AssistedInject
class FallbackSourceSearchViewModel(
    @Assisted val mangaId: Long,
    sourcePreferences: SourcePreferences,
    extensionManager: ExtensionManager,
    networkToLocalManga: NetworkToLocalManga,
    getManga: GetManga,
    preferences: SourcePreferences,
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
        fun create(mangaId: Long): FallbackSourceSearchViewModel
    }

    private val migrationSources = sourcePreferences.migrationSources.get()

    init {
        viewModelScope.launch {
            val manga = getManga.await(mangaId) ?: return@launch
            updateState { it.copy(from = manga, searchQuery = manga.title) }
            search()
        }
    }

    // The sources picked for migrating, as they're the ones the user reads from, and only online ones other than the
    // manga's own, which is what failed
    override suspend fun getEnabledSources(): List<Source> {
        val ownSourceId = state.value.from?.source
        fun List<Source>.usable() = filter { it is HttpSource && it.id != ownSourceId }
        return migrationSources.mapNotNull { sourceManager.get(it) }.usable()
            .ifEmpty { super.getEnabledSources().usable() }
    }
}
