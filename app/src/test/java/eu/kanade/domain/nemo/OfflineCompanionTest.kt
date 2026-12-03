package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.Manga
import kotlin.time.Instant

class OfflineCompanionTest {

    private fun title(id: Long, read: Long, total: Long, lastRead: String?) = LibraryManga(
        manga = Manga.create().copy(id = id),
        categories = emptyList(),
        totalChapters = total,
        readCount = read,
        bookmarkCount = 0,
        latestUpload = null,
        chapterFetchedAt = null,
        lastRead = lastRead?.let(Instant::parse),
    )

    @Test
    fun `skips titles not started or with nothing left`() {
        val titles = listOf(
            title(1, read = 0, total = 10, lastRead = null),
            title(2, read = 10, total = 10, lastRead = "2026-12-01T10:00:00Z"),
            title(3, read = 4, total = 10, lastRead = "2026-12-01T10:00:00Z"),
        )

        titles.offlineCandidates().map { it.id } shouldBe listOf(3L)
    }

    @Test
    fun `puts the most recently read first and keeps only the limit`() {
        val titles = listOf(
            title(1, read = 1, total = 5, lastRead = "2026-11-01T10:00:00Z"),
            title(2, read = 1, total = 5, lastRead = "2026-12-02T10:00:00Z"),
            title(3, read = 1, total = 5, lastRead = "2026-11-20T10:00:00Z"),
        )

        titles.offlineCandidates(limit = 2).map { it.id } shouldBe listOf(2L, 3L)
    }
}
