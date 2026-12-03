package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.result.ResultEffect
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.core.metro.AppCoroutineScope
import mihon.core.navigation.AnilistSyncSearchRoute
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

    ResultEffect<AnilistSyncPickEvent> { viewModel.pick(it.mediaId, it.mangaId) }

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
                    onResolve = viewModel::resolve,
                    onSearch = { navigator.push(AnilistSyncSearchRoute(it.entry.track.remote_id, it.title)) },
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
    onResolve: (LibrarySyncChange.Conflict, keepInApp: Boolean) -> Unit,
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
                if (change is LibrarySyncChange.Conflict) {
                    ConflictRow(change = change, onResolve = onResolve)
                    return@items
                }
                val searchable = change as? LibrarySyncChange.Unmatched
                ChangeRow(
                    change = change,
                    checked = change.key in state.selected,
                    clickable = change.applicable || searchable != null,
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
private fun ConflictRow(
    change: LibrarySyncChange.Conflict,
    onResolve: (LibrarySyncChange.Conflict, keepInApp: Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text = change.title, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = stringResource(
                MR.strings.anilist_sync_conflict_row,
                change.inApp.categoryName,
                change.onAnilist.categoryName,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { onResolve(change, true) }) {
                Text(stringResource(MR.strings.anilist_sync_conflict_keep_app))
            }
            TextButton(onClick = { onResolve(change, false) }) {
                Text(stringResource(MR.strings.anilist_sync_conflict_use_anilist))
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
    is LibrarySyncChange.Conflict -> null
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
    Conflict(MR.strings.anilist_sync_group_conflict),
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
    is LibrarySyncChange.Conflict -> PreviewGroup.Conflict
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

    /** Replaces the [conflict] with the side the user kept, ticked so it is applied. */
    fun resolve(conflict: LibrarySyncChange.Conflict, keepInApp: Boolean) = state.update { current ->
        if (current !is State.Preview) return@update current
        val resolved = if (keepInApp) conflict.keepInApp() else conflict.keepOnAnilist()
        current.copy(
            changes = current.changes.map { if (it.key == conflict.key) resolved else it },
            selected = current.selected + resolved.key,
        )
    }

    /** Swaps the unmatched entry [mediaId] for the manga [mangaId] the user picked from a search. */
    fun pick(mediaId: Long, mangaId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val unmatched = (state.value as? State.Preview)?.changes
                ?.filterIsInstance<LibrarySyncChange.Unmatched>()
                ?.firstOrNull { it.entry.track.remote_id == mediaId }
                ?: return@launch
            val added = sync.pick(unmatched.entry, mangaId) ?: return@launch
            state.update { preview ->
                if (preview !is State.Preview) return@update preview
                preview.copy(
                    changes = preview.changes.map { if (it.key == unmatched.key) added else it },
                    selected = preview.selected + added.key,
                )
            }
        }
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
