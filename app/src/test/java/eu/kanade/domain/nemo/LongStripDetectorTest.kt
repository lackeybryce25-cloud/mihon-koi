package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class LongStripDetectorTest {

    @Test
    fun `long strip tags are found whatever their case`() {
        LongStripDetector.isLongStrip(listOf("Action", " Long Strip "), "MangaDex") shouldBe true
        LongStripDetector.isLongStrip(listOf("Manhwa"), "MangaDex") shouldBe true
        LongStripDetector.isLongStrip(listOf("Webtoons"), "MangaDex") shouldBe true
    }

    @Test
    fun `manga tags from a general source stay paged`() {
        LongStripDetector.isLongStrip(listOf("Action", "Shounen"), "MangaDex") shouldBe false
        LongStripDetector.isLongStrip(null, "MangaDex") shouldBe false
    }

    @Test
    fun `a long strip source counts unless the title is tagged as something else`() {
        LongStripDetector.isLongStrip(listOf("Romance"), "Webtoons.com") shouldBe true
        LongStripDetector.isLongStrip(listOf("Manhua"), "Toonily") shouldBe false
        LongStripDetector.isLongStrip(listOf("Comic"), "Webtoons.com") shouldBe false
    }

    @Test
    fun `only pages far taller than wide are strip slices`() {
        LongStripDetector.isStripShaped(800, 12000) shouldBe true
        LongStripDetector.isStripShaped(800, 1200) shouldBe false
        LongStripDetector.isStripShaped(0, 1200) shouldBe false
    }
}
