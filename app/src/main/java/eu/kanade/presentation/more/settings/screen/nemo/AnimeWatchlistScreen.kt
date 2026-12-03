package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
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
import eu.kanade.domain.nemo.AnimeDisplayMode
import eu.kanade.domain.nemo.ChipChoice
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.SavedStreamingLink
import eu.kanade.domain.nemo.StreamingSite
import eu.kanade.domain.nemo.isChipHidden
import eu.kanade.domain.nemo.isWebAddress
import eu.kanade.domain.nemo.withChipChoice
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.presentation.more.FishLogo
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
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Schedule
import tachiyomi.core.common.preference.toggle
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.FastScrollLazyVerticalGrid
import tachiyomi.presentation.core.components.HeadingItem
import tachiyomi.presentation.core.components.RadioItem
import tachiyomi.presentation.core.components.SliderItem
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.TabText
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import kotlin.time.Instant

/** @param navigateUp null where the anime list is a tab of its own. */
@Composable
fun AnimeWatchlistScreen(navigateUp: (() -> Unit)?) {
    val context = LocalContext.current
    val viewModel = metroViewModel<AnimeWatchlistViewModel>()
    val state by viewModel.state.collectAsState()
    val sites by viewModel.sites.collectAsState()
    val savedLinks by viewModel.savedLinks.collectAsState()
    val sortByAiring by viewModel.sortByAiring.collectAsState()
    val displayMode by viewModel.displayMode.collectAsState()
    val columns by viewModel.columns.collectAsState()
    val chipChoices by viewModel.chipChoices.collectAsState()
    var searchQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var openedLibraryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editing by remember { mutableStateOf<AnilistAnimeEntry?>(null) }
    var showDisplayOptions by remember { mutableStateOf(false) }

    val opened = (state as? AnimeWatchlistViewModel.State.Ready)?.entries
        ?.firstOrNull { it.libraryId == openedLibraryId }
    opened?.let { entry ->
        AnimeSheet(
            entry = entry,
            sites = sites,
            savedLinks = savedLinks.filter { it.mediaId == entry.mediaId },
            choices = chipChoices,
            onOpen = { address ->
                // Most sites can't be opened at a show, so the title is ready to paste into their search
                context.copyToClipboard(entry.title, entry.title)
                context.openInBrowser(address)
            },
            onChoice = viewModel::setChipChoice,
            onEditLinks = { editing = entry },
            onNextEpisode = { viewModel.markNextEpisodeWatched(entry) },
            onDismissRequest = { openedLibraryId = null },
        )
    }

    editing?.let { entry ->
        SavedLinksDialog(
            title = entry.title,
            links = savedLinks.filter { it.mediaId == entry.mediaId },
            onAdd = { name, address -> viewModel.saveLink(SavedStreamingLink(entry.mediaId, name, address)) },
            onRemove = viewModel::removeLink,
            onDismissRequest = { editing = null },
        )
    }

    if (showDisplayOptions) {
        DisplayOptionsSheet(
            displayMode = displayMode,
            columns = columns,
            onDisplayMode = viewModel::setDisplayMode,
            onColumns = viewModel::setColumns,
            onDismissRequest = { showDisplayOptions = false },
        )
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { context.toast(it) }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            SearchToolbar(
                searchQuery = searchQuery,
                onChangeSearchQuery = { searchQuery = it },
                titleContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FishLogo(modifier = Modifier.width(28.dp), showMark = false)
                        Spacer(modifier = Modifier.width(8.dp))
                        AppBarTitle(stringResource(MR.strings.anime_watchlist))
                    }
                },
                navigateUp = navigateUp,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_display_mode),
                                icon = MaterialSymbols.Rounded.FilterList,
                                onClick = { showDisplayOptions = true },
                            ),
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
                val query = searchQuery.orEmpty().trim()
                val shown = current.entries.filter { it.title.contains(query, ignoreCase = true) }
                when {
                    current.entries.isEmpty() -> EmptyScreen(
                        message = stringResource(MR.strings.anime_watchlist_empty),
                        modifier = Modifier.padding(contentPadding),
                    )
                    shown.isEmpty() -> EmptyScreen(
                        message = stringResource(MR.strings.no_results_found),
                        modifier = Modifier.padding(contentPadding),
                    )
                    else -> AnimeContent(
                        entries = shown,
                        sortByAiring = sortByAiring,
                        displayMode = displayMode,
                        columns = columns,
                        contentPadding = contentPadding,
                        onOpen = { openedLibraryId = it.libraryId },
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimeContent(
    entries: List<AnilistAnimeEntry>,
    sortByAiring: Boolean,
    displayMode: AnimeDisplayMode,
    columns: Int,
    contentPadding: PaddingValues,
    onOpen: (AnilistAnimeEntry) -> Unit,
) {
    val byStatus = entries.groupBy { it.status }
    val tabs = STATUS_ORDER.filter { (status, _) -> byStatus.containsKey(status) }
    val pagerState = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()
    val selectedTab = pagerState.currentPage.coerceAtMost(tabs.lastIndex)

    val byTitle = compareBy<AnilistAnimeEntry> { it.title.lowercase() }
    val order = if (sortByAiring) {
        compareBy<AnilistAnimeEntry, Instant?>(nullsLast<Instant>()) { it.nextEpisode?.airsAt }.then(byTitle)
    } else {
        byTitle
    }

    Column(modifier = Modifier.padding(top = contentPadding.calculateTopPadding())) {
        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp,
        ) {
            tabs.forEachIndexed { index, (status, titleRes) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = {
                        TabText(
                            text = stringResource(titleRes),
                            badgeCount = byStatus.getValue(status).size,
                        )
                    },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Top,
        ) { page ->
            AnimePage(
                entries = byStatus.getValue(tabs[page].first).sortedWith(order),
                displayMode = displayMode,
                columns = columns,
                bottomPadding = contentPadding.calculateBottomPadding(),
                onOpen = onOpen,
            )
        }
    }
}

@Composable
private fun AnimePage(
    entries: List<AnilistAnimeEntry>,
    displayMode: AnimeDisplayMode,
    columns: Int,
    bottomPadding: Dp,
    onOpen: (AnilistAnimeEntry) -> Unit,
) {
    if (displayMode == AnimeDisplayMode.List) {
        LazyColumn(contentPadding = PaddingValues(bottom = bottomPadding)) {
            items(entries, key = { it.libraryId }) { entry ->
                AnimeListItem(entry = entry, onClick = { onOpen(entry) })
            }
        }
    } else {
        FastScrollLazyVerticalGrid(
            columns = if (columns == 0) GridCells.Adaptive(128.dp) else GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 8.dp + bottomPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(entries, key = { it.libraryId }) { entry ->
                AnimeGridItem(entry = entry, displayMode = displayMode, onClick = { onOpen(entry) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimeSheet(
    entry: AnilistAnimeEntry,
    sites: List<StreamingSite>,
    savedLinks: List<SavedStreamingLink>,
    choices: List<ChipChoice>,
    onOpen: (String) -> Unit,
    onChoice: (ChipChoice) -> Unit,
    onEditLinks: () -> Unit,
    onNextEpisode: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    var hiding by remember { mutableStateOf<AnimeChip?>(null) }
    val chips = entry.streamingLinks.map { AnimeChip(it.site, it.url, isSiteWide = false) } +
        savedLinks.map { AnimeChip(it.name, it.address, isSiteWide = false) } +
        sites.map { AnimeChip(it.name, it.address, isSiteWide = true) }
    val (hiddenChips, shownChips) = chips.partition {
        isChipHidden(entry.mediaId, it.address, it.isSiteWide, savedLinks, choices)
    }

    hiding?.let { chip ->
        AlertDialog(
            onDismissRequest = { hiding = null },
            title = { Text(text = stringResource(MR.strings.anime_chip_hide_title, chip.label)) },
            text = { Text(text = stringResource(MR.strings.anime_chip_hide_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChoice(ChipChoice(entry.mediaId, chip.address, hidden = true))
                        hiding = null
                    },
                ) {
                    Text(text = stringResource(MR.strings.anime_chip_hide))
                }
            },
            dismissButton = {
                TextButton(onClick = { hiding = null }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }

    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = entry.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = progressText(entry),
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

            if (chips.isEmpty()) {
                Text(
                    text = stringResource(MR.strings.anime_watchlist_no_links),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shownChips.forEach { chip ->
                    LinkChip(
                        label = chip.label,
                        onClick = { onOpen(chip.address) },
                        onLongClick = { hiding = chip },
                    )
                }
            }

            if (hiddenChips.isNotEmpty()) {
                Text(
                    text = stringResource(MR.strings.anime_chip_hidden_sites),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    hiddenChips.forEach { chip ->
                        AssistChip(
                            onClick = { onChoice(ChipChoice(entry.mediaId, chip.address, hidden = false)) },
                            label = { Text(chip.label) },
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (entry.status != Anilist.COMPLETED) {
                    Button(onClick = onNextEpisode) {
                        Text(text = stringResource(MR.strings.anime_watchlist_next_episode))
                    }
                }
                OutlinedButton(onClick = onEditLinks) {
                    Text(text = stringResource(MR.strings.action_edit))
                }
            }
        }
    }
}

/** A link to open for one anime, either from AniList, saved for it or for a whole [isSiteWide] site. */
private data class AnimeChip(
    val label: String,
    val address: String,
    val isSiteWide: Boolean,
)

/** Looks like an assist chip but also reacts to a long press, which chips don't offer. */
@Composable
private fun LinkChip(
    label: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val shape = AssistChipDefaults.shape
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun DisplayOptionsSheet(
    displayMode: AnimeDisplayMode,
    columns: Int,
    onDisplayMode: (AnimeDisplayMode) -> Unit,
    onColumns: (Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            HeadingItem(MR.strings.action_display_mode)
            DISPLAY_MODES.forEach { (mode, labelRes) ->
                RadioItem(
                    label = stringResource(labelRes),
                    selected = displayMode == mode,
                    onClick = { onDisplayMode(mode) },
                )
            }
            if (displayMode != AnimeDisplayMode.List) {
                SliderItem(
                    value = columns,
                    valueRange = 0..10,
                    label = stringResource(MR.strings.pref_library_columns),
                    valueString = if (columns > 0) columns.toString() else stringResource(MR.strings.label_auto),
                    onChange = onColumns,
                )
            }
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

private val DISPLAY_MODES: List<Pair<AnimeDisplayMode, StringResource>> = listOf(
    AnimeDisplayMode.CompactGrid to MR.strings.action_display_grid,
    AnimeDisplayMode.ComfortableGrid to MR.strings.action_display_comfortable_grid,
    AnimeDisplayMode.CoverOnlyGrid to MR.strings.action_display_cover_only_grid,
    AnimeDisplayMode.List to MR.strings.action_display_list,
)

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

    val displayMode: StateFlow<AnimeDisplayMode> = nemoPreferences.animeDisplayMode.changes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, nemoPreferences.animeDisplayMode.get())

    val columns: StateFlow<Int> = nemoPreferences.animeColumns.changes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, nemoPreferences.animeColumns.get())

    val chipChoices: StateFlow<List<ChipChoice>> = nemoPreferences.chipChoices.changes()
        .map { stored -> stored.mapNotNull(ChipChoice::decode) }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            nemoPreferences.chipChoices.get().mapNotNull(ChipChoice::decode),
        )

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

    fun setDisplayMode(mode: AnimeDisplayMode) {
        nemoPreferences.animeDisplayMode.set(mode)
    }

    fun setColumns(columns: Int) {
        nemoPreferences.animeColumns.set(columns)
    }

    fun setChipChoice(choice: ChipChoice) {
        nemoPreferences.chipChoices.set(nemoPreferences.chipChoices.get().withChipChoice(choice))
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
