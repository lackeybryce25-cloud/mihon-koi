package eu.kanade.tachiyomi.ui.manga.cover

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.domain.manga.interactor.UpdateManga
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.track.model.TitleMatcher
import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.cache.CoverCache
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.model.TrackSearch
import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.network.NetworkHelper
import eu.kanade.tachiyomi.network.awaitSuccess
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.util.editCover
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
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import logcat.LogPriority
import mihon.core.navigation.LocalNavigator
import mihon.domain.manga.model.toDomainManga
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Request
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.interactor.NetworkToLocalManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.source.service.SourceManager
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.source.local.image.LocalCoverManager
import java.util.Locale

/** Covers for one library title gathered from AniList, MyAnimeList and the user's sources, to pick a new one from. */
@Composable
fun CoverPickerScreen(mangaId: Long) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = assistedMetroViewModel<CoverPickerViewModel, CoverPickerViewModel.Factory> {
        create(mangaId = mangaId)
    }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CoverPickerViewModel.Event.Saved -> {
                    context.toast(MR.strings.cover_updated)
                    navigator.pop()
                }
                CoverPickerViewModel.Event.Failed -> context.toast(MR.strings.notification_cover_update_failed)
            }
        }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.action_find_covers),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            if (state.searching > 0 || state.saving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (state.searching == 0 && state.covers.isEmpty()) {
                EmptyScreen(message = stringResource(MR.strings.cover_picker_none_found))
            } else {
                CoverGrid(
                    covers = state.covers,
                    sizes = state.sizes,
                    enabled = !state.saving,
                    onClick = viewModel::choose,
                )
            }
        }
    }
}

@Composable
private fun CoverGrid(
    covers: List<CoverPickerViewModel.Cover>,
    sizes: Map<String, ImageSize>,
    enabled: Boolean,
    onClick: (CoverPickerViewModel.Cover) -> Unit,
) {
    val context = LocalContext.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(MR.strings.cover_picker_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(covers, key = { it.url }) { cover ->
            Column(modifier = Modifier.clickable(enabled = enabled) { onClick(cover) }) {
                val model = remember(cover) { context.coverModel(cover) }
                MangaCover.Book(data = model, contentDescription = cover.title)
                Text(
                    text = cover.origin,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = cover.title,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                sizes[cover.url]?.let { size ->
                    Text(
                        text = size.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** A cover that needs its own request headers is loaded through a request that carries them. */
private fun Context.coverModel(cover: CoverPickerViewModel.Cover): Any {
    if (cover.headers.size == 0) return cover.image
    val headers = NetworkHeaders.Builder()
        .apply { cover.headers.forEach { (name, value) -> add(name, value) } }
        .build()
    return ImageRequest.Builder(this).data(cover.image).httpHeaders(headers).build()
}

@AssistedInject
class CoverPickerViewModel(
    @Assisted private val mangaId: Long,
    private val context: Context,
    private val getManga: GetManga,
    private val sourceManager: SourceManager,
    private val sourcePreferences: SourcePreferences,
    private val trackPreferences: TrackPreferences,
    private val trackerManager: TrackerManager,
    private val networkHelper: NetworkHelper,
    private val networkToLocalManga: NetworkToLocalManga,
    private val coverCache: CoverCache,
    private val updateManga: UpdateManga,
    private val coverManager: LocalCoverManager,
) : ViewModel() {

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(mangaId: Long): CoverPickerViewModel
    }

    val state: StateFlow<State>
        field = MutableStateFlow(State())

    private val sizeProbes = Semaphore(SIZE_PROBES_AT_ONCE)

    private val eventChannel = Channel<Event>(Channel.BUFFERED)
    val events: Flow<Event> = eventChannel.receiveAsFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val manga = getManga.await(mangaId) ?: return@launch
            searchTrackers(manga)
            searchMangaDex(manga)
            searchSources(manga)
        }
    }

    private fun searchTrackers(manga: Manga) {
        val anilist = trackerManager.aniList
        if (anilist.isLoggedIn) {
            search(ANILIST) { anilist.search(manga.title).toCovers(ANILIST) }
        }
        val myAnimeList = trackerManager.myAnimeList
        search(MY_ANIME_LIST) { myAnimeList.searchWithoutLogin(manga.title).toCovers(MY_ANIME_LIST) }
    }

    private fun searchMangaDex(manga: Manga) {
        search(MANGADEX) {
            val searchJson = getText(MangaDexCovers.searchUrl(manga.title), MangaDexCovers.HEADERS)
            val mangaDexId = MangaDexCovers.bestMatch(searchJson, manga.title) ?: return@search emptyList()
            val coversJson = getText(MangaDexCovers.coversUrl(mangaDexId), MangaDexCovers.HEADERS)
            MangaDexCovers.parseCovers(coversJson, mangaDexId).map { cover ->
                val language = Locale.forLanguageTag(cover.language).getDisplayLanguage(Locale.ENGLISH)
                val title = cover.volume
                    ?.let { context.stringResource(MR.strings.cover_picker_volume, it, language) }
                    ?: context.stringResource(MR.strings.cover_picker_cover, language)
                Cover(
                    image = cover.url,
                    url = cover.url,
                    title = title,
                    origin = MANGADEX,
                    headers = MangaDexCovers.HEADERS,
                )
            }
        }
    }

    private suspend fun getText(url: String, headers: Headers): String {
        return networkHelper.client.newCall(GET(url, headers)).awaitSuccess().use { it.body.string() }
    }

    /** The title's own source, the AniList default source and pinned sources, each searched for the title. */
    private suspend fun searchSources(manga: Manga) {
        val sourceIds = buildSet {
            add(manga.source)
            add(trackPreferences.anilistDefaultSource.get())
            sourcePreferences.pinnedSources.get().mapNotNull { it.toLongOrNull() }.forEach(::add)
        }
        sourceIds
            .mapNotNull { sourceManager.get(it) as? HttpSource }
            .forEach { source ->
                search(source.name) {
                    val matches = source.getSearchManga(1, manga.title, source.getFilterList()).mangas
                        .filter { !it.thumbnail_url.isNullOrBlank() }
                        .map { it to TitleMatcher.score(listOf(manga.title), it.title) }
                        .filter { (_, score) -> score >= TitleMatcher.POSSIBLE }
                        .sortedByDescending { (_, score) -> score }
                        .take(COVERS_PER_SOURCE)
                        .map { (sManga, _) -> sManga.toDomainManga(source.id) }
                    networkToLocalManga(matches).mapNotNull { localManga ->
                        val coverUrl = localManga.thumbnailUrl?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                        Cover(image = localManga, url = coverUrl, title = localManga.title, origin = source.name)
                    }
                }
            }
    }

    private fun search(origin: String, find: suspend () -> List<Cover>) {
        state.update { it.copy(searching = it.searching + 1) }
        viewModelScope.launch(Dispatchers.IO) {
            val covers = try {
                find()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.WARN, e) { "Could not search $origin for covers" }
                emptyList()
            }
            koiLog { "Cover finder: $origin gave ${covers.size} covers" }
            state.update { current ->
                current.copy(
                    covers = (current.covers + covers).distinctBy { it.url },
                    searching = current.searching - 1,
                )
            }
            covers.forEach(::loadSize)
        }
    }

    private fun loadSize(cover: Cover) {
        viewModelScope.launch(Dispatchers.IO) {
            sizeProbes.withPermit {
                try {
                    val (client, request) = requestFor(cover)
                    client.newCall(request).awaitSuccess().use { response ->
                        val body = response.body.source()
                        val _ = body.request(SIZE_PROBE_BYTES)
                        val head = body.buffer.readByteArray(minOf(body.buffer.size, SIZE_PROBE_BYTES))
                        ImageSizeReader.read(head)?.let { size ->
                            state.update { it.copy(sizes = it.sizes + (cover.url to size)) }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logcat(LogPriority.WARN, e) { "Could not read the size of ${cover.url}" }
                }
            }
        }
    }

    /** A source's covers may need its own client and headers, such as a referer, to download. */
    private suspend fun requestFor(cover: Cover): Pair<OkHttpClient, Request> {
        val source = (cover.image as? Manga)?.let { sourceManager.get(it.source) as? HttpSource }
        val client = source?.client ?: networkHelper.client
        val request = if (source != null) GET(cover.url, source.headers) else GET(cover.url, cover.headers)
        return client to request
    }

    private fun List<TrackSearch>.toCovers(origin: String): List<Cover> {
        return filter { it.cover_url.isNotBlank() }
            .take(COVERS_PER_TRACKER)
            .map { Cover(image = it.cover_url, url = it.cover_url, title = it.title, origin = origin) }
    }

    fun choose(cover: Cover) {
        state.update { it.copy(saving = true) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val manga = getManga.await(mangaId) ?: error("Manga $mangaId not found")
                val (client, request) = requestFor(cover)
                client.newCall(request).awaitSuccess().use { response ->
                    response.body.byteStream().use { manga.editCover(coverManager, it, updateManga, coverCache) }
                }
                eventChannel.send(Event.Saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Could not set the cover from ${cover.url}" }
                eventChannel.send(Event.Failed)
            } finally {
                state.update { it.copy(saving = false) }
            }
        }
    }

    /**
     * @property image what the cover is loaded from: a source's manga, so its own headers are used, or an address.
     * @property headers sent with an address, for sites that block the app's browser user agent.
     */
    data class Cover(
        val image: Any,
        val url: String,
        val title: String,
        val origin: String,
        val headers: Headers = Headers.headersOf(),
    )

    data class State(
        val covers: List<Cover> = emptyList(),
        val sizes: Map<String, ImageSize> = emptyMap(),
        val searching: Int = 0,
        val saving: Boolean = false,
    )

    sealed interface Event {
        data object Saved : Event
        data object Failed : Event
    }

    private companion object {
        const val ANILIST = "AniList"
        const val MY_ANIME_LIST = "MyAnimeList"
        const val MANGADEX = "MangaDex"
        const val SIZE_PROBES_AT_ONCE = 4

        /** Enough of the file to reach the size, which sits in the header, even after a large JPEG preview. */
        const val SIZE_PROBE_BYTES = 128L * 1024
        const val COVERS_PER_TRACKER = 6
        const val COVERS_PER_SOURCE = 3
    }
}
