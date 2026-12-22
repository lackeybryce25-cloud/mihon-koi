package eu.kanade.domain.track.interactor

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import tachiyomi.domain.track.model.Track

@Execution(ExecutionMode.CONCURRENT)
class FinishedTitlesTest {

    @Test
    fun `a title that goes from reading to completed is finished`() {
        FinishedTitles.isNewlyFinished(track(Anilist.READING), track(Anilist.COMPLETED)) shouldBe true
        FinishedTitles.isNewlyFinished(track(Anilist.REREADING), track(Anilist.COMPLETED)) shouldBe true
    }

    @Test
    fun `a change to a title that was completed already doesn't ask again`() {
        FinishedTitles.isNewlyFinished(track(Anilist.COMPLETED), track(Anilist.COMPLETED)) shouldBe false
    }

    @Test
    fun `a title that was only just linked isn't finished here`() {
        FinishedTitles.isNewlyFinished(null, track(Anilist.COMPLETED)) shouldBe false
    }

    @Test
    fun `a title still being read isn't finished`() {
        FinishedTitles.isNewlyFinished(track(Anilist.READING), track(Anilist.READING)) shouldBe false
    }

    private fun track(status: Long) = Track(
        id = 1,
        mangaId = 1,
        trackerId = 2,
        remoteId = 1,
        libraryId = 1,
        title = "Title",
        lastChapterRead = 1.0,
        totalChapters = 1,
        status = status,
        score = 0.0,
        remoteUrl = "",
        startDate = null,
        finishDate = null,
        private = false,
    )
}
