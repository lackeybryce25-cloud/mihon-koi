package eu.kanade.tachiyomi.ui.manga.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.domain.nemo.DiaryEntry
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.diaryOf
import eu.kanade.domain.nemo.mangaDiarySubject
import eu.kanade.domain.nemo.withDiaryEntry
import eu.kanade.domain.nemo.withoutDiaryEntry
import eu.kanade.presentation.manga.MangaNotesScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mihon.core.metro.AppCoroutineScope
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaNotesRoute
import mihon.core.navigation.MangaRoute
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.domain.chapter.interactor.GetChaptersByMangaId
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.interactor.UpdateMangaNotes
import tachiyomi.domain.manga.model.Manga
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun MangaNotesScreen(mangaId: Long) {
    val navigator = LocalNavigator.current

    val viewModel = assistedMetroViewModel<MangaNotesViewModel, MangaNotesViewModel.Factory> {
        create(mangaId = mangaId)
    }
    val mangaMissing = viewModel.mangaMissing.collectAsState().value
    LaunchedEffect(mangaMissing) {
        // The manga screen below can't load a missing manga either
        if (mangaMissing) {
            navigator.popTo { it != MangaNotesRoute(mangaId) && (it as? MangaRoute)?.mangaId != mangaId }
        }
    }

    val state = viewModel.state.collectAsState().value
    if (state == null) {
        LoadingScreen()
        return
    }

    MangaNotesScreen(
        state = state,
        navigateUp = navigator::pop,
        onUpdate = viewModel::updateNotes,
        onAddEntry = viewModel::addEntry,
        onEditEntry = viewModel::editEntry,
        onDeleteEntry = viewModel::deleteEntry,
    )
}

@AssistedInject
class MangaNotesViewModel(
    @Assisted private val mangaId: Long,
    @AppCoroutineScope private val appScope: CoroutineScope,
    private val getManga: GetManga,
    private val getChaptersByMangaId: GetChaptersByMangaId,
    private val updateMangaNotes: UpdateMangaNotes,
    private val nemoPreferences: NemoPreferences,
) : ViewModel() {

    val state: StateFlow<State?>
        field = MutableStateFlow<State?>(null)

    val mangaMissing: StateFlow<Boolean>
        field = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val manga = getManga.await(mangaId) ?: run {
                mangaMissing.value = true
                return@launch
            }
            val diary = nemoPreferences.diaryEntries.get().diaryOf(manga.diarySubject())
            state.value = State(manga, manga.notes, diary)
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(mangaId: Long): MangaNotesViewModel
    }

    fun updateNotes(content: String) {
        if (content == state.value?.notes) return

        state.update {
            it?.copy(notes = content)
        }

        // On Main so the debounced saves and the one on leaving are written in order
        appScope.launch(Dispatchers.Main.immediate) {
            updateMangaNotes(mangaId, content)
        }
    }

    fun addEntry(text: String) {
        val manga = state.value?.manga ?: return
        if (text.isBlank()) return

        appScope.launch {
            val chapters = getChaptersByMangaId.await(manga.id)
            val progress = chapters.filter { it.read && it.isRecognizedNumber }.maxOfOrNull { it.chapterNumber }
            val entry = DiaryEntry(
                subject = manga.diarySubject(),
                id = System.currentTimeMillis(),
                text = text,
                progress = progress,
            )
            koiLog { "Diary: added an entry for manga ${manga.id} at chapter $progress" }
            // On Main like the other changes, so two quick changes cannot overwrite each other
            withContext(Dispatchers.Main.immediate) { updateDiary { it.withDiaryEntry(entry) } }
        }
    }

    fun editEntry(entry: DiaryEntry, text: String) {
        if (text.isBlank()) return
        updateDiary { it.withDiaryEntry(entry.copy(text = text)) }
    }

    fun deleteEntry(entry: DiaryEntry) {
        updateDiary { it.withoutDiaryEntry(entry) }
    }

    private fun updateDiary(change: (Set<String>) -> Set<String>) {
        val manga = state.value?.manga ?: return
        val updated = change(nemoPreferences.diaryEntries.get())
        nemoPreferences.diaryEntries.set(updated)
        state.update { it?.copy(diary = updated.diaryOf(manga.diarySubject())) }
    }

    private fun Manga.diarySubject() = mangaDiarySubject(source, url)

    @Immutable
    data class State(
        val manga: Manga,
        val notes: String,
        val diary: List<DiaryEntry>,
    )
}
