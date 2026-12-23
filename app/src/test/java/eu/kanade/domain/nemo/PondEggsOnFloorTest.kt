package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.Manga
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.time.Instant

class PondEggsOnFloorTest {

    private val moment = PondMoment(today = LocalDate.of(2026, 12, 21), hour = 12, streak = 0)

    private fun title(id: Long, read: Long = 0, added: String? = null) = LibraryManga(
        manga = Manga.create().copy(id = id, title = "Title $id", favoriteAt = added?.let(Instant::parse)),
        categories = emptyList(),
        totalChapters = 10,
        readCount = read,
        bookmarkCount = 0,
        latestUpload = null,
        chapterFetchedAt = null,
        lastRead = null,
    )

    private fun List<LibraryManga>.school(unhatched: Set<Long>, limit: Int = LIVING_POND_LIMIT) =
        toPondSchool(moment, ZoneOffset.UTC, CustomEggs(), limit, unhatched)

    @Test
    fun `only the titles waiting as eggs are eggs`() {
        val school = listOf(title(1), title(2), title(3, read = 4)).school(unhatched = setOf(1))

        school.eggs.map { it.titleId } shouldBe listOf(1L)
        school.fish.map { it.titleId } shouldBe listOf(2L, 3L)
        school.hatching shouldBe emptyList()
        school.overflow shouldBe 0
    }

    @Test
    fun `an egg hatches once a chapter is read and isn't a fish until then`() {
        val school = listOf(title(1, read = 1), title(2)).school(unhatched = setOf(1))

        school.hatching.map { it.titleId } shouldBe listOf(1L)
        school.eggs shouldBe emptyList()
        school.fish.map { it.titleId } shouldBe listOf(2L)
    }

    @Test
    fun `eggs don't push fish out and the newest are shown`() {
        val fish = (1L..5L).map { title(it, read = 1) }
        val eggs = (11L..18L).map { title(it, added = "2026-12-${it}T00:00:00Z") }

        val school = (fish + eggs).school(unhatched = (11L..18L).toSet(), limit = 5)

        school.fish.size shouldBe 5
        school.eggs.map { it.titleId } shouldBe listOf(18L, 17L, 16L, 15L, 14L, 13L)
        school.overflow shouldBe 2
    }

    @Test
    fun `an egg's place stays in the pond`() {
        listOf(0L, 1L, 2L, 987_654L, Long.MAX_VALUE / 2).forEach { id ->
            (eggPlace(id) in 0f..1f) shouldBe true
        }
        (1L..6L).map { eggPlace(it) }.distinct().size shouldBe 6
    }
}
