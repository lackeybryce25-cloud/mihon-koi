package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Test

class CoverPaletteTest {

    private val red = 0xFFE02020.toInt()
    private val blue = 0xFF2040E0.toInt()
    private val gray = 0xFF808080.toInt()

    @Test
    fun `uses the strongest color for the body and the next for the stripes`() {
        val pixels = IntArray(70) { red } + IntArray(30) { blue }

        val palette = coverPalette(pixels)!!

        palette.body shouldBe red
        palette.stripes shouldBe blue
    }

    @Test
    fun `lightens the body when there is only one color`() {
        val palette = coverPalette(IntArray(100) { red })!!

        palette.body shouldBe red
        palette.stripes shouldNotBe red
    }

    @Test
    fun `gives nothing for a black and white cover`() {
        coverPalette(IntArray(100) { gray }) shouldBe null
        coverPalette(IntArray(0)) shouldBe null
    }
}
