package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class StreamingSiteTest {

    @Test
    fun `an address with the placeholder is the site's own search`() {
        val site = StreamingSite("Example", "https://example.com/search?q={title}")

        site.searchFor("Solo Leveling") shouldBe "https://example.com/search?q=Solo+Leveling"
    }

    @Test
    fun `any other address searches the web within that site`() {
        val site = StreamingSite("Crunchyroll", "https://www.crunchyroll.com")

        site.searchFor("Solo Leveling") shouldBe "https://www.google.com/search?q=site%3Acrunchyroll.com+Solo+Leveling"
    }

    @Test
    fun `the site is taken from the address without its path, port, login or query`() {
        val site = StreamingSite("Example", "https://me@anime.example.com:8080/browse/?page=2#top")

        site.searchFor("Berserk") shouldBe "https://www.google.com/search?q=site%3Aanime.example.com+Berserk"
    }

    @Test
    fun `only web addresses with a site are valid`() {
        StreamingSite.isValidAddress("https://www.crunchyroll.com") shouldBe true
        StreamingSite.isValidAddress("https://example.com/search?q={title}") shouldBe true
        StreamingSite.isValidAddress("https://") shouldBe false
        StreamingSite.isValidAddress("crunchyroll.com") shouldBe false
        StreamingSite.isValidAddress("https://example.com/a b") shouldBe false
    }
}
