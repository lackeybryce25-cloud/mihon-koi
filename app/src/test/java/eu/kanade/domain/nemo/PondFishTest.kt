package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.Manga
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.time.Instant

class PondFishTest {

    private val moment = PondMoment(today = LocalDate.of(2026, 6, 10), hour = 14, streak = 0)

    private fun title(
        id: Long,
        read: Long = 2,
        total: Long = 10,
        lastRead: String? = "2026-06-01T10:00:00Z",
        latestUpload: String? = null,
    ) = LibraryManga(
        manga = Manga.create().copy(id = id, title = "Title $id"),
        categories = emptyList(),
        totalChapters = total,
        readCount = read,
        bookmarkCount = 0,
        latestUpload = latestUpload?.let(Instant::parse),
        chapterFetchedAt = null,
        lastRead = lastRead?.let(Instant::parse),
    )

    private fun List<LibraryManga>.school(limit: Int = LIVING_POND_LIMIT) =
        toPondSchool(moment, ZoneOffset.UTC, emptyList(), limit)

    @Test
    fun `puts the most recently read first and counts the rest`() {
        val school = listOf(
            title(1, lastRead = "2026-05-01T10:00:00Z"),
            title(2, lastRead = null),
            title(3, lastRead = "2026-06-05T10:00:00Z"),
        ).school(limit = 2)

        school.fish.map { it.mangaId } shouldBe listOf(3L, 1L)
        school.overflow shouldBe 1
    }

    @Test
    fun `sizes a fish by how far through the title is`() {
        val fish = listOf(title(1, read = 5, total = 10), title(2, read = 0, total = 0)).school().fish

        fish.first { it.mangaId == 1L }.progress shouldBe 0.5f
        fish.first { it.mangaId == 2L }.progress shouldBe 0.5f
    }

    @Test
    fun `glows only for chapters newer than the last read`() {
        val fish = listOf(
            title(1, latestUpload = "2026-06-08T10:00:00Z"),
            title(2, latestUpload = "2026-05-20T10:00:00Z"),
            title(3, read = 10, latestUpload = "2026-06-08T10:00:00Z"),
        ).school().fish.associateBy { it.mangaId }

        fish.getValue(1).hasNewChapters shouldBe true
        fish.getValue(2).hasNewChapters shouldBe false
        fish.getValue(3).hasNewChapters shouldBe false
        fish.getValue(3).caughtUp shouldBe true
    }

    @Test
    fun `gives each fish the spec of its title`() {
        val fish = listOf(title(7), title(8)).school().fish

        fish.forEach { it.spec shouldBe pondSpecFor(it.mangaId) }
    }

    @Test
    fun `grows a fish from baby to elder as the title is read`() {
        val fish = listOf(
            title(1, read = 1, total = 20),
            title(2, read = 10, total = 20),
            title(3, read = 95, total = 100),
            title(4, read = 19, total = 20),
            title(5, read = 0, total = 0),
        ).school().fish.associateBy { it.mangaId }

        fish.getValue(1).stage shouldBe PondStage.BABY
        fish.getValue(2).stage shouldBe PondStage.ADULT
        fish.getValue(3).stage shouldBe PondStage.ELDER
        // Too short a series to be an elder
        fish.getValue(4).stage shouldBe PondStage.ADULT
        fish.getValue(5).stage shouldBe PondStage.ADULT
    }

    @Test
    fun `knows which categories are living`() {
        isLivingPondCategory("Reading") shouldBe true
        isLivingPondCategory(" reading ") shouldBe true
        isLivingPondCategory("Planning") shouldBe false
    }
}
