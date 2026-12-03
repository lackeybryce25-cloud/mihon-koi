package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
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
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverItem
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.core.navigation.LocalNavigator
import mihon.graphql.anilist.type.MediaSeason
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.BookmarkAdd
import mihon.icons.materialsymbols.rounded.KeyboardArrowLeft
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import kotlin.time.Clock

@Composable
fun DiscoverScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<DiscoverViewModel>()
    val state by viewModel.state.collectAsState()
    val tab by viewModel.tab.collectAsState()
    val season by viewModel.season.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { context.toast(it) }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.discover),
                navigateUp = navigator::pop,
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
            }

            if (tab == DiscoverTab.Anime) {
                SeasonRow(season = season, onStep = viewModel::stepSeason)
            } else {
                Text(
                    text = stringResource(MR.strings.discover_manga_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            when (val current = state) {
                DiscoverViewModel.State.Loading -> LoadingScreen()
                DiscoverViewModel.State.NotLoggedIn -> EmptyScreen(
                    message = stringResource(MR.strings.anilist_sync_not_logged_in),
                )
                is DiscoverViewModel.State.Error -> EmptyScreen(
                    message = stringResource(MR.strings.discover_error, current.reason),
                )
                is DiscoverViewModel.State.Ready -> DiscoverList(
                    items = current.items,
                    onAdd = viewModel::addToPlanning,
                )
            }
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
private fun DiscoverList(items: List<AnilistDiscoverItem>, onAdd: (AnilistDiscoverItem) -> Unit) {
    if (items.isEmpty()) {
        EmptyScreen(message = stringResource(MR.strings.discover_nothing))
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items, key = { it.mediaId }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                if (item.onList) {
                    Text(
                        text = stringResource(MR.strings.discover_on_list),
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
    }
}

@Composable
private fun AnilistDiscoverItem.details(): String {
    val score = averageScore?.let { stringResource(MR.strings.discover_score, it) }
    return listOfNotNull(score, genres.take(MAX_GENRES).joinToString().ifEmpty { null }).joinToString(" · ")
}

private const val MAX_GENRES = 3

enum class DiscoverTab(val label: StringResource) {
    Anime(MR.strings.discover_anime),
    Manga(MR.strings.discover_manga),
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
) : ViewModel() {

    private val anilist get() = trackerManager.aniList

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Loading)

    val tab: StateFlow<DiscoverTab>
        field = MutableStateFlow(DiscoverTab.Anime)

    val season: StateFlow<DiscoverSeason>
        field = MutableStateFlow(DiscoverSeason.current())

    private val eventChannel = Channel<StringResource>(Channel.BUFFERED)
    val events: Flow<StringResource> = eventChannel.receiveAsFlow()

    init {
        load()
    }

    fun selectTab(selected: DiscoverTab) {
        if (tab.value == selected) return
        tab.value = selected
        load()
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
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val items = when (requestedTab) {
                    DiscoverTab.Anime -> anilist.getSeasonalAnime(requestedSeason.name.api, requestedSeason.year)
                    DiscoverTab.Manga -> anilist.getTrendingManga()
                }
                koiLog { "Discover: ${items.size} items for $requestedTab, $requestedSeason" }
                // A slower answer for a tab or season the user already left would replace the one they want
                if (tab.value == requestedTab && season.value == requestedSeason) state.value = State.Ready(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not load AniList discover" }
                state.value = State.Error(e.message.orEmpty())
            }
        }
    }

    fun addToPlanning(item: AnilistDiscoverItem) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                anilist.addToPlanning(item.mediaId)
                koiLog { "Discover: added ${item.title} to Planning on AniList" }
                state.update { current ->
                    if (current !is State.Ready) return@update current
                    val items = current.items.map { if (it.mediaId == item.mediaId) it.copy(onList = true) else it }
                    current.copy(items = items)
                }
                eventChannel.send(MR.strings.discover_added)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not add ${item.title} to Planning on AniList" }
                eventChannel.send(MR.strings.discover_add_failed)
            }
        }
    }

    sealed interface State {
        data object Loading : State
        data object NotLoggedIn : State
        data class Error(val reason: String) : State
        data class Ready(val items: List<AnilistDiscoverItem>) : State
    }
}
