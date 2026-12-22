package eu.kanade.tachiyomi.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.domain.nemo.DiaryEntry
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.mangaDiarySubject
import eu.kanade.domain.nemo.withDiaryEntry
import eu.kanade.domain.track.model.toDbTrack
import eu.kanade.presentation.track.FinishedTitleDialog
import eu.kanade.tachiyomi.data.track.TrackerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mihon.core.metro.AppCoroutineScope
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.track.interactor.GetTracks
import tachiyomi.domain.track.model.Track

/** Asks for the score of each title finished since the last time, one after another, over whatever screen is open. */
@Composable
fun FinishedTitlePrompt() {
    val viewModel = metroViewModel<FinishedTitleViewModel>()
    val current by viewModel.finished.collectAsState()
    val finished = current ?: return
    key(finished.manga.id) {
        FinishedTitleDialog(
            title = finished.manga.title,
            scores = finished.scores,
            scoreIndex = finished.scoreIndex,
            onSave = { scoreIndex, diaryText -> viewModel.save(finished, scoreIndex, diaryText) },
            onDismiss = { viewModel.skip(finished) },
        )
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class FinishedTitleViewModel(
    @AppCoroutineScope private val appScope: CoroutineScope,
    private val nemoPreferences: NemoPreferences,
    private val trackerManager: TrackerManager,
    private val getManga: GetManga,
    private val getTracks: GetTracks,
) : ViewModel() {

    private val anilist get() = trackerManager.aniList

    val finished: StateFlow<Finished?> = nemoPreferences.titlesToScore.changes()
        .map { ids -> ids.firstNotNullOfOrNull { read(it) } }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Null for a title that is gone or no longer linked to AniList, which is passed over. */
    private suspend fun read(id: String): Finished? {
        if (!anilist.isLoggedIn) return null
        val manga = getManga.await(id.toLongOrNull() ?: return null) ?: return null
        val track = aniListTrack(manga.id) ?: return null
        val scores = anilist.getScoreList()
        return Finished(manga, scores, scores.indexOf(anilist.displayScore(track)))
    }

    private suspend fun aniListTrack(mangaId: Long): Track? {
        return getTracks.await(mangaId).firstOrNull { it.trackerId == anilist.id }
    }

    fun save(finished: Finished, scoreIndex: Int, diaryText: String) {
        val manga = finished.manga
        appScope.launch(Dispatchers.IO) {
            val track = aniListTrack(manga.id) ?: return@launch
            if (scoreIndex != finished.scoreIndex) {
                anilist.setRemoteScore(track.toDbTrack(), finished.scores[scoreIndex])
            }
            if (diaryText.isNotBlank()) {
                val entry = DiaryEntry(
                    subject = mangaDiarySubject(manga.source, manga.url),
                    id = System.currentTimeMillis(),
                    text = diaryText,
                    progress = track.lastChapterRead.takeIf { it > 0.0 },
                )
                nemoPreferences.diaryEntries.set(nemoPreferences.diaryEntries.get().withDiaryEntry(entry))
            }
            koiLog { "Finished manga ${manga.id}: scored, diary=${diaryText.isNotBlank()}" }
        }
        skip(finished)
    }

    fun skip(finished: Finished) {
        nemoPreferences.titlesToScore.set(nemoPreferences.titlesToScore.get() - finished.manga.id.toString())
    }

    /** [scoreIndex] is the place of the score it has now in [scores], or 0 or less when it has none. */
    data class Finished(val manga: Manga, val scores: List<String>, val scoreIndex: Int)
}
