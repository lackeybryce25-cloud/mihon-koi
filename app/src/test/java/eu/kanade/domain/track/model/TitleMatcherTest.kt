package eu.kanade.domain.track.model

import io.kotest.matchers.doubles.shouldBeGreaterThanOrEqual
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class TitleMatcherTest {

    @Test
    fun `identical titles match fully, ignoring case and punctuation`() {
        TitleMatcher.score(listOf("Solo Leveling"), "solo-leveling!") shouldBe 1.0
    }

    @Test
    fun `the best of the known names counts`() {
        val names = listOf("Ore dake Level Up na Ken", "Solo Leveling")
        TitleMatcher.score(names, "Solo Leveling") shouldBe 1.0
    }

    @Test
    fun `a title with an added suffix is still worth suggesting`() {
        TitleMatcher.score(listOf("Chainsaw Man"), "Chainsaw Man (Official)") shouldBeGreaterThanOrEqual
            TitleMatcher.POSSIBLE
    }

    @Test
    fun `unrelated titles fall below the suggestion threshold`() {
        TitleMatcher.score(listOf("One Piece"), "Berserk") shouldBeLessThan TitleMatcher.POSSIBLE
    }

    @Test
    fun `empty names never match`() {
        TitleMatcher.score(emptyList(), "Berserk") shouldBe 0.0
        TitleMatcher.score(listOf("!!!"), "Berserk") shouldBe 0.0
    }
}
