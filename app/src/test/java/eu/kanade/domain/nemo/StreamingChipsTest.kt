package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class StreamingChipsTest {

    private val site = "https://example.com/"
    private val savedLink = SavedStreamingLink(1, "Example", "https://www.example.com/watch/123")

    @Test
    fun `the main web address ignores www, case, paths and ports`() {
        hostOf("https://www.Example.com/watch/1?x=2") shouldBe "example.com"
        hostOf("http://example.com:8080") shouldBe "example.com"
        hostOf("https://example.com") shouldBe "example.com"
    }

    private fun isHidden(
        address: String,
        savedLinks: List<SavedStreamingLink> = emptyList(),
        choices: List<ChipChoice> = emptyList(),
        isSiteWide: Boolean = true,
    ): Boolean = isChipHidden(1, address, isSiteWide, savedLinks, choices)

    @Test
    fun `a site chip is hidden once the anime has a saved link on that site`() {
        isHidden(site, savedLinks = listOf(savedLink)) shouldBe true
    }

    @Test
    fun `a saved link on another site or for another anime hides nothing`() {
        val other = SavedStreamingLink(1, "Other", "https://other.example.net/watch/1")
        val another = SavedStreamingLink(2, "Example", "https://example.com/watch/1")

        isHidden(site, savedLinks = listOf(other)) shouldBe false
        isHidden(site, savedLinks = listOf(another)) shouldBe false
    }

    @Test
    fun `chips that are not site wide are never hidden by a saved link`() {
        isHidden(savedLink.address, savedLinks = listOf(savedLink), isSiteWide = false) shouldBe false
    }

    @Test
    fun `a choice wins over hiding by site`() {
        val shown = ChipChoice(1, site, hidden = false)
        val hidden = ChipChoice(1, "https://other.example.net/", hidden = true)

        isHidden(site, savedLinks = listOf(savedLink), choices = listOf(shown)) shouldBe false
        isHidden(hidden.address, choices = listOf(hidden)) shouldBe true
    }

    @Test
    fun `a choice only counts for its own anime`() {
        isHidden(site, choices = listOf(ChipChoice(2, site, hidden = true))) shouldBe false
    }

    @Test
    fun `choices survive being stored and a new choice replaces the old one`() {
        val hide = ChipChoice(1, site, hidden = true)
        ChipChoice.decode(hide.encode()) shouldBe hide

        val stored = emptySet<String>().withChipChoice(hide).withChipChoice(ChipChoice(1, site, hidden = false))
        stored.mapNotNull(ChipChoice::decode) shouldBe listOf(ChipChoice(1, site, hidden = false))
    }
}
