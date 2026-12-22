package eu.kanade.presentation.more.settings.screen.nemo

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import eu.kanade.domain.nemo.DiaryEntry
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.SavedStreamingLink
import eu.kanade.domain.nemo.StreamingSite
import eu.kanade.domain.nemo.airingWeek
import eu.kanade.domain.nemo.animeDiarySubject
import eu.kanade.domain.nemo.animeNoteOf
import eu.kanade.domain.nemo.decodeAnimeListSnapshot
import eu.kanade.domain.nemo.diaryOf
import eu.kanade.domain.nemo.encode
import eu.kanade.domain.nemo.isWebAddress
import eu.kanade.domain.nemo.toEntries
import eu.kanade.domain.nemo.toSnapshot
import eu.kanade.domain.nemo.withAnimeNote
import eu.kanade.domain.nemo.withChipChoice
import eu.kanade.domain.nemo.withDiaryEntry
import eu.kanade.domain.nemo.withoutDiaryEntry
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.presentation.theme.AnimePond
import eu.kanade.presentation.track.FinishedTitleDialog
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import eu.kanade.tachiyomi.glance.KoiWidget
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import logcat.LogPriority
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CalendarMonth
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Schedule
import tachiyomi.core.common.preference.toggle
import tachiyomi.core.common.util.system.koiLog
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
import java.io.File
import java.io.IOException
import kotlin.time.Clock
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
    val animeNotes by viewModel.animeNotes.collectAsState()
    val diaryEntries by viewModel.diaryEntries.collectAsState()
    var searchQuery by rememberSaveable { mutableStateOf<String?>(null) }
    var openedLibraryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedStatus by rememberSaveable { mutableStateOf<Long?>(null) }
    val scrollPositions = remember { mutableMapOf<Long, Pair<Int, Int>>() }
    var editing by remember { mutableStateOf<AnilistAnimeEntry?>(null) }
    var showDisplayOptions by remember { mutableStateOf(false) }
    var showCalendar by rememberSaveable { mutableStateOf(false) }

    val opened = (state as? AnimeWatchlistViewModel.State.Ready)?.entries
        ?.firstOrNull { it.libraryId == openedLibraryId }
    val justFinished by viewModel.justFinished.collectAsState()
    justFinished?.let { entry ->
        val format = viewModel.scoreFormat()
        FinishedTitleDialog(
            title = entry.title,
            scores = format.labels,
            scoreIndex = if (entry.score > 0) format.indexOf(entry.score) else 0,
            onSave = { scoreIndex, diaryText ->
                viewModel.scoreFinished(entry, format.scoreAt(scoreIndex), diaryText)
            },
            onDismiss = viewModel::skipScore,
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

    if (showCalendar && opened == null) {
        val zone = TimeZone.currentSystemDefault()
        val week = airingWeek(
            entries = (state as? AnimeWatchlistViewModel.State.Ready)?.entries.orEmpty(),
            today = Clock.System.now().toLocalDateTime(zone).date,
            zone = zone,
        )
        AnimeCalendarScreen(
            days = week,
            onOpen = { libraryId ->
                openedLibraryId = libraryId
                showCalendar = false
            },
            onBack = { showCalendar = false },
        )
        return
    }

    if (opened != null) {
        AnimeDetailScreen(
            entry = opened,
            sites = sites,
            savedLinks = savedLinks.filter { it.mediaId == opened.mediaId },
            choices = chipChoices,
            scoreFormat = viewModel.scoreFormat(),
            onOpenSite = { address ->
                // Most sites can't be opened at a show, so the title is ready to paste into their search
                context.copyToClipboard(opened.title, opened.title)
                context.openInBrowser(address)
            },
            onChoice = viewModel::setChipChoice,
            onEditLinks = { editing = opened },
            onNextEpisode = { viewModel.markNextEpisodeWatched(opened) },
            notes = animeNotes.animeNoteOf(opened.mediaId),
            diary = diaryEntries.diaryOf(animeDiarySubject(opened.mediaId)),
            onNotesChange = { viewModel.setNotes(opened.mediaId, it) },
            onAddDiaryEntry = { viewModel.addDiaryEntry(opened, it) },
            onEditDiaryEntry = viewModel::editDiaryEntry,
            onDeleteDiaryEntry = viewModel::deleteDiaryEntry,
            onSave = viewModel::saveEntry,
            onRemove = {
                viewModel.removeEntry(opened)
                openedLibraryId = null
            },
            onBack = { openedLibraryId = null },
        )
        return
    }

    Scaffold(
        topBar = { scrollBehavior ->
            SearchToolbar(
                searchQuery = searchQuery,
                onChangeSearchQuery = { searchQuery = it },
                titleContent = { AppBarTitle(stringResource(MR.strings.anime_watchlist)) },
                navigateUp = navigateUp,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.anime_calendar),
                                icon = MaterialSymbols.Rounded.CalendarMonth,
                                onClick = { showCalendar = true },
                            ),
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
                        libraryIds = remember(current.entries) { current.entries.mapTo(HashSet()) { it.libraryId } },
                        sortByAiring = sortByAiring,
                        displayMode = displayMode,
                        columns = columns,
                        contentPadding = contentPadding,
                        offlineSinceMillis = current.offlineSinceMillis,
                        scrollPositions = scrollPositions,
                        startStatus = selectedStatus,
                        onStatusSelected = { selectedStatus = it },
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
    libraryIds: Set<Long>,
    sortByAiring: Boolean,
    displayMode: AnimeDisplayMode,
    columns: Int,
    contentPadding: PaddingValues,
    offlineSinceMillis: Long?,
    scrollPositions: MutableMap<Long, Pair<Int, Int>>,
    startStatus: Long?,
    onStatusSelected: (Long) -> Unit,
    onOpen: (AnilistAnimeEntry) -> Unit,
) {
    val byStatus = entries.groupBy { it.status }
    val tabs = STATUS_ORDER.filter { (status, _) -> byStatus.containsKey(status) }
    val startPage = tabs.indexOfFirst { (status, _) -> status == startStatus }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = startPage) { tabs.size }
    val scope = rememberCoroutineScope()
    val selectedTab = pagerState.currentPage.coerceAtMost(tabs.lastIndex)

    // The pager is rebuilt after an entry's page closes, so the status lives in the screen above.
    LaunchedEffect(pagerState, tabs) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            tabs.getOrNull(page)?.let { (status, _) -> onStatusSelected(status) }
        }
    }

    val byTitle = compareBy<AnilistAnimeEntry> { it.title.lowercase() }
    val order = if (sortByAiring) {
        compareBy<AnilistAnimeEntry, Instant?>(nullsLast<Instant>()) { it.nextEpisode?.airsAt }.then(byTitle)
    } else {
        byTitle
    }

    Column(modifier = Modifier.padding(top = contentPadding.calculateTopPadding())) {
        if (offlineSinceMillis != null) {
            val context = LocalContext.current
            val savedAt = DateUtils.formatDateTime(
                context,
                offlineSinceMillis,
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
            )
            Text(
                text = stringResource(MR.strings.anime_watchlist_offline, savedAt),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        val selectedStatus = tabs[selectedTab].first
        AnimePond(
            status = selectedStatus,
            entries = byStatus.getValue(selectedStatus),
            libraryIds = libraryIds,
            onOpen = { libraryId -> entries.firstOrNull { it.libraryId == libraryId }?.let(onOpen) },
        )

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
            val status = tabs[page].first
            AnimePage(
                status = status,
                scrollPositions = scrollPositions,
                entries = byStatus.getValue(status).sortedWith(order),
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
    status: Long,
    /** Where each status was last scrolled to, kept by the screen because this page leaves it while a show is open. */
    scrollPositions: MutableMap<Long, Pair<Int, Int>>,
    entries: List<AnilistAnimeEntry>,
    displayMode: AnimeDisplayMode,
    columns: Int,
    bottomPadding: Dp,
    onOpen: (AnilistAnimeEntry) -> Unit,
) {
    val (startIndex, startOffset) = scrollPositions[status] ?: (0 to 0)
    if (displayMode == AnimeDisplayMode.List) {
        val listState = rememberLazyListState(startIndex, startOffset)
        DisposableEffect(listState) {
            onDispose {
                scrollPositions[status] = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
            }
        }
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = bottomPadding)) {
            items(entries, key = { it.libraryId }) { entry ->
                AnimeListItem(entry = entry, onClick = { onOpen(entry) })
            }
        }
    } else {
        val gridState = rememberLazyGridState(startIndex, startOffset)
        DisposableEffect(gridState) {
            onDispose {
                scrollPositions[status] = gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset
            }
        }
        FastScrollLazyVerticalGrid(
            columns = if (columns == 0) GridCells.Adaptive(128.dp) else GridCells.Fixed(columns),
            state = gridState,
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

internal val STATUS_ORDER: List<Pair<Long, StringResource>> = listOf(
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
    private val context: Context,
    private val trackerManager: TrackerManager,
    private val nemoPreferences: NemoPreferences,
) : ViewModel() {

    private val anilist get() = trackerManager.aniList

    private val savedListFile = File(context.filesDir, "anime_list.json")

    private val eventChannel = Channel<StringResource>(Channel.BUFFERED)
    val events: Flow<StringResource> = eventChannel.receiveAsFlow()

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Loading)

    /** The show whose last episode was just counted as watched, until its score is given or skipped. */
    val justFinished: StateFlow<AnilistAnimeEntry?>
        field = MutableStateFlow<AnilistAnimeEntry?>(null)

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

    val animeNotes: StateFlow<Set<String>> = nemoPreferences.animeNotes.changes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, nemoPreferences.animeNotes.get())

    val diaryEntries: StateFlow<Set<String>> = nemoPreferences.diaryEntries.changes()
        .stateIn(viewModelScope, SharingStarted.Eagerly, nemoPreferences.diaryEntries.get())

    init {
        load()
    }

    fun setNotes(mediaId: Long, text: String) {
        nemoPreferences.animeNotes.set(nemoPreferences.animeNotes.get().withAnimeNote(mediaId, text))
    }

    fun addDiaryEntry(entry: AnilistAnimeEntry, text: String) {
        if (text.isBlank()) return

        val diaryEntry = DiaryEntry(
            subject = animeDiarySubject(entry.mediaId),
            id = System.currentTimeMillis(),
            text = text,
            progress = entry.progress.takeIf { it > 0 }?.toDouble(),
        )
        koiLog { "Diary: added an entry for anime ${entry.mediaId} at episode ${diaryEntry.progress}" }
        nemoPreferences.diaryEntries.set(nemoPreferences.diaryEntries.get().withDiaryEntry(diaryEntry))
    }

    fun editDiaryEntry(entry: DiaryEntry, text: String) {
        if (text.isBlank()) return
        nemoPreferences.diaryEntries.set(nemoPreferences.diaryEntries.get().withDiaryEntry(entry.copy(text = text)))
    }

    fun deleteDiaryEntry(entry: DiaryEntry) {
        nemoPreferences.diaryEntries.set(nemoPreferences.diaryEntries.get().withoutDiaryEntry(entry))
    }

    fun load() {
        if (!anilist.isLoggedIn) {
            savedListFile.delete()
            state.value = State.NotLoggedIn
            return
        }

        state.value = State.Loading
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val anime = anilist.getAnimeList()
                KoiWidget.refreshAiring(context, anime)
                state.value = State.Ready(anime)
                saveList()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not read the AniList anime list" }
                state.value = readSavedList() ?: State.Error(e.message.orEmpty())
            }
        }
    }

    /** Keeps the list on the device so it can still be shown when AniList is down. */
    private fun saveList() {
        val entries = (state.value as? State.Ready)?.entries ?: return
        val snapshot = entries.toSnapshot(anilist.getUsername(), System.currentTimeMillis())
        try {
            savedListFile.writeText(snapshot.encode())
        } catch (e: IOException) {
            logcat(LogPriority.ERROR, e) { "Could not save the AniList anime list" }
        }
    }

    /** The saved list of the account that is logged in now, or null when there is none to show. */
    private fun readSavedList(): State.Ready? {
        if (!savedListFile.exists()) return null
        return runCatching {
            val snapshot = decodeAnimeListSnapshot(savedListFile.readText()) ?: return null
            if (snapshot.userId != anilist.getUsername()) return null
            State.Ready(snapshot.toEntries(), offlineSinceMillis = snapshot.savedAtMillis)
        }.getOrNull()
    }

    /** AniList cannot take changes while the saved list is showing, so they are refused instead of lost. */
    private fun refuseWhileOffline(): Boolean {
        val offline = (state.value as? State.Ready)?.offlineSinceMillis != null
        if (offline) eventChannel.trySend(MR.strings.anime_watchlist_offline_edit)
        return offline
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
        koiLog { "Streaming chip for anime ${choice.mediaId} on ${choice.address}: hidden=${choice.hidden}" }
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
        if (refuseWhileOffline()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updated = anilist.markNextEpisodeWatched(entry)
                state.update { current ->
                    if (current !is State.Ready) return@update current
                    current.copy(entries = current.entries.map { if (it.libraryId == entry.libraryId) updated else it })
                }
                saveList()
                if (entry.status != Anilist.COMPLETED && updated.status == Anilist.COMPLETED) {
                    justFinished.value = updated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not update ${entry.title} on AniList" }
                eventChannel.send(MR.strings.anime_watchlist_update_failed)
            }
        }
    }

    fun scoreFinished(entry: AnilistAnimeEntry, score: Int, diaryText: String) {
        skipScore()
        // Counting the last episode leaves the finish date empty, and saving the score would keep it that way
        val finishedOn = entry.completedAt ?: Clock.System.todayIn(TimeZone.currentSystemDefault())
        saveEntry(entry.copy(score = score, completedAt = finishedOn))
        addDiaryEntry(entry, diaryText)
    }

    fun skipScore() {
        justFinished.value = null
    }

    fun scoreFormat(): AnimeScoreFormat {
        return AnimeScoreFormat(
            labels = anilist.getScoreList(),
            indexOf = anilist::scoreIndexOf,
            scoreAt = { index -> anilist.indexToScore(index).toInt() },
        )
    }

    /** Shows the change at once and puts the old entry back if AniList refuses it. */
    fun saveEntry(updated: AnilistAnimeEntry) {
        if (refuseWhileOffline()) return
        val previous = (state.value as? State.Ready)?.entries?.firstOrNull { it.libraryId == updated.libraryId }
            ?: return
        replaceEntry(updated)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                anilist.updateAnimeEntry(updated)
                saveList()
                koiLog {
                    "Saved ${updated.title} on AniList: status ${updated.status}, " +
                        "episodes ${updated.progress}, score ${updated.score}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not save ${updated.title} on AniList" }
                replaceEntry(previous)
                eventChannel.send(MR.strings.anime_watchlist_update_failed)
            }
        }
    }

    fun removeEntry(entry: AnilistAnimeEntry) {
        if (refuseWhileOffline()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                anilist.deleteAnimeEntry(entry)
                state.update { current ->
                    if (current !is State.Ready) return@update current
                    current.copy(entries = current.entries.filter { it.libraryId != entry.libraryId })
                }
                saveList()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not remove ${entry.title} from AniList" }
                eventChannel.send(MR.strings.anime_watchlist_update_failed)
            }
        }
    }

    private fun replaceEntry(entry: AnilistAnimeEntry) {
        state.update { current ->
            if (current !is State.Ready) return@update current
            current.copy(entries = current.entries.map { if (it.libraryId == entry.libraryId) entry else it })
        }
    }

    sealed interface State {
        data object Loading : State
        data object NotLoggedIn : State
        data class Error(val reason: String) : State

        /** [offlineSinceMillis] is set while the entries are the saved list because AniList could not be reached. */
        data class Ready(val entries: List<AnilistAnimeEntry>, val offlineSinceMillis: Long? = null) : State
    }
}
