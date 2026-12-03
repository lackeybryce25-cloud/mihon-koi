package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.SavedStreamingLink
import eu.kanade.domain.nemo.StreamingSite
import eu.kanade.domain.nemo.isWebAddress
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import eu.kanade.tachiyomi.util.system.copyToClipboard
import eu.kanade.tachiyomi.util.system.openInBrowser
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.Edit
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Schedule
import tachiyomi.core.common.preference.toggle
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import kotlin.time.Clock
import kotlin.time.Instant

/** @param navigateUp null where the watchlist is a tab of its own. */
@Composable
fun AnimeWatchlistScreen(navigateUp: (() -> Unit)?) {
    val context = LocalContext.current
    val viewModel = metroViewModel<AnimeWatchlistViewModel>()
    val state by viewModel.state.collectAsState()
    val sites by viewModel.sites.collectAsState()
    val savedLinks by viewModel.savedLinks.collectAsState()
    val sortByAiring by viewModel.sortByAiring.collectAsState()
    var editing by remember { mutableStateOf<AnilistAnimeEntry?>(null) }

    editing?.let { entry ->
        SavedLinksDialog(
            title = entry.title,
            links = savedLinks.filter { it.mediaId == entry.mediaId },
            onAdd = { name, address -> viewModel.saveLink(SavedStreamingLink(entry.mediaId, name, address)) },
            onRemove = viewModel::removeLink,
            onDismissRequest = { editing = null },
        )
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { context.toast(it) }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.anime_watchlist),
                navigateUp = navigateUp,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.anime_watchlist_sort_by_airing),
                                icon = MaterialSymbols.Rounded.Schedule,
                                iconTint = if (sortByAiring) MaterialTheme.colorScheme.primary else null,
                                onClick = viewModel::toggleSortByAiring,
                            ),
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
                        sortByAiring = sortByAiring,
                        sites = sites,
                        savedLinks = savedLinks,
                        contentPadding = contentPadding,
                        onEditLinks = { editing = it },
                        onOpen = { address, title ->
                            // Most sites can't be opened at a show, so the title is ready to paste into their search
                            context.copyToClipboard(title, title)
                            context.openInBrowser(address)
                        },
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
    sortByAiring: Boolean,
    sites: List<StreamingSite>,
    savedLinks: List<SavedStreamingLink>,
    contentPadding: PaddingValues,
    onEditLinks: (AnilistAnimeEntry) -> Unit,
    onOpen: (address: String, title: String) -> Unit,
    onNextEpisode: (AnilistAnimeEntry) -> Unit,
) {
    val byStatus = entries.groupBy { it.status }

    LazyColumn(contentPadding = contentPadding) {
        STATUS_ORDER.forEach { (status, titleRes) ->
            val byTitle = compareBy<AnilistAnimeEntry> { it.title.lowercase() }
            val order = if (sortByAiring) {
                compareBy<AnilistAnimeEntry, Instant?>(nullsLast<Instant>()) { it.nextEpisode?.airsAt }.then(byTitle)
            } else {
                byTitle
            }
            val inStatus = byStatus[status].orEmpty().sortedWith(order)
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
                AnimeRow(
                    entry = entry,
                    sites = sites,
                    savedLinks = savedLinks.filter { it.mediaId == entry.mediaId },
                    onOpen = { address -> onOpen(address, entry.title) },
                    onEditLinks = { onEditLinks(entry) },
                    onNextEpisode = { onNextEpisode(entry) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimeRow(
    entry: AnilistAnimeEntry,
    sites: List<StreamingSite>,
    savedLinks: List<SavedStreamingLink>,
    onOpen: (String) -> Unit,
    onEditLinks: () -> Unit,
    onNextEpisode: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MangaCover.Book(
                data = entry.coverUrl,
                contentDescription = entry.title,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .width(48.dp),
            )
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
                entry.nextEpisode?.let { nextEpisode ->
                    Text(
                        text = nextEpisodeText(nextEpisode),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            IconButton(onClick = onEditLinks) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Edit,
                    contentDescription = stringResource(MR.strings.action_edit),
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

        if (entry.streamingLinks.isEmpty() && savedLinks.isEmpty() && sites.isEmpty()) {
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
                savedLinks.forEach { link ->
                    AssistChip(
                        onClick = { onOpen(link.address) },
                        label = { Text(link.name) },
                    )
                }
                sites.forEach { site ->
                    AssistChip(
                        onClick = { onOpen(site.address) },
                        label = { Text(site.name) },
                    )
                }
            }
        }
    }
}

@Composable
private fun nextEpisodeText(nextEpisode: AnilistAnimeEntry.NextEpisode): String {
    val untilAiring = nextEpisode.airsAt - Clock.System.now()
    if (!untilAiring.isPositive()) {
        return stringResource(MR.strings.anime_watchlist_airing_now, nextEpisode.number)
    }
    return untilAiring.toComponents { days, hours, minutes, _, _ ->
        when {
            days > 0 -> stringResource(MR.strings.anime_watchlist_airs_in_days, nextEpisode.number, days, hours)
            hours > 0 -> stringResource(MR.strings.anime_watchlist_airs_in_hours, nextEpisode.number, hours, minutes)
            else -> stringResource(MR.strings.anime_watchlist_airs_in_minutes, nextEpisode.number, minutes)
        }
    }
}

@Composable
private fun SavedLinksDialog(
    title: String,
    links: List<SavedStreamingLink>,
    onAdd: (name: String, address: String) -> Unit,
    onRemove: (SavedStreamingLink) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    val valid = name.isNotBlank() && isWebAddress(address)

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(MR.strings.streaming_links_yours, title)) },
        text = {
            Column {
                links.forEach { link ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = link.name, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = link.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onRemove(link) }) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Delete,
                                contentDescription = stringResource(MR.strings.action_delete),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(MR.strings.streaming_site_name)) },
                    singleLine = true,
                    modifier = Modifier.padding(top = 8.dp),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(stringResource(MR.strings.streaming_link_address)) },
                    singleLine = true,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    onAdd(name.trim(), address.trim())
                    name = ""
                    address = ""
                },
            ) {
                Text(text = stringResource(MR.strings.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_close))
            }
        },
    )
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
    private val nemoPreferences: NemoPreferences,
) : ViewModel() {

    private val anilist get() = trackerManager.aniList

    private val eventChannel = Channel<StringResource>(Channel.BUFFERED)
    val events: Flow<StringResource> = eventChannel.receiveAsFlow()

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Loading)

    val sites: StateFlow<List<StreamingSite>> = nemoPreferences.streamingSites.changes()
        .map { decodeSites(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, decodeSites(nemoPreferences.streamingSites.get()))

    val sortByAiring: StateFlow<Boolean> = nemoPreferences.watchlistSortByAiring.changes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, nemoPreferences.watchlistSortByAiring.get())

    val savedLinks: StateFlow<List<SavedStreamingLink>> = nemoPreferences.savedStreamingLinks.changes()
        .map { decodeSavedLinks(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, decodeSavedLinks(nemoPreferences.savedStreamingLinks.get()))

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

    fun toggleSortByAiring() {
        nemoPreferences.watchlistSortByAiring.toggle()
    }

    fun saveLink(link: SavedStreamingLink) {
        nemoPreferences.savedStreamingLinks.set(nemoPreferences.savedStreamingLinks.get() + link.encode())
    }

    fun removeLink(link: SavedStreamingLink) {
        nemoPreferences.savedStreamingLinks.set(nemoPreferences.savedStreamingLinks.get() - link.encode())
    }

    private fun decodeSites(stored: Set<String>): List<StreamingSite> {
        return stored.mapNotNull(StreamingSite::decode).sortedBy { it.name.lowercase() }
    }

    private fun decodeSavedLinks(stored: Set<String>): List<SavedStreamingLink> {
        return stored.mapNotNull(SavedStreamingLink::decode).sortedBy { it.name.lowercase() }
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
