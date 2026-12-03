package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class DiaryTest {

    private val subject = mangaDiarySubject(sourceId = 7, url = "/manga/one")

    @Test
    fun `keeps text with line breaks and tabs`() {
        val entry = DiaryEntry(subject, id = 1, text = "first\n\tsecond", progress = 12.5)

        DiaryEntry.decode(entry.encode()) shouldBe entry
    }

    @Test
    fun `lists the entries of one title newest first`() {
        val older = DiaryEntry(subject, id = 1, text = "older", progress = 1.0)
        val newer = DiaryEntry(subject, id = 2, text = "newer", progress = 2.0)
        val other = DiaryEntry(animeDiarySubject(5), id = 3, text = "other")
        val stored = setOf(older, other, newer).map { it.encode() }.toSet()

        stored.diaryOf(subject) shouldBe listOf(newer, older)
    }

    @Test
    fun `edits an entry in place`() {
        val entry = DiaryEntry(subject, id = 1, text = "before")
        val stored = setOf(entry.encode())

        val edited = stored.withDiaryEntry(entry.copy(text = "after"))

        edited.diaryOf(subject) shouldBe listOf(entry.copy(text = "after"))
    }

    @Test
    fun `removes only the chosen entry`() {
        val first = DiaryEntry(subject, id = 1, text = "first")
        val second = DiaryEntry(subject, id = 2, text = "second")
        val stored = setOf(first.encode(), second.encode())

        stored.withoutDiaryEntry(first).diaryOf(subject) shouldBe listOf(second)
    }

    @Test
    fun `skips stored text that is not an entry`() {
        setOf("not json").diaryOf(subject) shouldBe emptyList()
    }

    @Test
    fun `keeps one note per anime and drops a blank one`() {
        val stored = emptySet<String>().withAnimeNote(1, "first").withAnimeNote(2, "other")

        stored.animeNoteOf(1) shouldBe "first"

        val replaced = stored.withAnimeNote(1, "second")
        replaced.animeNoteOf(1) shouldBe "second"
        replaced.size shouldBe 2

        replaced.withAnimeNote(1, "  ").animeNoteOf(1) shouldBe ""
        replaced.withAnimeNote(1, "  ").animeNoteOf(2) shouldBe "other"
    }
}
