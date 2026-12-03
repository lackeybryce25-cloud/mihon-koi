package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.SavedStreamingLink
import eu.kanade.domain.nemo.siteNameOf
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.core.navigation.LocalNavigator
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun SaveStreamingLinkScreen(address: String) {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<SaveStreamingLinkViewModel>()
    val state by viewModel.state.collectAsState()
    var siteName by remember(address) { mutableStateOf(siteNameOf(address)) }
    var query by remember { mutableStateOf("") }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.streaming_link_save_title),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            Text(
                text = address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            OutlinedTextField(
                value = siteName,
                onValueChange = { siteName = it },
                label = { Text(stringResource(MR.strings.streaming_site_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(MR.strings.action_search)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            when (val current = state) {
                SaveStreamingLinkViewModel.State.Loading -> LoadingScreen()
                SaveStreamingLinkViewModel.State.NotLoggedIn -> EmptyScreen(
                    message = stringResource(MR.strings.anilist_sync_not_logged_in),
                )
                is SaveStreamingLinkViewModel.State.Error -> EmptyScreen(
                    message = stringResource(MR.strings.anime_watchlist_error, current.reason),
                )
                is SaveStreamingLinkViewModel.State.Ready -> {
                    val matching = current.entries
                        .filter { query.isBlank() || it.title.contains(query.trim(), ignoreCase = true) }
                        .sortedBy { it.title.lowercase() }
                    Text(
                        text = stringResource(MR.strings.streaming_link_save_pick),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    LazyColumn {
                        items(matching, key = { it.libraryId }) { entry ->
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = siteName.isNotBlank()) {
                                        viewModel.save(SavedStreamingLink(entry.mediaId, siteName.trim(), address))
                                        val saved = context.stringResource(MR.strings.streaming_link_saved, entry.title)
                                        context.toast(saved)
                                        navigator.pop()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class SaveStreamingLinkViewModel(
    private val trackerManager: TrackerManager,
    private val nemoPreferences: NemoPreferences,
) : ViewModel() {

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Loading)

    init {
        val anilist = trackerManager.aniList
        if (!anilist.isLoggedIn) {
            state.value = State.NotLoggedIn
        } else {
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
    }

    fun save(link: SavedStreamingLink) {
        nemoPreferences.savedStreamingLinks.set(nemoPreferences.savedStreamingLinks.get() + link.encode())
    }

    sealed interface State {
        data object Loading : State
        data object NotLoggedIn : State
        data class Error(val reason: String) : State
        data class Ready(val entries: List<AnilistAnimeEntry>) : State
    }
}
