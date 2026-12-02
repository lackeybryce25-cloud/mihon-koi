package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.icerock.moko.resources.StringResource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import eu.kanade.tachiyomi.util.system.openInBrowser
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.Refresh
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun AnimeWatchlistScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<AnimeWatchlistViewModel>()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { context.toast(it) }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.anime_watchlist),
                navigateUp = navigator::pop,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_webview_refresh),
                                icon = MaterialSymbols.Rounded.Refresh,
                                onClick = viewModel::load,
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        when (val current = state) {
            AnimeWatchlistViewModel.State.Loading -> LoadingScreen(Modifier.padding(contentPadding))
            AnimeWatchlistViewModel.State.NotLoggedIn -> EmptyScreen(
                message = stringResource(MR.strings.anilist_sync_not_logged_in),
                modifier = Modifier.padding(contentPadding),
            )
            is AnimeWatchlistViewModel.State.Error -> EmptyScreen(
                message = stringResource(MR.strings.anime_watchlist_error, current.reason),
                modifier = Modifier.padding(contentPadding),
            )
            is AnimeWatchlistViewModel.State.Ready -> {
                if (current.entries.isEmpty()) {
                    EmptyScreen(
                        message = stringResource(MR.strings.anime_watchlist_empty),
                        modifier = Modifier.padding(contentPadding),
                    )
                } else {
                    Watchlist(
                        entries = current.entries,
                        contentPadding = contentPadding,
                        onOpen = { context.openInBrowser(it) },
                        onNextEpisode = viewModel::markNextEpisodeWatched,
                    )
                }
            }
        }
    }
}

@Composable
private fun Watchlist(
    entries: List<AnilistAnimeEntry>,
    contentPadding: PaddingValues,
    onOpen: (String) -> Unit,
    onNextEpisode: (AnilistAnimeEntry) -> Unit,
) {
    val byStatus = entries.groupBy { it.status }

    LazyColumn(contentPadding = contentPadding) {
        STATUS_ORDER.forEach { (status, titleRes) ->
            val inStatus = byStatus[status].orEmpty().sortedBy { it.title.lowercase() }
            if (inStatus.isEmpty()) return@forEach

            item(key = "header:$status") {
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            items(inStatus, key = { it.libraryId }) { entry ->
                AnimeRow(entry = entry, onOpen = onOpen, onNextEpisode = { onNextEpisode(entry) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimeRow(
    entry: AnilistAnimeEntry,
    onOpen: (String) -> Unit,
    onNextEpisode: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if (entry.episodes != null) {
                        stringResource(MR.strings.anime_watchlist_progress, entry.progress, entry.episodes)
                    } else {
                        stringResource(MR.strings.anime_watchlist_progress_unknown, entry.progress)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entry.status != Anilist.COMPLETED) {
                IconButton(onClick = onNextEpisode) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Add,
                        contentDescription = stringResource(MR.strings.anime_watchlist_next_episode),
                    )
                }
            }
        }

        if (entry.streamingLinks.isEmpty()) {
            Text(
                text = stringResource(MR.strings.anime_watchlist_no_links),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                entry.streamingLinks.forEach { link ->
                    AssistChip(
                        onClick = { onOpen(link.url) },
                        label = { Text(link.site) },
                    )
                }
            }
        }
    }
}

private val STATUS_ORDER: List<Pair<Long, StringResource>> = listOf(
    Anilist.READING to MR.strings.anime_status_watching,
    Anilist.REREADING to MR.strings.anime_status_rewatching,
    Anilist.PLAN_TO_READ to MR.strings.anime_status_planning,
    Anilist.ON_HOLD to MR.strings.anime_status_paused,
    Anilist.COMPLETED to MR.strings.anime_status_completed,
    Anilist.DROPPED to MR.strings.anime_status_dropped,
)

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class AnimeWatchlistViewModel(
    private val trackerManager: TrackerManager,
) : ViewModel() {

    private val anilist get() = trackerManager.aniList

    private val eventChannel = Channel<StringResource>(Channel.BUFFERED)
    val events: Flow<StringResource> = eventChannel.receiveAsFlow()

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Loading)

    init {
        load()
    }

    fun load() {
        if (!anilist.isLoggedIn) {
            state.value = State.NotLoggedIn
            return
        }

        state.value = State.Loading
        viewModelScope.launch(Dispatchers.IO) {
            try {
                state.value = State.Ready(anilist.getAnimeList())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not read the AniList anime list" }
                state.value = State.Error(e.message.orEmpty())
            }
        }
    }

    fun markNextEpisodeWatched(entry: AnilistAnimeEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updated = anilist.markNextEpisodeWatched(entry)
                state.update { current ->
                    if (current !is State.Ready) return@update current
                    current.copy(entries = current.entries.map { if (it.libraryId == entry.libraryId) updated else it })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not update ${entry.title} on AniList" }
                eventChannel.send(MR.strings.anime_watchlist_update_failed)
            }
        }
    }

    sealed interface State {
        data object Loading : State
        data object NotLoggedIn : State
        data class Error(val reason: String) : State
        data class Ready(val entries: List<AnilistAnimeEntry>) : State
    }
}
