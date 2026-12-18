package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.chapter.model.Chapter

class FallbackChapterMatchTest {

    private fun chapter(name: String, number: String?, url: String = name) =
        Chapter.create().copy(name = name, number = number, url = url)

    private val candidates = listOf(
        chapter("Ch. 12", "12", url = "/12"),
        chapter("Ch. 11.5", "11.5", url = "/11.5"),
        chapter("Ch. 11", "11", url = "/11"),
        chapter("Oneshot special", null, url = "/special"),
    )

    @Test
    fun `a numbered chapter matches the one with its number`() {
        matchingChapter(chapter("Chapter 11", "11"), candidates)?.url shouldBe "/11"
        matchingChapter(chapter("Chapter 11.5", "11.5"), candidates)?.url shouldBe "/11.5"
    }

    @Test
    fun `a number the other source doesn't have matches nothing`() {
        matchingChapter(chapter("Chapter 13", "13"), candidates) shouldBe null
    }

    @Test
    fun `an unnumbered chapter matches by name, ignoring case and punctuation`() {
        matchingChapter(chapter("ONESHOT: Special!", null), candidates)?.url shouldBe "/special"
    }

    @Test
    fun `an unnumbered chapter without a matching name matches nothing`() {
        matchingChapter(chapter("Extra", null), candidates) shouldBe null
        matchingChapter(chapter("", null), candidates) shouldBe null
    }

    @Test
    fun `the first of several chapters with the number wins`() {
        val twoGroups = listOf(chapter("Ch. 5 (A)", "5", url = "/a"), chapter("Ch. 5 (B)", "5", url = "/b"))

        matchingChapter(chapter("Chapter 5", "5"), twoGroups)?.url shouldBe "/a"
    }
}
