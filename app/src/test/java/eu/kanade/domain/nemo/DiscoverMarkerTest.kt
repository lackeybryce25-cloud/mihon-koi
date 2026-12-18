package eu.kanade.domain.nemo

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.track.model.Track

class DiscoverMarkerTest {

    @Test
    fun `a title in the library wins over the lists`() {
        discoverMarkerFor(5, libraryIds = setOf(5), onList = true, planning = true) shouldBe DiscoverMarker.IN_LIBRARY
    }

    @Test
    fun `planning is told apart from the other lists`() {
        discoverMarkerFor(5, emptySet(), onList = true, planning = true) shouldBe DiscoverMarker.PLANNING
        discoverMarkerFor(5, emptySet(), onList = true, planning = false) shouldBe DiscoverMarker.ON_LIST
    }

    @Test
    fun `a title you have nothing of has no marker`() {
        discoverMarkerFor(5, libraryIds = setOf(6), onList = false, planning = false) shouldBe DiscoverMarker.NONE
    }

    @Test
    fun `only library titles tracked on AniList count`() {
        val tracks = listOf(
            track(mangaId = 1, trackerId = ANILIST, remoteId = 100),
            track(mangaId = 2, trackerId = ANILIST, remoteId = 200),
            track(mangaId = 1, trackerId = OTHER_TRACKER, remoteId = 300),
            track(mangaId = 3, trackerId = ANILIST, remoteId = 400),
        )

        val ids = libraryAniListIds(libraryMangaIds = setOf(1, 3), tracks = tracks, aniListTrackerId = ANILIST)

        ids shouldBe setOf(100L, 400L)
    }

    @Test
    fun `a hidden title is stored with its name and read back`() {
        val saved = withHiddenDiscover(emptySet(), HiddenDiscover(7, "Mob | Psycho"))

        HiddenDiscover.parseAll(saved) shouldContainExactly listOf(HiddenDiscover(7, "Mob | Psycho"))
    }

    @Test
    fun `hiding a title twice keeps one`() {
        val once = withHiddenDiscover(emptySet(), HiddenDiscover(7, "Old name"))
        val twice = withHiddenDiscover(once, HiddenDiscover(7, "New name"))

        HiddenDiscover.parseAll(twice) shouldContainExactly listOf(HiddenDiscover(7, "New name"))
    }

    @Test
    fun `hidden titles come back sorted by name and a bad line is skipped`() {
        val saved = setOf("2|banana", "1|Apple", "not a line", "x|broken")

        HiddenDiscover.parseAll(saved).map { it.title } shouldContainExactly listOf("Apple", "banana")
    }

    @Test
    fun `restoring removes only the titles asked for`() {
        val saved = setOf("1|One", "2|Two", "3|Three")

        HiddenDiscover.parseAll(withoutHiddenDiscover(saved, setOf(2))).map { it.mediaId } shouldContainExactly
            listOf(1L, 3L)
        withoutHiddenDiscover(saved, setOf(1, 2, 3)) shouldBe emptySet()
    }

    private fun track(mangaId: Long, trackerId: Long, remoteId: Long) = Track(
        id = 0,
        mangaId = mangaId,
        trackerId = trackerId,
        remoteId = remoteId,
        libraryId = null,
        title = "",
        lastChapterRead = 0.0,
        totalChapters = 0,
        status = 0,
        score = 0.0,
        remoteUrl = "",
        startDate = null,
        finishDate = null,
        private = false,
    )

    private companion object {
        const val ANILIST = 2L
        const val OTHER_TRACKER = 1L
    }
}
