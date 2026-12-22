package eu.kanade.domain.track.interactor

import dev.zacsweers.metro.Inject
import eu.kanade.domain.manga.interactor.UpdateManga
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.track.model.toDomainTrack
import eu.kanade.tachiyomi.data.database.models.Track
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.source.model.SManga
import kotlinx.coroutines.CancellationException
import logcat.LogPriority
import mihon.domain.manga.model.toDomainManga
import mihon.domain.source.interactor.UpdateMangaFromRemote
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.chapter.interactor.GetChaptersByMangaId
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.interactor.NetworkToLocalManga
import tachiyomi.domain.track.interactor.UpsertTrack

/**
 * Adds a manga that was found on a source to the library, linked to its AniList entry and in the category of its
 * status. One added to Reading waits in the pond as an egg until its first chapter is read.
 */
@Inject
class AddFoundManga(
    private val trackerManager: TrackerManager,
    private val networkToLocalManga: NetworkToLocalManga,
    private val updateManga: UpdateManga,
    private val updateMangaFromRemote: UpdateMangaFromRemote,
    private val getManga: GetManga,
    private val getChaptersByMangaId: GetChaptersByMangaId,
    private val upsertTrack: UpsertTrack,
    private val moveToStatusCategory: MoveToStatusCategory,
    private val syncChapterProgressWithTrack: SyncChapterProgressWithTrack,
    private val nemoPreferences: NemoPreferences,
) {

    /** Returns the status it has on AniList now, which is not [status] when it was further along already. */
    suspend fun await(found: SManga, sourceId: Long, mediaId: Long, status: AnilistListStatus): AnilistListStatus? {
        val anilist = trackerManager.aniList
        val manga = networkToLocalManga(found.toDomainManga(sourceId))

        // AniList first, so nothing is added to the library when it can't be reached
        val dbTrack = Track.create(anilist.id).also {
            it.manga_id = manga.id
            it.remote_id = mediaId
            it.title = found.title
            it.tracking_url = "https://anilist.co/manga/$mediaId"
        }
        val track = anilist.addOrKeep(dbTrack, status.trackStatus).toDomainTrack(idRequired = false)!!

        if (!manga.favorite) {
            check(updateManga.awaitUpdateFavorite(manga.id, true)) { "Could not add ${found.title} to the library" }
        }
        upsertTrack.await(track)
        moveToStatusCategory.await(track)

        val unread = track.lastChapterRead <= 0.0 && getChaptersByMangaId.await(manga.id).none { it.read }
        if (track.status == AnilistListStatus.READING.trackStatus && unread) {
            nemoPreferences.unhatchedEggs.set(nemoPreferences.unhatchedEggs.get() + manga.id.toString())
        }

        try {
            val added = getManga.await(manga.id) ?: manga
            val _ = updateMangaFromRemote(added, updateDetails = true, updateChapters = true).getOrThrow()
            syncChapterProgressWithTrack.await(manga.id, track, anilist)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // It is added all the same, and opening it fetches the chapters again
            logcat(LogPriority.WARN, e) { "Could not fetch the chapters of ${found.title} after adding it" }
        }
        return AnilistListStatus.fromTrackStatus(track.status)
    }
}
