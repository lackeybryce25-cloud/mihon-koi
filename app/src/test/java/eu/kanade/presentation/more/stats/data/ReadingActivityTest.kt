package eu.kanade.presentation.more.stats.data

import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.manga.model.MangaCover
import kotlin.time.Instant

@Execution(ExecutionMode.CONCURRENT)
class ReadingActivityTest {

    private val zone = TimeZone.UTC
    private val today = LocalDate(2026, 12, 3)

    private fun read(date: String, duration: Long = 0L): HistoryWithRelations {
        return HistoryWithRelations(
            id = 1,
            chapterId = 1,
            mangaId = 1,
            title = "Title",
            chapterNumber = 1.0,
            readAt = Instant.parse("${date}T12:00:00Z"),
            readDuration = duration,
            coverData = MangaCover(mangaId = 1, sourceId = 1, isMangaFavorite = true, url = null, lastModified = null),
        )
    }

    @Test
    fun `counts a streak that runs up to today`() {
        val history = listOf("2026-12-01", "2026-12-02", "2026-12-03").map { read(it) }

        val activity = ReadingActivity.from(history, today, zone)

        activity.currentStreak shouldBe 3
        activity.longestStreak shouldBe 3
    }

    @Test
    fun `keeps yesterday's streak until today has reading`() {
        val history = listOf("2026-12-01", "2026-12-02").map { read(it) }

        ReadingActivity.from(history, today, zone).currentStreak shouldBe 2
    }

    @Test
    fun `ends the streak after a missed day but keeps the longest`() {
        val history = listOf("2026-11-20", "2026-11-21", "2026-11-22", "2026-12-03").map { read(it) }

        val activity = ReadingActivity.from(history, today, zone)

        activity.currentStreak shouldBe 1
        activity.longestStreak shouldBe 3
    }

    @Test
    fun `groups chapters and time into weeks that start on Monday`() {
        // 2026-12-03 is a Thursday, so its week starts on Monday the 30th of November
        val history = listOf(
            read("2026-11-30", duration = 1000),
            read("2026-12-03", duration = 2000),
            read("2026-11-29", duration = 500),
        )

        val weeks = ReadingActivity.from(history, today, zone).weeks

        weeks.size shouldBe ReadingActivity.WEEKS
        weeks.last().start shouldBe LocalDate(2026, 11, 30)
        weeks.last().chapters shouldBe 2
        weeks.last().readDuration shouldBe 3000
        weeks[weeks.size - 2].chapters shouldBe 1
    }

    @Test
    fun `has no streak without history`() {
        val activity = ReadingActivity.from(emptyList(), today, zone)

        activity.currentStreak shouldBe 0
        activity.longestStreak shouldBe 0
    }
}
