package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import kotlin.time.Instant

class EpisodeAlertsTest {

    private val now = Instant.parse("2026-12-03T12:00:00Z")

    private fun show(
        id: Long,
        status: Long = Anilist.READING,
        progress: Int = 0,
        next: Pair<Int, String>? = null,
    ) = AnilistAnimeEntry(
        libraryId = id,
        mediaId = id,
        title = "Show $id",
        status = status,
        progress = progress,
        score = 0,
        startedAt = null,
        completedAt = null,
        episodes = null,
        description = null,
        genres = emptyList(),
        coverUrl = null,
        nextEpisode = next?.let { AnilistAnimeEntry.NextEpisode(it.first, Instant.parse(it.second)) },
        streamingLinks = emptyList(),
    )

    private fun due(id: Long, episode: Int, at: String) = EpisodeSnapshot(id, episode, Instant.parse(at)).encode()

    @Test
    fun `round trips a snapshot and ignores bad data`() {
        val snapshot = EpisodeSnapshot(7, 3, Instant.parse("2026-12-05T10:00:00Z"))

        EpisodeSnapshot.decode(snapshot.encode()) shouldBe snapshot
        EpisodeSnapshot.decode("nonsense") shouldBe null
        EpisodeSnapshot.decode("1|2") shouldBe null
    }

    @Test
    fun `reports an episode that was due since the last check`() {
        val previous = setOf(due(1, 5, "2026-12-02T20:00:00Z"))

        val check = checkEpisodes(previous, listOf(show(1, progress = 4)), now)

        check.aired shouldBe listOf(AiredEpisode(1, "Show 1", 5))
    }

    @Test
    fun `reports nothing on the first check and starts remembering`() {
        val check = checkEpisodes(emptySet(), listOf(show(1, next = 5 to "2026-12-05T10:00:00Z")), now)

        check.aired shouldBe emptyList()
        check.snapshot shouldBe setOf(due(1, 5, "2026-12-05T10:00:00Z"))
    }

    @Test
    fun `keeps waiting for an episode that has not aired yet`() {
        val previous = setOf(due(1, 5, "2026-12-05T10:00:00Z"))

        val check = checkEpisodes(previous, listOf(show(1, next = 5 to "2026-12-05T10:00:00Z")), now)

        check.aired shouldBe emptyList()
        check.snapshot shouldBe previous
    }

    @Test
    fun `skips an episode already watched`() {
        val previous = setOf(due(1, 5, "2026-12-02T20:00:00Z"))

        checkEpisodes(previous, listOf(show(1, progress = 5)), now).aired shouldBe emptyList()
    }

    @Test
    fun `skips shows that are no longer being watched`() {
        val previous = setOf(due(1, 5, "2026-12-02T20:00:00Z"), due(2, 1, "2026-12-02T20:00:00Z"))

        val check = checkEpisodes(previous, listOf(show(1, status = Anilist.COMPLETED), show(2)), now)

        check.aired.map { it.mediaId } shouldBe listOf(2L)
    }

    @Test
    fun `does not report an episode that was put off`() {
        val previous = setOf(due(1, 5, "2026-12-02T20:00:00Z"))
        val putOff = listOf(show(1, next = 5 to "2026-12-09T20:00:00Z"))

        val check = checkEpisodes(previous, putOff, now)

        check.aired shouldBe emptyList()
        check.snapshot shouldBe setOf(due(1, 5, "2026-12-09T20:00:00Z"))
    }

    @Test
    fun `does not report the same episode twice when AniList is slow to move on`() {
        val previous = setOf(due(1, 5, "2026-12-02T20:00:00Z"))
        val slow = listOf(show(1, next = 5 to "2026-12-02T20:00:00Z"))

        val check = checkEpisodes(previous, slow, now)

        check.aired.size shouldBe 1
        check.snapshot shouldBe emptySet()
    }
}
