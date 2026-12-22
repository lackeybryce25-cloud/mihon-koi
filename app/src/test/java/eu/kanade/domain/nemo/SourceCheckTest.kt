package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.source.model.SManga
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class SourceCheckTest {

    private val names = listOf("Frieren: Beyond Journey's End", "Sousou no Frieren")

    private fun manga(name: String) = SManga.create().apply {
        url = "/$name"
        title = name
    }

    private fun check(search: suspend (String) -> List<SManga>) = runBlocking { checkSource(names, 5.seconds, search) }

    @Test
    fun `an exact title is found for certain after one search`() {
        val queries = mutableListOf<String>()

        val check = check { query ->
            queries.add(query)
            listOf(manga("Something Else"), manga("Frieren - Beyond Journey's End"))
        }

        check.shouldBeInstanceOf<SourceCheck.Found>()
        check.certain shouldBe true
        check.manga.title shouldBe "Frieren - Beyond Journey's End"
        queries shouldBe listOf(names[0])
    }

    @Test
    fun `a title listed under its other name is found`() {
        val check = check { query -> if (query == names[1]) listOf(manga("Sousou no Frieren")) else emptyList() }

        check.shouldBeInstanceOf<SourceCheck.Found>()
        check.certain shouldBe true
    }

    @Test
    fun `a title that only looks alike is not certain`() {
        val check = check { listOf(manga("Sousou no Frieren Anthology")) }

        check.shouldBeInstanceOf<SourceCheck.Found>()
        check.certain shouldBe false
    }

    @Test
    fun `titles that share a word are not a match`() {
        check { listOf(manga("Journey to the West"), manga("The End")) } shouldBe SourceCheck.NotFound
        check { emptyList() } shouldBe SourceCheck.NotFound
    }

    @Test
    fun `a slow source times out and a broken one fails`() {
        runBlocking {
            checkSource(names, 20.milliseconds) {
                delay(5.seconds)
                emptyList()
            }
        } shouldBe SourceCheck.TimedOut
        check { throw IOException("down") } shouldBe SourceCheck.Failed
        check { throw CancellationException("stopped itself") } shouldBe SourceCheck.Failed
    }

    @Test
    fun `the closest titles come first and answers are counted`() {
        val exact = SourceCheck.Found(manga("A"), score = 1.0)
        val alike = SourceCheck.Found(manga("B"), score = 0.7)
        val sources = (1L..5L).map { CheckedSource(it, "Source $it", SourceCheck.Searching) }

        val checks = SourceChecks(mediaId = 9, sources = sources)
            .with(1, alike)
            .with(3, exact)
            .with(4, SourceCheck.TimedOut)
            .with(5, SourceCheck.NotFound)

        checks.finished shouldBe 4
        checks.found.map { it.sourceId } shouldBe listOf(3L, 1L)
        checks.unanswered.map { it.sourceId } shouldBe listOf(4L)
    }
}
