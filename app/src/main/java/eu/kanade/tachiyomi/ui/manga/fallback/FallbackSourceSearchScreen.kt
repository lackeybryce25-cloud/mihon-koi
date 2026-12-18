package eu.kanade.tachiyomi.ui.manga.fallback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.result.LocalResultEventBus
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.presentation.browse.MigrateSearchScreen
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.MigrateSourceSearchRoute

/** [pickedMangaId], a search result on another source, picked as the backup source of [mangaId]. */
data class BackupSourcePicked(val mangaId: Long, val pickedMangaId: Long)

@Composable
fun FallbackSourceSearchScreen(mangaId: Long) {
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current

    val viewModel = assistedMetroViewModel<FallbackSourceSearchViewModel, FallbackSourceSearchViewModel.Factory> {
        create(mangaId = mangaId)
    }
    val state by viewModel.state.collectAsState()

    MigrateSearchScreen(
        state = state,
        fromSourceId = state.from?.source,
        navigateUp = navigator::pop,
        onChangeSearchQuery = viewModel::updateSearchQuery,
        onSearch = { viewModel.search() },
        getManga = { viewModel.getManga(it) },
        onChangeSearchFilter = viewModel::setSourceFilter,
        onToggleResults = viewModel::toggleFilterResults,
        onClickSource = { navigator.push(MigrateSourceSearchRoute(mangaId, it.id, state.searchQuery)) },
        onClickItem = {
            resultEventBus.sendResult(result = BackupSourcePicked(mangaId = mangaId, pickedMangaId = it.id))
            navigator.pop()
        },
        onLongClickItem = { navigator.push(MangaRoute(it.id, true)) },
    )
}
