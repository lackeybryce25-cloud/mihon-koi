package eu.kanade.domain.track.interactor

import dev.zacsweers.metro.Inject
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import tachiyomi.domain.track.interactor.GetTracks
import tachiyomi.domain.track.model.Track

/** Notes the titles the user finishes in the app, so they are asked for a score. */
@Inject
class FinishedTitles(
    private val trackerManager: TrackerManager,
    private val getTracks: GetTracks,
    private val nemoPreferences: NemoPreferences,
) {

    /** Whether [updated] turns a title to completed on AniList. Only true before [updated] is saved. */
    suspend fun isFinishedBy(updated: Track): Boolean {
        if (updated.trackerId != trackerManager.aniList.id) return false
        val saved = getTracks.await(updated.mangaId).firstOrNull { it.trackerId == updated.trackerId }
        return isNewlyFinished(saved, updated)
    }

    fun askForScore(mangaId: Long) {
        nemoPreferences.titlesToScore.set(nemoPreferences.titlesToScore.get() + mangaId.toString())
    }

    companion object {
        /** A title without a [saved] track was only just linked, so it wasn't finished here. */
        fun isNewlyFinished(saved: Track?, updated: Track): Boolean {
            return saved != null && saved.status != Anilist.COMPLETED && updated.status == Anilist.COMPLETED
        }
    }
}
