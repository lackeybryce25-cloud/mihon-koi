package eu.kanade.domain.track.interactor

import dev.zacsweers.metro.Inject
import eu.kanade.domain.manga.interactor.UpdateManga
import eu.kanade.domain.manga.model.toSManga
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.track.model.FoundMatch
import eu.kanade.domain.track.model.LibrarySyncChange
import eu.kanade.domain.track.model.TitleMatcher
import eu.kanade.domain.track.model.toDomainTrack
import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.data.track.anilist.AnilistListEntry
import eu.kanade.tachiyomi.source.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import logcat.LogPriority
import mihon.domain.manga.model.toDomainManga
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.category.interactor.CreateCategoryWithName
import tachiyomi.domain.category.interactor.DeleteCategory
import tachiyomi.domain.category.interactor.GetCategories
import tachiyomi.domain.category.interactor.ReorderCategory
import tachiyomi.domain.category.interactor.SetMangaCategories
import tachiyomi.domain.category.interactor.SetSortModeForCategory
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.library.model.LibrarySort
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.manga.interactor.NetworkToLocalManga
import tachiyomi.domain.source.service.SourceManager
import tachiyomi.domain.track.interactor.GetTracksPerManga
import tachiyomi.domain.track.interactor.UpsertTrack
import java.util.concurrent.atomic.AtomicInteger
import tachiyomi.domain.track.model.Track as DomainTrack

/**
 * Brings the library in line with the user's AniList manga list, one category per list status.
 *
 * [plan] changes nothing in the library or on AniList, it only notes which statuses already agree. The rest waits
 * until [apply] is given the changes the user approved.
 */
@Inject
class AnilistLibrarySync(
    private val trackerManager: TrackerManager,
    private val sourceManager: SourceManager,
    private val getLibraryManga: GetLibraryManga,
    private val getManga: GetManga,
    private val getTracksPerManga: GetTracksPerManga,
    private val getCategories: GetCategories,
    private val createCategoryWithName: CreateCategoryWithName,
    private val deleteCategory: DeleteCategory,
    private val reorderCategory: ReorderCategory,
    private val setSortModeForCategory: SetSortModeForCategory,
    private val setMangaCategories: SetMangaCategories,
    private val networkToLocalManga: NetworkToLocalManga,
    private val updateManga: UpdateManga,
    private val upsertTrack: UpsertTrack,
    private val syncChapterProgressWithTrack: SyncChapterProgressWithTrack,
    private val trackPreferences: TrackPreferences,
    private val libraryPreferences: LibraryPreferences,
    private val nemoPreferences: NemoPreferences,
) {

    private val anilist get() = trackerManager.aniList

    private val managedNames = AnilistListStatus.entries.map { it.categoryName } + AnilistListStatus.REMOVED_CATEGORY

    suspend fun plan(onProgress: (done: Int, total: Int) -> Unit): List<LibrarySyncChange> {
        check(anilist.isLoggedIn) { "Not logged in to AniList" }

        val entries = anilist.getMangaList()
        val library = getLibraryManga.await()
        val tracksByManga = getTracksPerManga.await()
        val allCategories = getCategories.await()
        val synced = readSyncedStatuses()

        val statusCategoryIds = AnilistListStatus.entries.associateWith { status ->
            allCategories.firstOrNull { it.name.equals(status.categoryName, ignoreCase = true) }?.id
        }
        val removedCategoryId = allCategories
            .firstOrNull { it.name.equals(AnilistListStatus.REMOVED_CATEGORY, ignoreCase = true) }
            ?.id

        fun LibraryManga.statusOnDevice(): AnilistListStatus? {
            return AnilistListStatus.entries.firstOrNull { status ->
                statusCategoryIds[status]?.let { it in categories } == true
            }
        }

        val tracked = library.mapNotNull { libraryManga ->
            val track = tracksByManga[libraryManga.id]?.firstOrNull { it.trackerId == anilist.id }
            track?.let { libraryManga to it }
        }
        val entryByMediaId = entries.associateBy { it.track.remote_id }
        val trackedMediaIds = tracked.map { (_, track) -> track.remoteId }.toSet()

        val changes = mutableListOf<LibrarySyncChange>()
        val agreed = mutableMapOf<Long, Long>()

        tracked.forEach { (libraryManga, track) ->
            val entry = entryByMediaId[track.remoteId]
            if (entry == null) {
                // An empty list is more likely a failed read than a user who emptied it.
                val alreadyRemoved = removedCategoryId != null && removedCategoryId in libraryManga.categories
                if (entries.isNotEmpty() && !alreadyRemoved) {
                    changes += LibrarySyncChange.Remove(libraryManga.id, libraryManga.manga.title)
                }
                return@forEach
            }

            val remote = AnilistListStatus.fromTrackStatus(entry.track.status) ?: return@forEach
            val local = libraryManga.statusOnDevice()
            val lastSynced = synced[libraryManga.id]?.let(AnilistListStatus::fromTrackStatus)
            val entryLibraryId = entry.track.library_id

            when {
                // Remembered, so a later move in the app or on AniList is known to be a change.
                local == remote -> if (lastSynced != remote) agreed[libraryManga.id] = remote.trackStatus
                // Only the app moved it since the last sync.
                local != null && lastSynced != null && remote == lastSynced && entryLibraryId != null ->
                    changes += LibrarySyncChange.Push(libraryManga.id, track, entryLibraryId, lastSynced, local)
                // Both moved since the last sync, so neither is overwritten until the user picks.
                local != null && lastSynced != null && local != lastSynced && remote != lastSynced &&
                    entryLibraryId != null ->
                    changes += LibrarySyncChange.Conflict(
                        mangaId = libraryManga.id,
                        track = track,
                        entry = entry,
                        libraryId = entryLibraryId,
                        inApp = local,
                        onAnilist = remote,
                    )
                // AniList changed, so it wins.
                else -> changes += LibrarySyncChange.Move(libraryManga.id, track, entry, local, remote)
            }
        }

        if (agreed.isNotEmpty()) writeSyncedStatuses(synced + agreed)

        val untracked = entries.filter { it.track.remote_id !in trackedMediaIds }
        val libraryWithoutAnilist = library.filter { libraryManga ->
            tracksByManga[libraryManga.id].orEmpty().none { it.trackerId == anilist.id }
        }
        val source = defaultSource()
        val foundBefore = if (trackPreferences.anilistQuickSync.get()) readFoundMatches() else emptyMap()

        val searchPermits = Semaphore(SEARCH_CONCURRENCY)
        val resolved = AtomicInteger(0)
        val untrackedChanges = coroutineScope {
            untracked.map { entry ->
                async {
                    val foundMatch = foundBefore[entry.track.remote_id]
                    val change = resolveUntracked(entry, libraryWithoutAnilist, source, foundMatch, searchPermits)
                    onProgress(resolved.incrementAndGet(), untracked.size)
                    change
                }
            }.awaitAll()
        }
        changes += untrackedChanges

        writeFoundMatches(untrackedChanges.filterIsInstance<LibrarySyncChange.Add>().map(FoundMatch::of))
        koiLog {
            val counts = changes.groupingBy { it::class.simpleName }.eachCount()
            "AniList sync plan: ${entries.size} on AniList, ${library.size} in library, changes $counts"
        }
        return changes
    }

    /** The change that adds the manga [mangaId], which the user picked from a search, for [entry]. */
    suspend fun pick(entry: AnilistListEntry, mangaId: Long): LibrarySyncChange.Add? {
        val manga = getManga.await(mangaId) ?: return null
        val score = TitleMatcher.score(entry.titles, manga.title)
        return LibrarySyncChange.Add(entry, manga.source, manga.toSManga(), score, picked = true)
    }

    private suspend fun defaultSource(): Source? {
        return trackPreferences.anilistDefaultSource.get().takeIf { it != -1L }?.let { sourceManager.get(it) }
    }

    /**
     * Decides what to do with an AniList entry that no library manga tracks yet. A [foundMatch] from the last sync
     * stands in for searching again, as long as the default source is still the one it came from.
     */
    private suspend fun resolveUntracked(
        entry: AnilistListEntry,
        libraryWithoutAnilist: List<LibraryManga>,
        source: Source?,
        foundMatch: FoundMatch?,
        searchPermits: Semaphore,
    ): LibrarySyncChange {
        // A novel would be matched with the manga of the same title and take over its link to AniList
        if (entry.isNovel) return LibrarySyncChange.Unmatched(entry, LibrarySyncChange.Unmatched.Reason.NotFound)

        val inLibrary = libraryWithoutAnilist
            .map { it to TitleMatcher.score(entry.titles, it.manga.title) }
            .filter { (_, score) -> score >= TitleMatcher.CONFIDENT }
            .maxByOrNull { (_, score) -> score }
        if (inLibrary != null) {
            return LibrarySyncChange.Link(entry, inLibrary.first.id, inLibrary.first.manga.title)
        }

        if (source == null) {
            return LibrarySyncChange.Unmatched(entry, LibrarySyncChange.Unmatched.Reason.NoSource)
        }

        if (foundMatch != null && foundMatch.sourceId == source.id) {
            return LibrarySyncChange.Add(entry, source.id, foundMatch.toSManga(), foundMatch.score)
        }

        return searchPermits.withPermit { findInSource(source, entry) }
    }

    private suspend fun findInSource(source: Source, entry: AnilistListEntry): LibrarySyncChange {
        val results = try {
            source.getSearchManga(1, entry.titles.first(), source.getFilterList()).mangas
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logcat(LogPriority.WARN, e) { "Could not search ${source.name} for ${entry.track.title}" }
            return LibrarySyncChange.Unmatched(entry, LibrarySyncChange.Unmatched.Reason.SearchFailed)
        }

        val best = results
            .map { it to TitleMatcher.score(entry.titles, it.title) }
            .maxByOrNull { (_, score) -> score }

        return if (best == null || best.second < TitleMatcher.POSSIBLE) {
            LibrarySyncChange.Unmatched(entry, LibrarySyncChange.Unmatched.Reason.NotFound)
        } else {
            LibrarySyncChange.Add(entry, source.id, best.first, best.second)
        }
    }

    /** Applies [changes] and returns how many failed. */
    suspend fun apply(changes: List<LibrarySyncChange>, onProgress: (done: Int, total: Int) -> Unit): Int {
        val categoryIds = ensureCategories(changes)
        val managedIds = categoryIds.values.toSet()
        val categoriesByManga = getLibraryManga.await().associate { it.id to it.categories }
        val synced = readSyncedStatuses().toMutableMap()

        /** Keeps the user's own categories and swaps only the ones this sync manages. */
        fun categoriesFor(mangaId: Long, target: String): List<Long> {
            val kept = categoriesByManga[mangaId].orEmpty().filter { it !in managedIds && it != 0L }
            return kept + categoryIds.getValue(target)
        }

        var failed = 0
        changes.forEachIndexed { index, change ->
            onProgress(index, changes.size)
            try {
                when (change) {
                    is LibrarySyncChange.Add -> {
                        val local = networkToLocalManga(change.manga.toDomainManga(change.sourceId))
                        updateManga.awaitUpdateFavorite(local.id, true)
                        val status = AnilistListStatus.fromTrackStatus(change.entry.track.status)!!
                        setMangaCategories.await(local.id, categoriesFor(local.id, status.categoryName))
                        upsertTrack.await(change.entry.trackFor(local.id))
                        synced[local.id] = status.trackStatus
                    }
                    is LibrarySyncChange.Link -> {
                        val status = AnilistListStatus.fromTrackStatus(change.entry.track.status)!!
                        setMangaCategories.await(change.mangaId, categoriesFor(change.mangaId, status.categoryName))
                        val track = change.entry.trackFor(change.mangaId)
                        upsertTrack.await(track)
                        syncChapterProgressWithTrack.await(change.mangaId, track, anilist)
                        synced[change.mangaId] = status.trackStatus
                    }
                    is LibrarySyncChange.Move -> {
                        setMangaCategories.await(change.mangaId, categoriesFor(change.mangaId, change.to.categoryName))
                        val track = change.track.copy(
                            status = change.entry.track.status,
                            lastChapterRead = change.entry.track.last_chapter_read,
                            score = change.entry.track.score,
                            totalChapters = change.entry.track.total_chapters,
                        )
                        upsertTrack.await(track)
                        syncChapterProgressWithTrack.await(change.mangaId, track, anilist)
                        synced[change.mangaId] = change.to.trackStatus
                    }
                    is LibrarySyncChange.Push -> {
                        anilist.updateMangaStatus(change.libraryId, change.to.trackStatus)
                        upsertTrack.await(change.track.copy(status = change.to.trackStatus))
                        synced[change.mangaId] = change.to.trackStatus
                    }
                    is LibrarySyncChange.Remove -> {
                        setMangaCategories.await(
                            change.mangaId,
                            categoriesFor(change.mangaId, AnilistListStatus.REMOVED_CATEGORY),
                        )
                        synced.remove(change.mangaId)
                    }
                    is LibrarySyncChange.Conflict, is LibrarySyncChange.Unmatched -> Unit
                }
                koiLog { "AniList sync applied ${change::class.simpleName}: ${change.title}" }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed++
                logcat(LogPriority.ERROR, e) { "AniList library sync failed for ${change.title}" }
            }
        }
        onProgress(changes.size, changes.size)

        writeSyncedStatuses(synced)
        deleteRemovedCategoryIfEmpty()
        orderCategories()
        applySortDefaultsOnce()
        return failed
    }

    /** Creates the categories the changes need, and returns every managed category's id by name. */
    private suspend fun ensureCategories(changes: List<LibrarySyncChange>): Map<String, Long> {
        val needed = buildSet {
            changes.forEach { change ->
                when (change) {
                    is LibrarySyncChange.Add -> AnilistListStatus.fromTrackStatus(change.entry.track.status)
                    is LibrarySyncChange.Link -> AnilistListStatus.fromTrackStatus(change.entry.track.status)
                    is LibrarySyncChange.Move -> change.to
                    else -> null
                }?.let { add(it.categoryName) }
            }
            if (changes.any { it is LibrarySyncChange.Remove }) add(AnilistListStatus.REMOVED_CATEGORY)
        }

        val existing = getCategories.await()
        managedNames
            .filter { name -> name in needed && existing.none { it.name.equals(name, ignoreCase = true) } }
            .forEach { val _ = createCategoryWithName.await(it) }

        return getCategories.await()
            .mapNotNull { category ->
                managedNames.firstOrNull { it.equals(category.name, ignoreCase = true) }?.let { it to category.id }
            }
            .toMap()
    }

    /** Keeps the managed categories first, in the order of [managedNames], ahead of the user's own. */
    private suspend fun orderCategories() {
        val categories = getCategories.await()
        managedNames
            .mapNotNull { name -> categories.firstOrNull { it.name.equals(name, ignoreCase = true) } }
            .forEachIndexed { index, category -> val _ = reorderCategory.await(category, index) }
    }

    /** Sorts Reading by what was read last and Planning by title, once, before the user picks their own sort. */
    private suspend fun applySortDefaultsOnce() {
        if (nemoPreferences.anilistSortDefaultsApplied.get()) return

        val categories = getCategories.await()
        fun idOf(status: AnilistListStatus): Long? {
            return categories.firstOrNull { it.name.equals(status.categoryName, ignoreCase = true) }?.id
        }
        val readingId = idOf(AnilistListStatus.READING)
        val planningId = idOf(AnilistListStatus.PLANNING)
        if (readingId == null && planningId == null) return

        if (!libraryPreferences.categorizedDisplaySettings.get()) {
            // Every category starts from the sort they all share now, so only these two change
            val shared = libraryPreferences.sortingMode.get()
            setSortModeForCategory.await(categoryId = null, type = shared.type, direction = shared.direction)
            libraryPreferences.categorizedDisplaySettings.set(true)
        }
        if (readingId != null) {
            setSortModeForCategory.await(readingId, LibrarySort.Type.LastRead, LibrarySort.Direction.Descending)
        }
        if (planningId != null) {
            setSortModeForCategory.await(planningId, LibrarySort.Type.Alphabetical, LibrarySort.Direction.Ascending)
        }
        nemoPreferences.anilistSortDefaultsApplied.set(true)
    }

    private suspend fun deleteRemovedCategoryIfEmpty() {
        val removed = getCategories.await()
            .firstOrNull { it.name.equals(AnilistListStatus.REMOVED_CATEGORY, ignoreCase = true) }
            ?: return
        if (getLibraryManga.await().none { removed.id in it.categories }) {
            val _ = deleteCategory.await(removed.id)
        }
    }

    private fun AnilistListEntry.trackFor(mangaId: Long): DomainTrack {
        track.manga_id = mangaId
        return track.toDomainTrack(idRequired = false)!!
    }

    private fun readSyncedStatuses(): Map<Long, Long> {
        return trackPreferences.anilistSyncedStatuses.get()
            .mapNotNull { entry ->
                val (mangaId, status) = entry.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
                (mangaId.toLongOrNull() ?: return@mapNotNull null) to (status.toLongOrNull() ?: return@mapNotNull null)
            }
            .toMap()
    }

    private fun writeSyncedStatuses(statuses: Map<Long, Long>) {
        trackPreferences.anilistSyncedStatuses.set(statuses.map { (mangaId, status) -> "$mangaId:$status" }.toSet())
    }

    private fun readFoundMatches(): Map<Long, FoundMatch> {
        return trackPreferences.anilistFoundMatches.get()
            .mapNotNull(FoundMatch::decode)
            .associateBy { it.mediaId }
    }

    /** Replaces what was kept from the last sync, so matches that were added or are gone aren't kept forever. */
    private fun writeFoundMatches(matches: List<FoundMatch>) {
        trackPreferences.anilistFoundMatches.set(matches.map { it.encode() }.toSet())
    }

    private companion object {
        /** The source's own rate limit still applies, so this only keeps the waiting overlapped. */
        const val SEARCH_CONCURRENCY = 5
    }
}
