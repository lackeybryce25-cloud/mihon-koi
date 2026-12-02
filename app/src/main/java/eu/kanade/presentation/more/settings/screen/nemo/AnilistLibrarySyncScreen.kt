package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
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
import eu.kanade.domain.track.interactor.AnilistLibrarySync
import eu.kanade.domain.track.model.LibrarySyncChange
import eu.kanade.domain.track.model.TitleMatcher
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.source.model.SManga
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.core.metro.AppCoroutineScope
import mihon.core.navigation.LocalNavigator
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.LazyColumnWithAction
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen

@Composable
fun AnilistLibrarySyncScreen() {
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<AnilistLibrarySyncViewModel>()
    val state by viewModel.state.collectAsState()
    val manualSearch by viewModel.manualSearch.collectAsState()

    manualSearch?.let {
        ManualSearchDialog(
            search = it,
            onSearch = viewModel::search,
            onPick = viewModel::pick,
            onDismissRequest = viewModel::dismissSearch,
        )
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.pref_anilist_library_sync),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        when (val current = state) {
            is AnilistLibrarySyncViewModel.State.Working -> {
                Box(
                    modifier = Modifier
                        .padding(contentPadding)
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = if (current.applying) {
                                stringResource(MR.strings.anilist_sync_applying, current.done, current.total)
                            } else {
                                stringResource(MR.strings.anilist_sync_loading, current.done, current.total)
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            is AnilistLibrarySyncViewModel.State.Message -> {
                EmptyScreen(
                    message = current.text(),
                    modifier = Modifier.padding(contentPadding),
                )
            }
            is AnilistLibrarySyncViewModel.State.Preview -> {
                Preview(
                    state = current,
                    contentPadding = contentPadding,
                    onToggle = viewModel::toggle,
                    onSearch = viewModel::startSearch,
                    onApply = viewModel::apply,
                )
            }
        }
    }
}

@Composable
private fun AnilistLibrarySyncViewModel.State.Message.text(): String = when (this) {
    is AnilistLibrarySyncViewModel.State.Message.NotLoggedIn -> stringResource(MR.strings.anilist_sync_not_logged_in)
    is AnilistLibrarySyncViewModel.State.Message.UpToDate -> stringResource(MR.strings.anilist_sync_nothing)
    is AnilistLibrarySyncViewModel.State.Message.Error -> stringResource(MR.strings.anilist_sync_error, reason)
    is AnilistLibrarySyncViewModel.State.Message.Done -> if (failed == 0) {
        stringResource(MR.strings.anilist_sync_done, applied)
    } else {
        stringResource(MR.strings.anilist_sync_done, applied) + "\n" +
            stringResource(MR.strings.anilist_sync_done_failed, failed)
    }
}

@Composable
private fun Preview(
    state: AnilistLibrarySyncViewModel.State.Preview,
    contentPadding: PaddingValues,
    onToggle: (String) -> Unit,
    onSearch: (LibrarySyncChange.Unmatched) -> Unit,
    onApply: () -> Unit,
) {
    val groups = state.changes.groupBy { it.group() }

    LazyColumnWithAction(
        contentPadding = contentPadding,
        actionLabel = stringResource(MR.strings.anilist_sync_apply, state.selected.size),
        actionEnabled = state.selected.isNotEmpty(),
        onClickAction = onApply,
    ) {
        PreviewGroup.entries.forEach { group ->
            val changes = groups[group].orEmpty()
            if (changes.isEmpty()) return@forEach

            item(key = "header:${group.name}") {
                Text(
                    text = stringResource(group.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            items(changes, key = { it.key }) { change ->
                val searchable = change as? LibrarySyncChange.Unmatched
                val canSearch = searchable != null && searchable.reason != LibrarySyncChange.Unmatched.Reason.NoSource
                ChangeRow(
                    change = change,
                    checked = change.key in state.selected,
                    clickable = change.applicable || canSearch,
                    onClick = {
                        if (change.applicable) {
                            onToggle(change.key)
                        } else if (searchable != null) {
                            onSearch(searchable)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ChangeRow(
    change: LibrarySyncChange,
    checked: Boolean,
    clickable: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = clickable, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = change.title, style = MaterialTheme.typography.bodyMedium)
            change.detail()?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (change.applicable) {
            Checkbox(checked = checked, onCheckedChange = { onClick() })
        }
    }
}

@Composable
private fun ManualSearchDialog(
    search: AnilistLibrarySyncViewModel.Search,
    onSearch: (String) -> Unit,
    onPick: (SManga) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var query by remember(search.change.key) { mutableStateOf(search.change.title) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = search.change.title) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(text = stringResource(MR.strings.action_search)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                when (val results = search.results) {
                    AnilistLibrarySyncViewModel.Search.Results.Idle -> Unit
                    AnilistLibrarySyncViewModel.Search.Results.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    AnilistLibrarySyncViewModel.Search.Results.Failed -> {
                        Text(
                            text = stringResource(MR.strings.anilist_sync_unmatched_search_failed),
                            modifier = Modifier.padding(top = 16.dp),
                        )
                    }
                    is AnilistLibrarySyncViewModel.Search.Results.Found -> {
                        if (results.mangas.isEmpty()) {
                            Text(
                                text = stringResource(MR.strings.no_results_found),
                                modifier = Modifier.padding(top = 16.dp),
                            )
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 280.dp).padding(top = 8.dp)) {
                                items(results.mangas) { manga ->
                                    SearchResultRow(manga = manga, onClick = { onPick(manga) })
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = query.isNotBlank(), onClick = { onSearch(query) }) {
                Text(text = stringResource(MR.strings.action_search))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    )
}

@Composable
private fun SearchResultRow(
    manga: SManga,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Text(text = manga.title, style = MaterialTheme.typography.bodyMedium)
        manga.author?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LibrarySyncChange.detail(): String? = when (this) {
    is LibrarySyncChange.Add -> if (picked) {
        stringResource(MR.strings.anilist_sync_picked_row, manga.title)
    } else {
        stringResource(MR.strings.anilist_sync_match_row, manga.title, (score * 100).toInt())
    }
    is LibrarySyncChange.Link -> stringResource(MR.strings.anilist_sync_link_row, libraryTitle)
    is LibrarySyncChange.Move -> stringResource(
        MR.strings.anilist_sync_move_row,
        from?.categoryName ?: stringResource(MR.strings.none),
        to.categoryName,
    )
    is LibrarySyncChange.Push -> stringResource(MR.strings.anilist_sync_move_row, from.categoryName, to.categoryName)
    is LibrarySyncChange.Remove -> null
    is LibrarySyncChange.Unmatched -> stringResource(
        when (reason) {
            LibrarySyncChange.Unmatched.Reason.NoSource -> MR.strings.anilist_sync_unmatched_no_source
            LibrarySyncChange.Unmatched.Reason.NotFound -> MR.strings.anilist_sync_unmatched_not_found
            LibrarySyncChange.Unmatched.Reason.SearchFailed -> MR.strings.anilist_sync_unmatched_search_failed
        },
    )
}

private enum class PreviewGroup(val titleRes: StringResource) {
    Add(MR.strings.anilist_sync_group_add),
    Review(MR.strings.anilist_sync_group_review),
    Link(MR.strings.anilist_sync_group_link),
    Move(MR.strings.anilist_sync_group_move),
    Push(MR.strings.anilist_sync_group_push),
    Remove(MR.strings.anilist_sync_group_remove),
    Unmatched(MR.strings.anilist_sync_group_unmatched),
}

private fun LibrarySyncChange.group(): PreviewGroup = when (this) {
    is LibrarySyncChange.Add -> if (picked || score >= TitleMatcher.CONFIDENT) PreviewGroup.Add else PreviewGroup.Review
    is LibrarySyncChange.Link -> PreviewGroup.Link
    is LibrarySyncChange.Move -> PreviewGroup.Move
    is LibrarySyncChange.Push -> PreviewGroup.Push
    is LibrarySyncChange.Remove -> PreviewGroup.Remove
    is LibrarySyncChange.Unmatched -> PreviewGroup.Unmatched
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class AnilistLibrarySyncViewModel(
    @AppCoroutineScope private val appScope: CoroutineScope,
    private val sync: AnilistLibrarySync,
    private val trackerManager: TrackerManager,
) : ViewModel() {

    val state: StateFlow<State>
        field = MutableStateFlow<State>(State.Working(0, 0, applying = false))

    val manualSearch: StateFlow<Search?>
        field = MutableStateFlow<Search?>(null)

    private var searchJob: Job? = null

    init {
        if (!trackerManager.aniList.isLoggedIn) {
            state.value = State.Message.NotLoggedIn
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val changes = sync.plan { done, total -> state.value = State.Working(done, total, false) }
                    state.value = if (changes.isEmpty()) {
                        State.Message.UpToDate
                    } else {
                        State.Preview(
                            changes = changes,
                            selected = changes.filter { it.selectedByDefault && it.applicable }.map { it.key }.toSet(),
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logcat(LogPriority.ERROR, e) { "AniList library sync failed to plan" }
                    state.value = State.Message.Error(e.message.orEmpty())
                }
            }
        }
    }

    fun toggle(key: String) = state.update { current ->
        if (current !is State.Preview) return@update current
        val selected = if (key in current.selected) current.selected - key else current.selected + key
        current.copy(selected = selected)
    }

    fun startSearch(change: LibrarySyncChange.Unmatched) {
        searchJob?.cancel()
        manualSearch.value = Search(change, Search.Results.Idle)
    }

    fun search(query: String) {
        val current = manualSearch.value ?: return
        searchJob?.cancel()
        manualSearch.value = current.copy(results = Search.Results.Loading)
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            val results = try {
                Search.Results.Found(sync.search(query.trim()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.WARN, e) { "Could not search for ${current.change.title}" }
                Search.Results.Failed
            }
            manualSearch.update { latest ->
                if (latest == null || latest.change.key != current.change.key) {
                    latest
                } else {
                    latest.copy(results = results)
                }
            }
        }
    }

    fun pick(manga: SManga) {
        val current = manualSearch.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val added = sync.pick(current.change.entry, manga) ?: return@launch
            state.update { preview ->
                if (preview !is State.Preview) return@update preview
                preview.copy(
                    changes = preview.changes.map { if (it.key == current.change.key) added else it },
                    selected = preview.selected + added.key,
                )
            }
            dismissSearch()
        }
    }

    fun dismissSearch() {
        searchJob?.cancel()
        manualSearch.value = null
    }

    fun apply() {
        val preview = state.value as? State.Preview ?: return
        val approved = preview.changes.filter { it.key in preview.selected }
        state.value = State.Working(0, approved.size, applying = true)
        // Finishes even if the screen is left while it runs
        appScope.launch(Dispatchers.IO) {
            val failed = sync.apply(approved) { done, total -> state.value = State.Working(done, total, true) }
            state.value = State.Message.Done(applied = approved.size - failed, failed = failed)
        }
    }

    data class Search(val change: LibrarySyncChange.Unmatched, val results: Results) {

        sealed interface Results {
            data object Idle : Results
            data object Loading : Results
            data object Failed : Results
            data class Found(val mangas: List<SManga>) : Results
        }
    }

    sealed interface State {
        data class Working(val done: Int, val total: Int, val applying: Boolean) : State

        data class Preview(val changes: List<LibrarySyncChange>, val selected: Set<String>) : State

        sealed interface Message : State {
            data object NotLoggedIn : Message
            data object UpToDate : Message
            data class Error(val reason: String) : Message
            data class Done(val applied: Int, val failed: Int) : Message
        }
    }
}
