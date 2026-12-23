package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test
import kotlin.time.Instant

class AnimePondFishTest {

    private val moment = PondMoment(today = java.time.LocalDate.of(2026, 6, 10), hour = 14, streak = 0)

    private fun anime(
        id: Long,
        status: Long = Anilist.READING,
        progress: Int = 0,
        episodes: Int? = 12,
        startedAt: LocalDate? = null,
        airsAt: String? = null,
        nextNumber: Int = 1,
    ) = AnilistAnimeEntry(
        libraryId = id,
        mediaId = id + 1_000,
        title = "Show $id",
        status = status,
        progress = progress,
        score = 0,
        startedAt = startedAt,
        completedAt = null,
        episodes = episodes,
        description = null,
        genres = emptyList(),
        coverUrl = null,
        nextEpisode = airsAt?.let { AnilistAnimeEntry.NextEpisode(nextNumber, Instant.parse(it)) },
        streamingLinks = emptyList(),
    )

    private fun List<AnilistAnimeEntry>.school(limit: Int = LIVING_POND_LIMIT) =
        toAnimePondSchool(moment, CustomEggs(), limit)

    @Test
    fun `puts the soonest airing first, then the most recently started`() {
        val school = listOf(
            anime(1, startedAt = LocalDate(2026, 5, 1)),
            anime(2, airsAt = "2026-06-12T10:00:00Z"),
            anime(3, airsAt = "2026-06-11T10:00:00Z"),
            anime(4, startedAt = LocalDate(2026, 6, 1)),
        ).school(limit = 3)

        school.fish.map { it.titleId } shouldBe listOf(3L, 2L, 4L)
        school.overflow shouldBe 1
    }

    @Test
    fun `sizes a fish by the episodes watched`() {
        val fish = listOf(
            anime(1, progress = 6, episodes = 12),
            anime(2, progress = 6, episodes = null),
            anime(3, status = Anilist.COMPLETED, progress = 6, episodes = null),
        ).school().fish.associateBy { it.titleId }

        fish.getValue(1).progress shouldBe 0.5f
        fish.getValue(2).progress shouldBe 0.5f
        fish.getValue(3).progress shouldBe 1f
    }

    @Test
    fun `glows only while behind the episodes that have aired`() {
        val fish = listOf(
            anime(1, progress = 3, airsAt = "2026-06-12T10:00:00Z", nextNumber = 5),
            anime(2, progress = 4, airsAt = "2026-06-12T10:00:00Z", nextNumber = 5),
            anime(3, progress = 11, episodes = 12),
            anime(4, progress = 12, episodes = 12),
            anime(5, progress = 0, episodes = null),
        ).school().fish.associateBy { it.titleId }

        fish.getValue(1).hasNewChapters shouldBe true
        fish.getValue(2).hasNewChapters shouldBe false
        fish.getValue(2).caughtUp shouldBe true
        fish.getValue(3).hasNewChapters shouldBe true
        fish.getValue(4).caughtUp shouldBe true
        fish.getValue(5).hasNewChapters shouldBe false
        fish.getValue(5).caughtUp shouldBe false
    }

    @Test
    fun `a finished show is caught up`() {
        val fish = listOf(anime(1, status = Anilist.COMPLETED, progress = 12)).school().fish.single()

        fish.caughtUp shouldBe true
    }

    @Test
    fun `gives each fish the spec of its show`() {
        listOf(anime(7), anime(8)).school().fish.forEach { it.spec shouldBe pondSpecFor(it.titleId) }
    }

    @Test
    fun `grows a fish from baby to elder as the show is watched`() {
        val fish = listOf(
            anime(1, progress = 1, episodes = 20),
            anime(2, progress = 10, episodes = 20),
            anime(3, progress = 950, episodes = 1_000),
            anime(4, progress = 0, episodes = null),
        ).school().fish.associateBy { it.titleId }

        fish.getValue(1).stage shouldBe PondStage.BABY
        fish.getValue(2).stage shouldBe PondStage.ADULT
        fish.getValue(3).stage shouldBe PondStage.ELDER
        fish.getValue(4).stage shouldBe PondStage.ADULT
    }

    @Test
    fun `knows which statuses are living`() {
        isLivingPondStatus(Anilist.READING) shouldBe true
        isLivingPondStatus(Anilist.REREADING) shouldBe true
        isLivingPondStatus(Anilist.PLAN_TO_READ) shouldBe false
        isLivingPondStatus(Anilist.COMPLETED) shouldBe false
    }
}
