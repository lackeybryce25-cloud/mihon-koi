package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.jupiter.api.Test
import kotlin.time.Instant

class AiringCalendarTest {

    private val today = LocalDate(2026, 12, 3)

    private fun show(title: String, status: Long, airsAt: String?, episode: Int = 5) = AnilistAnimeEntry(
        libraryId = title.hashCode().toLong(),
        mediaId = title.hashCode().toLong(),
        title = title,
        status = status,
        progress = 0,
        score = 0,
        startedAt = null,
        completedAt = null,
        episodes = null,
        description = null,
        genres = emptyList(),
        coverUrl = null,
        nextEpisode = airsAt?.let { AnilistAnimeEntry.NextEpisode(episode, Instant.parse(it)) },
        streamingLinks = emptyList(),
    )

    private fun week(vararg entries: AnilistAnimeEntry) = airingWeek(entries.toList(), today, TimeZone.UTC)

    @Test
    fun `gives seven days starting today`() {
        val days = week()

        days.size shouldBe 7
        days.first().date shouldBe today
        days.last().date shouldBe LocalDate(2026, 12, 9)
    }

    @Test
    fun `puts a show on the day it airs and keeps the day's shows in time order`() {
        val days = week(
            show("Late", Anilist.READING, "2026-12-04T20:00:00Z"),
            show("Early", Anilist.READING, "2026-12-04T08:00:00Z"),
        )

        days[1].shows.map { it.entry.title } shouldBe listOf("Early", "Late")
        days[0].shows shouldBe emptyList()
    }

    @Test
    fun `only lists shows being watched`() {
        val days = week(
            show("Planned", Anilist.PLAN_TO_READ, "2026-12-04T08:00:00Z"),
            show("Watching", Anilist.READING, "2026-12-05T08:00:00Z"),
        )

        days.flatMap { it.shows }.map { it.entry.title } shouldBe listOf("Watching")
    }

    @Test
    fun `leaves out shows with no next episode or airing outside the week`() {
        val days = week(
            show("Unknown", Anilist.READING, null),
            show("Far", Anilist.READING, "2026-12-20T08:00:00Z"),
            show("Past", Anilist.READING, "2026-12-01T08:00:00Z"),
        )

        days.flatMap { it.shows } shouldBe emptyList()
    }
}
