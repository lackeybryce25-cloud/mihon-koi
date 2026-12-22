package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import eu.kanade.domain.nemo.BecauseSeed
import eu.kanade.domain.nemo.CheckedSource
import eu.kanade.domain.nemo.DiscoverFilters
import eu.kanade.domain.nemo.DiscoverMarker
import eu.kanade.domain.nemo.DiscoverShelf
import eu.kanade.domain.nemo.HiddenDiscover
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.SourceCheck
import eu.kanade.domain.nemo.SourceChecks
import eu.kanade.domain.nemo.becauseSeeds
import eu.kanade.domain.nemo.checkSource
import eu.kanade.domain.nemo.discoverMarkerFor
import eu.kanade.domain.nemo.libraryAniListIds
import eu.kanade.domain.nemo.parseShelfSettings
import eu.kanade.domain.nemo.rankBecauseYou
import eu.kanade.domain.nemo.shelvesFor
import eu.kanade.domain.nemo.withHiddenDiscover
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.track.interactor.AddFoundManga
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverDetail
import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverItem
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.getNameForMangaInfo
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.core.metro.AppCoroutineScope
import mihon.core.navigation.DiscoverHiddenRoute
import mihon.core.navigation.DiscoverShelvesRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.domain.manga.model.toDomainManga
import mihon.graphql.anilist.type.MediaSeason
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.BookmarkAdd
import mihon.icons.materialsymbols.rounded.KeyboardArrowLeft
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.manga.interactor.NetworkToLocalManga
import tachiyomi.domain.source.model.legacyLang
import tachiyomi.domain.source.service.SourceManager
import tachiyomi.domain.track.interactor.GetTracksPerManga
import tachiyomi.domain.track.model.Track
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Seasonal anime, trending manga and a search of AniList, with a page for each entry. */
@Composable
fun DiscoverScreen() {
    val context = LocalContext.current
    val viewModel = metroViewModel<DiscoverViewModel>()
    val state by viewModel.state.collectAsState()
    val tab by viewModel.tab.collectAsState()
    val season by viewModel.season.collectAsState()
    val detail by viewModel.detail.collectAsState()
    val sourceChecks by viewModel.sourceChecks.collectAsState()
    val adding by viewModel.adding.collectAsState()
    val defaultSourceName by viewModel.defaultSourceName.collectAsState()
    val unsureMatch by viewModel.unsureMatch.collectAsState()
    val libraryIds by viewModel.libraryIds.collectAsState()
    val shelf by viewModel.shelf.collectAsState()
    val filters by viewModel.filters.collectAsState()
    var filtering by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf<String?>(null) }

    val preferences = remember { context.appGraph.nemoPreferences }
    val hiddenSaved by remember { preferences.hiddenDiscover.changes() }
        .collectAsState(initial = preferences.hiddenDiscover.get())
    val hiddenIds = remember(hiddenSaved) { HiddenDiscover.parseAll(hiddenSaved).mapTo(HashSet()) { it.mediaId } }
    var hiding by remember { mutableStateOf<AnilistDiscoverItem?>(null) }

    val shelvesSaved by remember { preferences.discoverShelves.changes() }
        .collectAsState(initial = preferences.discoverShelves.get())
    val shelves = remember(shelvesSaved, tab) { shelvesFor(parseShelfSettings(shelvesSaved), tab == DiscoverTab.Anime) }
    LaunchedEffect(shelves) {
        viewModel.keepShelfIn(shelves)
    }

    // Kept here, not in the list, because the list leaves the screen while an entry is open
    val listState = rememberLazyListState()
    LaunchedEffect(tab, shelf, season, searchQuery, filters) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { context.toast(it) }
    }
    LaunchedEffect(Unit) {
        viewModel.loadLibraryIds()
        viewModel.loadDefaultSource()
    }
    val navigator = LocalNavigator.current
    LaunchedEffect(Unit) {
        viewModel.openedManga.collect { mangaId -> navigator.push(MangaRoute(mangaId, true)) }
    }

    if (detail != DiscoverViewModel.DetailState.Closed) {
        DiscoverDetailScreen(
            state = detail,
            libraryIds = libraryIds,
            hiddenIds = hiddenIds,
            onBack = viewModel::closeDetail,
            onAdd = viewModel::addToPlanning,
            onOpen = viewModel::openDetail,
            sourceChecks = sourceChecks,
            onCheckSources = viewModel::checkSources,
            onOpenMatch = viewModel::openMatch,
            adding = adding,
            onAddMatch = viewModel::addMatch,
            defaultSourceName = defaultSourceName,
            onAddToReading = viewModel::addToReading,
        )
        unsureMatch?.let { source ->
            AddMatchDialog(
                source = source,
                onAdd = { status ->
                    viewModel.dismissUnsureMatch()
                    viewModel.addMatch(source, status)
                },
                onDismiss = viewModel::dismissUnsureMatch,
            )
        }
        return
    }

    Scaffold(
        topBar = { scrollBehavior ->
            SearchToolbar(
                searchQuery = searchQuery,
                onChangeSearchQuery = {
                    searchQuery = it
                    viewModel.setQuery(it)
                },
                titleContent = { AppBarTitle(stringResource(MR.strings.discover)) },
                placeholderText = stringResource(MR.strings.discover_search_hint),
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.discover_shelves_title),
                                onClick = { navigator.push(DiscoverShelvesRoute) },
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(MR.strings.discover_hidden_title),
                                onClick = { navigator.push(DiscoverHiddenRoute) },
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DiscoverTab.entries.forEach { entry ->
                    FilterChip(
                        selected = tab == entry,
                        onClick = { viewModel.selectTab(entry) },
                        label = { Text(stringResource(entry.label)) },
                    )
                }
                FilterChip(
                    selected = filters.isActive,
                    onClick = { filtering = true },
                    label = {
                        Text(
                            text = if (filters.activeCount > 0) {
                                stringResource(MR.strings.discover_filters_count, filters.activeCount)
                            } else {
                                stringResource(MR.strings.discover_filters)
                            },
                        )
                    },
                )
            }

            if (filters.isActive) {
                FilteredRow(onClear = viewModel::clearFilters)
            }

            // The results of a search or of filters are not on a shelf
            if (searchQuery.isNullOrBlank() && !filters.isActive) {
                if (shelves.size > 1) {
                    ShelfRow(shelves = shelves, selected = shelf, onSelect = viewModel::selectShelf)
                }
                if (shelf == DiscoverShelf.SEASON) {
                    SeasonRow(season = season, onStep = viewModel::stepSeason)
                } else if (shelf.isBecauseYou) {
                    TextButton(
                        onClick = viewModel::newBecausePicks,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Text(text = stringResource(MR.strings.discover_because_refresh))
                    }
                } else if (tab == DiscoverTab.Manga) {
                    Text(
                        text = stringResource(MR.strings.discover_manga_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }

            when (val current = state) {
                DiscoverViewModel.State.Loading -> LoadingScreen()
                DiscoverViewModel.State.NotLoggedIn -> EmptyScreen(
                    message = stringResource(MR.strings.anilist_sync_not_logged_in),
                )
                is DiscoverViewModel.State.Error -> EmptyScreen(
                    message = stringResource(MR.strings.discover_error, current.reason),
                )
                is DiscoverViewModel.State.Ready -> {
                    val visible = remember(current.items, hiddenIds) {
                        current.items.filter { it.mediaId !in hiddenIds }
                    }
                    if (visible.isEmpty() && current.hasMore) {
                        // Everything on this page is hidden, so the next page is fetched instead of an empty list
                        LaunchedEffect(current.items.size) { viewModel.loadMore() }
                        LoadingScreen()
                    } else {
                        DiscoverList(
                            items = visible,
                            hasMore = current.hasMore,
                            emptyMessage = current.emptyMessage ?: MR.strings.discover_nothing,
                            libraryIds = libraryIds,
                            listState = listState,
                            onAdd = viewModel::addToPlanning,
                            onOpen = { viewModel.openDetail(it.mediaId) },
                            onHide = { hiding = it },
                            onLoadMore = viewModel::loadMore,
                        )
                    }
                }
            }
        }
    }

    if (filtering) {
        DiscoverFiltersSheet(
            filters = filters,
            anime = tab.isAnime,
            onApply = {
                viewModel.setFilters(it)
                filtering = false
            },
            onDismiss = { filtering = false },
        )
    }

    hiding?.let { item ->
        AlertDialog(
            onDismissRequest = { hiding = null },
            title = { Text(text = stringResource(MR.strings.discover_hide_title)) },
            text = { Text(text = stringResource(MR.strings.discover_hide_message, item.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hidden = HiddenDiscover(item.mediaId, item.title)
                        preferences.hiddenDiscover.set(withHiddenDiscover(hiddenSaved, hidden))
                        hiding = null
                    },
                ) {
                    Text(text = stringResource(MR.strings.discover_hide_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { hiding = null }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun FilteredRow(onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(MR.strings.discover_filters_active),
            style = MaterialTheme.typography.titleSmall,
        )
        TextButton(onClick = onClear) {
            Text(text = stringResource(MR.strings.discover_filters_clear))
        }
    }
}

@Composable
private fun ShelfRow(shelves: List<DiscoverShelf>, selected: DiscoverShelf, onSelect: (DiscoverShelf) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(shelves, key = { it.id }) { entry ->
            FilterChip(
                selected = selected == entry,
                onClick = { onSelect(entry) },
                label = { Text(stringResource(entry.label())) },
            )
        }
    }
}

@Composable
private fun SeasonRow(season: DiscoverSeason, onStep: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = { onStep(-1) }) {
            Icon(imageVector = MaterialSymbols.Rounded.KeyboardArrowLeft, contentDescription = null)
        }
        Text(
            text = "${stringResource(season.name.label)} ${season.year}",
            style = MaterialTheme.typography.titleMedium,
        )
        IconButton(onClick = { onStep(1) }) {
            Icon(imageVector = MaterialSymbols.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun DiscoverList(
    items: List<AnilistDiscoverItem>,
    hasMore: Boolean,
    emptyMessage: StringResource,
    libraryIds: Set<Long>,
    listState: LazyListState,
    onAdd: (AnilistDiscoverItem) -> Unit,
    onOpen: (AnilistDiscoverItem) -> Unit,
    onHide: (AnilistDiscoverItem) -> Unit,
    onLoadMore: () -> Unit,
) {
    if (items.isEmpty()) {
        EmptyScreen(message = stringResource(emptyMessage))
        return
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items, key = { it.mediaId }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(onClick = { onOpen(item) }, onLongClick = { onHide(item) })
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MangaCover.Book(data = item.coverUrl, modifier = Modifier.width(56.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                    Text(
                        text = item.details(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                val label = discoverMarkerFor(item.mediaId, libraryIds, item.onList, item.planning).label()
                if (label != null) {
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    IconButton(onClick = { onAdd(item) }) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.BookmarkAdd,
                            contentDescription = stringResource(MR.strings.discover_add_planning),
                        )
                    }
                }
            }
        }
        if (hasMore) {
            item(key = "more") {
                LaunchedEffect(items.size) { onLoadMore() }
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

private val DiscoverShelf.isBecauseYou: Boolean
    get() = this == DiscoverShelf.BECAUSE_WATCHED || this == DiscoverShelf.BECAUSE_READ

@Composable
private fun AnilistDiscoverItem.details(): String {
    val like = because?.let { stringResource(MR.strings.discover_because_like, it) }
    val score = averageScore?.let { stringResource(MR.strings.discover_score, it) }
    val genreList = genres.take(MAX_GENRES).joinToString().ifEmpty { null }
    return listOfNotNull(like, score, genreList).joinToString(" · ")
}

internal fun DiscoverShelf.label(): StringResource = when (this) {
    DiscoverShelf.SEASON -> MR.strings.discover_shelf_season
    DiscoverShelf.AIRING -> MR.strings.discover_shelf_airing
    DiscoverShelf.TOP_ANIME, DiscoverShelf.TOP_MANGA -> MR.strings.discover_shelf_top
    DiscoverShelf.GEMS_ANIME, DiscoverShelf.GEMS_MANGA -> MR.strings.discover_shelf_gems
    DiscoverShelf.UPCOMING -> MR.strings.discover_shelf_upcoming
    DiscoverShelf.TRENDING_MANGA -> MR.strings.discover_shelf_trending
    DiscoverShelf.BECAUSE_WATCHED -> MR.strings.discover_shelf_because_watched
    DiscoverShelf.BECAUSE_READ -> MR.strings.discover_shelf_because_read
}

/** The words for what a title already is to you, or null for one you have nothing of. */
internal fun DiscoverMarker.label(): StringResource? = when (this) {
    DiscoverMarker.IN_LIBRARY -> MR.strings.discover_in_library
    DiscoverMarker.PLANNING -> MR.strings.discover_in_planning
    DiscoverMarker.ON_LIST -> MR.strings.discover_on_list
    DiscoverMarker.NONE -> null
}

private const val MAX_GENRES = 3
private const val SEARCH_DELAY_MILLIS = 500L
private val BECAUSE_KEPT_FOR = 3.hours
private const val SOURCES_AT_ONCE = 5
private val SOURCE_TIMEOUT = 20.seconds

enum class DiscoverTab(val label: StringResource, val isAnime: Boolean) {
    Anime(MR.strings.discover_anime, isAnime = true),
    Manga(MR.strings.discover_manga, isAnime = false),
}

/** The seasons in the order AniList counts them, where December belongs to the winter of the next year. */
enum class SeasonName(val api: MediaSeason, val label: StringResource) {
    Winter(MediaSeason.WINTER, MR.strings.discover_season_winter),
    Spring(MediaSeason.SPRING, MR.strings.discover_season_spring),
    Summer(MediaSeason.SUMMER, MR.strings.discover_season_summer),
    Fall(MediaSeason.FALL, MR.strings.discover_season_fall),
}

data class DiscoverSeason(val name: SeasonName, val year: Int) {

    fun step(by: Int): DiscoverSeason {
        val position = year * SeasonName.entries.size + name.ordinal + by
        return DiscoverSeason(
            name = SeasonName.entries[Math.floorMod(position, SeasonName.entries.size)],
            year = Math.floorDiv(position, SeasonName.entries.size),
        )
    }

    companion object {
        fun current(): DiscoverSeason {
            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val month = now.month.ordinal + 1
            val name = when (month) {
                in 3..5 -> SeasonName.Spring
                in 6..8 -> SeasonName.Summer
                in 9..11 -> SeasonName.Fall
                else -> SeasonName.Winter
            }
            val year = if (month == 12) now.year + 1 else now.year
            return DiscoverSeason(name, year)
        }
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class DiscoverViewModel(
    private val trackerManager: TrackerManager,
    private val getLibraryManga: GetLibraryManga,
    private val getTracksPerManga: GetTracksPerManga,
    private val nemoPreferences: NemoPreferences,
    private val sourceManager: SourceManager,
    private val sourcePreferences: SourcePreferences,
    private val networkToLocalManga: NetworkToLocalManga,
    private val addFoundManga: AddFoundManga,
    private val trackPreferences: TrackPreferences,
    @AppCoroutineScope private val appScope: CoroutineScope,
) : ViewModel() {

    private val anilist get() = trackerManager.aniList

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Loading)

    val tab: StateFlow<DiscoverTab>
        field = MutableStateFlow(DiscoverTab.Anime)

    val season: StateFlow<DiscoverSeason>
        field = MutableStateFlow(DiscoverSeason.current())

    val filters: StateFlow<DiscoverFilters>
        field = MutableStateFlow(DiscoverFilters.parse(nemoPreferences.discoverFiltersAnime.get(), anime = true))

    val shelf: StateFlow<DiscoverShelf>
        field = MutableStateFlow(
            shelvesFor(parseShelfSettings(nemoPreferences.discoverShelves.get()), anime = true).firstOrNull()
                ?: DiscoverShelf.SEASON,
        )

    val detail: StateFlow<DetailState>
        field = MutableStateFlow<DetailState>(DetailState.Closed)

    /** Which sources have the open manga, once the user asked. Null before that. */
    val sourceChecks: StateFlow<SourceChecks?>
        field = MutableStateFlow<SourceChecks?>(null)

    /** Whether a manga found on a source is being added to the library. */
    val adding: StateFlow<Boolean>
        field = MutableStateFlow(false)

    /** The default source of the AniList library sync, by name. Null when none is set or it isn't installed. */
    val defaultSourceName: StateFlow<String?>
        field = MutableStateFlow<String?>(null)

    /** What the default source has for the open manga when that may be another title, so the user is asked first. */
    val unsureMatch: StateFlow<CheckedSource?>
        field = MutableStateFlow<CheckedSource?>(null)

    /** The AniList ids of the library titles, to mark what you already have. */
    val libraryIds: StateFlow<Set<Long>>
        field = MutableStateFlow<Set<Long>>(emptySet())

    private var query = ""
    private var searchJob: Job? = null

    /** The page of filtered results that comes next. */
    private var nextPage = 2

    /** The [generation] whose next page is being loaded, so an old list's page doesn't hold up a new one's. */
    private var loadingMoreOf: Int? = null

    /** Changes with every [load], so a page that arrives for results the user already left can be thrown away. */
    private var generation = 0

    /** The picks of Because you watched, under true, and of Because you read. */
    private val becausePicks = ConcurrentHashMap<Boolean, BecausePicks>()

    /** The entries opened one from another through recommendations, so back goes to the one before. */
    private val openedEntries = mutableListOf<Long>()

    private val eventChannel = Channel<StringResource>(Channel.BUFFERED)
    val events: Flow<StringResource> = eventChannel.receiveAsFlow()

    private val openedMangaChannel = Channel<Long>(Channel.BUFFERED)

    /** The manga to open, by id, after the user picked one found on a source. */
    val openedManga: Flow<Long> = openedMangaChannel.receiveAsFlow()

    private var sourceCheckJob: Job? = null

    init {
        load()
    }

    /** Reads which titles are in the library, which can change while Discover isn't showing. */
    fun loadLibraryIds() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val libraryMangaIds = getLibraryManga.await().mapTo(HashSet()) { it.id }
                val tracks = getTracksPerManga.await().values.flatten()
                libraryIds.value = libraryAniListIds(libraryMangaIds, tracks, anilist.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not read the library titles for Discover" }
            }
        }
    }

    /** Reads which source is the default one, which can change in settings while Discover isn't showing. */
    fun loadDefaultSource() {
        viewModelScope.launch(Dispatchers.IO) {
            defaultSourceName.value = defaultSource()?.getNameForMangaInfo(sourcePreferences)
        }
    }

    private suspend fun defaultSource(): Source? {
        return trackPreferences.anilistDefaultSource.get().takeIf { it != -1L }?.let { sourceManager.get(it) }
    }

    fun selectTab(selected: DiscoverTab) {
        if (tab.value == selected) return
        tab.value = selected
        val shelves = shelvesFor(parseShelfSettings(nemoPreferences.discoverShelves.get()), selected.isAnime)
        shelf.value = shelves.first()
        filters.value = savedFilters(selected.isAnime)
        load()
    }

    private fun filterPreference(anime: Boolean) = if (anime) {
        nemoPreferences.discoverFiltersAnime
    } else {
        nemoPreferences.discoverFiltersManga
    }

    private fun savedFilters(anime: Boolean) = DiscoverFilters.parse(filterPreference(anime).get(), anime)

    /** Uses [changed] from now on, remembers it for this tab and shows the results. */
    fun setFilters(changed: DiscoverFilters) {
        val normalized = changed.normalized()
        if (filters.value == normalized) return

        filters.value = normalized
        filterPreference(tab.value.isAnime).set(normalized.encode())
        load()
    }

    fun clearFilters() = setFilters(DiscoverFilters())

    fun selectShelf(selected: DiscoverShelf) {
        if (shelf.value == selected) return
        shelf.value = selected
        load()
    }

    /** Moves to the first of [shelves] when the shelf on show is not one of them, as when it was just switched off. */
    fun keepShelfIn(shelves: List<DiscoverShelf>) {
        if (shelves.isEmpty() || shelf.value in shelves) return
        shelf.value = shelves.first()
        load()
    }

    /** Searches AniList a moment after the typing stops, and goes back to the seasons and trending when it is empty. */
    fun setQuery(text: String?) {
        val trimmed = text?.trim().orEmpty()
        if (trimmed == query) return

        query = trimmed
        searchJob?.cancel()
        if (trimmed.isEmpty()) {
            load()
            return
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DELAY_MILLIS)
            load()
        }
    }

    fun openDetail(mediaId: Long) {
        openedEntries.add(mediaId)
        loadDetail()
    }

    fun closeDetail() {
        if (openedEntries.isNotEmpty()) openedEntries.removeAt(openedEntries.lastIndex)
        if (openedEntries.isEmpty()) {
            clearSourceChecks()
            detail.value = DetailState.Closed
        } else {
            loadDetail()
        }
    }

    private fun clearSourceChecks() {
        sourceCheckJob?.cancel()
        sourceChecks.value = null
        unsureMatch.value = null
    }

    /**
     * Looks for the open manga on every enabled source, the pinned ones first and a few at a time. Each answer shows
     * as it comes, so a slow or broken source only holds up itself.
     */
    fun checkSources() {
        val opened = (detail.value as? DetailState.Ready)?.detail ?: return
        val mediaId = opened.item.mediaId
        val names = opened.names.ifEmpty { listOf(opened.item.title) }
        clearSourceChecks()
        sourceCheckJob = viewModelScope.launch(Dispatchers.IO) {
            val sources = enabledOnlineSources()
            if (sources.isEmpty()) {
                eventChannel.send(MR.strings.discover_sources_none)
                return@launch
            }

            val waiting = sources.map {
                CheckedSource(it.id, it.getNameForMangaInfo(sourcePreferences), SourceCheck.Searching)
            }
            // This job is cancelled before another entry's checks start, but may only notice at its next suspension
            ensureActive()
            sourceChecks.value = SourceChecks(mediaId, waiting)

            val permits = Semaphore(SOURCES_AT_ONCE)
            sources.forEach { source ->
                launch {
                    val check = permits.withPermit {
                        checkSource(names, SOURCE_TIMEOUT) { query ->
                            source.getSearchManga(1, query, source.getFilterList()).mangas
                        }
                    }
                    sourceChecks.update { current ->
                        if (current?.mediaId == mediaId) current.with(source.id, check) else current
                    }
                }
            }
        }
    }

    /**
     * Adds the open manga to Reading from the default source. A title there that is only close is shown to the user
     * first, and when there is none the other sources are searched so one can be picked.
     */
    fun addToReading() {
        val opened = (detail.value as? DetailState.Ready)?.detail ?: return
        val mediaId = opened.item.mediaId
        val names = opened.names.ifEmpty { listOf(opened.item.title) }
        if (!adding.compareAndSet(expect = false, update = true)) return

        viewModelScope.launch(Dispatchers.IO) {
            val checked = try {
                defaultSource()?.let { source ->
                    val check = checkSource(names, SOURCE_TIMEOUT) { query ->
                        source.getSearchManga(1, query, source.getFilterList()).mangas
                    }
                    CheckedSource(source.id, source.getNameForMangaInfo(sourcePreferences), check)
                }
            } finally {
                adding.value = false
            }
            // Another entry may have been opened while the source was searched
            if ((detail.value as? DetailState.Ready)?.detail?.item?.mediaId != mediaId) return@launch

            if (checked == null) {
                checkSources()
                return@launch
            }
            val match = checked.check as? SourceCheck.Found
            when {
                match == null -> {
                    eventChannel.send(MR.strings.discover_reading_not_found)
                    checkSources()
                }
                match.certain -> addMatch(checked, AnilistListStatus.READING)
                else -> unsureMatch.value = checked
            }
        }
    }

    fun dismissUnsureMatch() {
        unsureMatch.value = null
    }

    private suspend fun enabledOnlineSources(): List<HttpSource> {
        val languages = sourcePreferences.enabledLanguages.get()
        val disabled = sourcePreferences.disabledSources.get()
        val pinned = sourcePreferences.pinnedSources.get()
        return sourceManager.getOnlineSources()
            .filter { it.legacyLang in languages && "${it.id}" !in disabled }
            .sortedWith(compareBy({ "${it.id}" !in pinned }, { it.name.lowercase() }))
    }

    /** Adds the open manga to the library from [source], as [status] on AniList and in the library. */
    fun addMatch(source: CheckedSource, status: AnilistListStatus) {
        val match = source.check as? SourceCheck.Found ?: return
        val mediaId = (detail.value as? DetailState.Ready)?.detail?.item?.mediaId ?: return
        if (!adding.compareAndSet(expect = false, update = true)) return

        // Finishes even if Discover is left, or a title could be on AniList and not in the library
        appScope.launch(Dispatchers.IO) {
            try {
                val now = addFoundManga.await(match.manga, source.sourceId, mediaId, status)
                koiLog { "Discover: added ${match.manga.title} from ${source.name}, now $now" }
                markOnList(mediaId, planning = now == AnilistListStatus.PLANNING)
                loadLibraryIds()
                eventChannel.send(
                    when {
                        now != status -> MR.strings.discover_added_library_kept
                        now == AnilistListStatus.READING -> MR.strings.discover_added_library_reading
                        else -> MR.strings.discover_added_library_planning
                    },
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not add ${match.manga.title} from ${source.name}" }
                eventChannel.send(MR.strings.discover_add_library_failed)
            } finally {
                adding.value = false
            }
        }
    }

    /** Opens the manga found on [source], which is not added to the library. */
    fun openMatch(source: CheckedSource) {
        val match = source.check as? SourceCheck.Found ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val local = networkToLocalManga(match.manga.toDomainManga(source.sourceId))
                openedMangaChannel.send(local.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not open ${match.manga.title} from ${source.name}" }
                eventChannel.send(MR.strings.discover_sources_open_failed)
            }
        }
    }

    private fun loadDetail() {
        val mediaId = openedEntries.last()
        clearSourceChecks()
        detail.value = DetailState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val loaded = anilist.getDiscoverDetail(mediaId)
                koiLog { "Discover: opened ${loaded.item.title} with ${loaded.recommendations.size} recommendations" }
                if (openedEntries.lastOrNull() == mediaId) detail.value = DetailState.Ready(loaded)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not load AniList entry $mediaId" }
                if (openedEntries.lastOrNull() == mediaId) detail.value = DetailState.Error(e.message.orEmpty())
            }
        }
    }

    fun stepSeason(by: Int) {
        season.update { it.step(by) }
        load()
    }

    private fun load() {
        if (!anilist.isLoggedIn) {
            state.value = State.NotLoggedIn
            return
        }

        state.value = State.Loading
        val requestedTab = tab.value
        val requestedSeason = season.value
        val requestedShelf = shelf.value
        val requestedQuery = query
        val requestedFilters = filters.value
        val requestedGeneration = ++generation
        nextPage = 2
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (requestedFilters.isActive) {
                    val page = anilist.getFilteredMedia(
                        isAnime = requestedTab.isAnime,
                        filters = requestedFilters,
                        search = requestedQuery,
                        page = 1,
                    )
                    koiLog { "Discover: ${page.items.size} filtered items for $requestedTab, $requestedFilters" }
                    if (generation == requestedGeneration) state.value = State.Ready(page.items, page.hasNextPage)
                    return@launch
                }

                var emptyMessage: StringResource? = null
                val items = when {
                    requestedQuery.isNotEmpty() ->
                        anilist.searchMedia(requestedTab == DiscoverTab.Anime, requestedQuery)
                    requestedShelf == DiscoverShelf.SEASON ->
                        anilist.getSeasonalAnime(requestedSeason.name.api, requestedSeason.year)
                    requestedShelf == DiscoverShelf.TRENDING_MANGA -> anilist.getTrendingManga()
                    requestedShelf.isBecauseYou ->
                        becauseYou(requestedTab.isAnime) ?: run {
                            emptyMessage = MR.strings.discover_because_empty
                            emptyList()
                        }
                    else -> anilist.getDiscoverShelf(requestedShelf)
                }
                koiLog { "Discover: ${items.size} items for $requestedShelf, $requestedSeason, '$requestedQuery'" }
                // A slower answer for a shelf, season, search or filter the user already left would replace the one
                // they want
                if (generation == requestedGeneration) state.value = State.Ready(items, emptyMessage = emptyMessage)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not load AniList discover" }
                if (generation == requestedGeneration) state.value = State.Error(e.message.orEmpty())
            }
        }
    }

    /**
     * What AniList recommends next to the user's top scored titles and the ones they watched lately on AniList or read
     * lately in the app. Null when there's none of those to go by. The picks are kept for a while, so going back to
     * the shelf shows the same ones without asking AniList again.
     */
    private suspend fun becauseYou(anime: Boolean): List<AnilistDiscoverItem>? {
        becausePicks[anime]?.takeIf { it.pickedAt.elapsedNow() < BECAUSE_KEPT_FOR }?.let { return it.items }

        val seedLists = anilist.getBecauseSeeds(isAnime = anime, withRecent = anime)
        val libraryManga = if (anime) emptyList() else getLibraryManga.await()
        val tracks = if (anime) emptyMap() else getTracksPerManga.await()
        val recent = if (anime) seedLists.recent else recentlyReadSeeds(libraryManga, tracks)
        val seeds = becauseSeeds(seedLists.topScored, recent, Random)
        if (seeds.isEmpty()) return null

        val recommendations = anilist.getBecauseRecommendations(seeds.map { it.mediaId }, isAnime = anime)
        val inLibrary = libraryAniListIds(libraryManga.mapTo(HashSet()) { it.id }, tracks.values.flatten(), anilist.id)
        return rankBecauseYou(seeds, recommendations, excluded = inLibrary)
            .also { becausePicks[anime] = BecausePicks(it, TimeSource.Monotonic.markNow()) }
    }

    /** Picks other titles to recommend from and shows what is like them. */
    fun newBecausePicks() {
        becausePicks.remove(tab.value.isAnime)
        load()
    }

    /** The library titles read last in the app that are linked to AniList, newest first. */
    private fun recentlyReadSeeds(libraryManga: List<LibraryManga>, tracks: Map<Long, List<Track>>): List<BecauseSeed> {
        return libraryManga
            .filter { it.lastRead != null }
            .sortedByDescending { it.lastRead }
            .mapNotNull { libraryEntry ->
                val aniListTrack = tracks[libraryEntry.id]?.firstOrNull { it.trackerId == anilist.id }
                    ?: return@mapNotNull null
                BecauseSeed(aniListTrack.remoteId, libraryEntry.manga.title)
            }
    }

    /** Adds the next page of filtered results to the end of the list, if there is one. */
    fun loadMore() {
        val current = state.value
        if (current !is State.Ready || !current.hasMore || loadingMoreOf == generation) return

        val requestedGeneration = generation
        loadingMoreOf = requestedGeneration
        val requestedPage = nextPage
        val requestedTab = tab.value
        val requestedFilters = filters.value
        val requestedQuery = query
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val page = anilist.getFilteredMedia(
                    isAnime = requestedTab.isAnime,
                    filters = requestedFilters,
                    search = requestedQuery,
                    page = requestedPage,
                )
                if (generation != requestedGeneration) return@launch

                nextPage = requestedPage + 1
                state.update { latest ->
                    if (latest !is State.Ready) return@update latest
                    val known = latest.items.mapTo(HashSet()) { it.mediaId }
                    latest.copy(
                        items = latest.items + page.items.filter { it.mediaId !in known },
                        hasMore = page.hasNextPage,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not load page $requestedPage of the Discover results" }
                eventChannel.send(MR.strings.discover_more_failed)
            } finally {
                if (loadingMoreOf == requestedGeneration) loadingMoreOf = null
            }
        }
    }

    fun addToPlanning(item: AnilistDiscoverItem) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val added = anilist.addToPlanning(item.mediaId)
                koiLog { "Discover: ${item.title} to Planning on AniList, added=$added" }
                markOnList(item.mediaId, planning = added)
                eventChannel.send(if (added) MR.strings.discover_added else MR.strings.discover_on_list_already)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not add ${item.title} to Planning on AniList" }
                eventChannel.send(MR.strings.discover_add_failed)
            }
        }
    }

    /** Shows the title [markedId] as on the user's AniList list wherever Discover has it. */
    private fun markOnList(markedId: Long, planning: Boolean) {
        fun AnilistDiscoverItem.marked(): AnilistDiscoverItem {
            return if (mediaId == markedId) copy(onList = true, planning = planning) else this
        }

        becausePicks.replaceAll { _, picks -> picks.copy(items = picks.items.map { it.marked() }) }
        state.update { current ->
            if (current !is State.Ready) return@update current
            current.copy(items = current.items.map { it.marked() })
        }
        detail.update { current ->
            if (current !is DetailState.Ready) return@update current
            val loaded = current.detail
            current.copy(
                detail = loaded.copy(
                    item = loaded.item.marked(),
                    recommendations = loaded.recommendations.map { it.marked() },
                ),
            )
        }
    }

    sealed interface State {
        data object Loading : State
        data object NotLoggedIn : State
        data class Error(val reason: String) : State

        /** [emptyMessage] says why there are no [items], when it's not that nothing matched. */
        data class Ready(
            val items: List<AnilistDiscoverItem>,
            val hasMore: Boolean = false,
            val emptyMessage: StringResource? = null,
        ) : State
    }

    private data class BecausePicks(val items: List<AnilistDiscoverItem>, val pickedAt: TimeMark)

    sealed interface DetailState {
        data object Closed : DetailState
        data object Loading : DetailState
        data class Error(val reason: String) : DetailState
        data class Ready(val detail: AnilistDiscoverDetail) : DetailState
    }
}
