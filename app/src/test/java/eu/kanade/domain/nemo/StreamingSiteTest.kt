package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class StreamingSiteTest {

    @Test
    fun `a site keeps its address as entered`() {
        val site = StreamingSite("Example", "https://example.com/search?q=anything")

        StreamingSite.decode(site.encode()) shouldBe site
    }

    @Test
    fun `only web addresses with a site are valid`() {
        isWebAddress("https://www.crunchyroll.com") shouldBe true
        isWebAddress("https://example.com/series/123") shouldBe true
        isWebAddress("https://") shouldBe false
        isWebAddress("crunchyroll.com") shouldBe false
        isWebAddress("https://example.com/a b") shouldBe false
    }

    @Test
    fun `the address is found in shared text`() {
        findWebAddress("Watch Frieren on Example\nhttps://example.com/series/frieren") shouldBe
            "https://example.com/series/frieren"
        findWebAddress("No link here") shouldBe null
    }

    @Test
    fun `a site is named after its domain`() {
        siteNameOf("https://www.crunchyroll.com/series/frieren") shouldBe "Crunchyroll"
        siteNameOf("https://m.youtube.com/watch?v=1") shouldBe "Youtube"
        siteNameOf("https://localhost:8080/show") shouldBe "Localhost"
    }
}
