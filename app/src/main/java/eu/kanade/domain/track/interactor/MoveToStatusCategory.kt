package eu.kanade.domain.track.interactor

import dev.zacsweers.metro.Inject
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.tachiyomi.data.track.TrackerManager
import tachiyomi.core.common.util.system.koiLog
import tachiyomi.domain.category.interactor.CreateCategoryWithName
import tachiyomi.domain.category.interactor.GetCategories
import tachiyomi.domain.category.interactor.ReorderCategory
import tachiyomi.domain.category.interactor.SetMangaCategories
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.manga.interactor.GetManga
import tachiyomi.domain.track.model.Track

/**
 * Moves a library manga to the category of its AniList status when that status changes, so a title that is started
 * or finished changes category by itself. It waits until the AniList library sync has made the status categories,
 * so people who keep their own categories are left alone.
 */
@Inject
class MoveToStatusCategory(
    private val trackerManager: TrackerManager,
    private val getManga: GetManga,
    private val getCategories: GetCategories,
    private val createCategoryWithName: CreateCategoryWithName,
    private val reorderCategory: ReorderCategory,
    private val setMangaCategories: SetMangaCategories,
    private val trackPreferences: TrackPreferences,
) {

    private val managedNames = AnilistListStatus.entries.map { it.categoryName } + AnilistListStatus.REMOVED_CATEGORY

    suspend fun await(track: Track) {
        if (track.trackerId != trackerManager.aniList.id) return
        val status = AnilistListStatus.fromTrackStatus(track.status) ?: return
        if (getManga.await(track.mangaId)?.favorite != true) return

        val managed = getCategories.await().filter { category -> category.isManaged() }
        if (managed.isEmpty()) return

        val target = managed.firstOrNull { it.name.equals(status.categoryName, ignoreCase = true) }
            ?: createCategory(status)
        val current = getCategories.await(track.mangaId).map { it.id }
        val updated = categoriesWithStatus(current, managed.map { it.id }.toSet(), target.id)
        if (updated.toSet() == current.toSet()) return

        setMangaCategories.await(track.mangaId, updated)
        koiLog { "Status category: manga ${track.mangaId} moved to ${status.categoryName}" }
        rememberStatus(track.mangaId, status)
        orderCategories()
    }

    private fun Category.isManaged(): Boolean {
        return managedNames.any { it.equals(name, ignoreCase = true) }
    }

    private suspend fun createCategory(status: AnilistListStatus): Category {
        val _ = createCategoryWithName.await(status.categoryName)
        return getCategories.await().first { it.name.equals(status.categoryName, ignoreCase = true) }
    }

    /** Keeps the sync from taking this move for a change made on AniList. */
    private fun rememberStatus(mangaId: Long, status: AnilistListStatus) {
        val others = trackPreferences.anilistSyncedStatuses.get().filterNot { it.startsWith("$mangaId:") }
        trackPreferences.anilistSyncedStatuses.set(others.toSet() + "$mangaId:${status.trackStatus}")
    }

    /** Keeps the managed categories first, in the order of [managedNames], ahead of the user's own. */
    private suspend fun orderCategories() {
        val categories = getCategories.await()
        managedNames
            .mapNotNull { name -> categories.firstOrNull { it.name.equals(name, ignoreCase = true) } }
            .forEachIndexed { index, category -> val _ = reorderCategory.await(category, index) }
    }

    companion object {
        /** Keeps the user's own categories and swaps the status categories for [target]. */
        fun categoriesWithStatus(current: List<Long>, managedIds: Set<Long>, target: Long): List<Long> {
            return current.filter { it !in managedIds && it != 0L } + target
        }
    }
}
