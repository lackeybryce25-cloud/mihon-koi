package eu.kanade.tachiyomi.ui.manga.cover

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class ImageSizeReaderTest {

    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    @Test
    fun `reads a png`() {
        val head = bytes(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13) +
            "IHDR".toByteArray() +
            bytes(0, 0, 0x04, 0xB0, 0, 0, 0x07, 0x08)
        ImageSizeReader.read(head) shouldBe ImageSize(width = 1200, height = 1800)
    }

    @Test
    fun `reads a jpeg after other segments`() {
        val exif = bytes(0xFF, 0xE1, 0x00, 0x06, 1, 2, 3, 4)
        val frame = bytes(0xFF, 0xC0, 0x00, 0x11, 8, 0x07, 0x08, 0x04, 0xB0, 3, 1, 0x22, 0, 2, 0x11, 1, 3, 0x11, 1)
        val head = bytes(0xFF, 0xD8) + exif + frame
        ImageSizeReader.read(head) shouldBe ImageSize(width = 1200, height = 1800)
    }

    @Test
    fun `reads a gif`() {
        val head = "GIF89a".toByteArray() + bytes(0xB0, 0x04, 0x08, 0x07, 0, 0)
        ImageSizeReader.read(head) shouldBe ImageSize(width = 1200, height = 1800)
    }

    @Test
    fun `reads a lossy webp`() {
        val head = "RIFF".toByteArray() + bytes(0, 0, 0, 0) + "WEBPVP8 ".toByteArray() +
            bytes(0, 0, 0, 0, 0, 0, 0, 0x9D, 0x01, 0x2A, 0xB0, 0x04, 0x08, 0x07)
        ImageSizeReader.read(head) shouldBe ImageSize(width = 1200, height = 1800)
    }

    @Test
    fun `reads an extended webp`() {
        val head = "RIFF".toByteArray() + bytes(0, 0, 0, 0) + "WEBPVP8X".toByteArray() +
            bytes(10, 0, 0, 0, 0, 0, 0, 0, 0xAF, 0x04, 0, 0x07, 0x07, 0)
        ImageSizeReader.read(head) shouldBe ImageSize(width = 1200, height = 1800)
    }

    @Test
    fun `reads a lossless webp`() {
        // Width 1200 and height 1800 minus one each, packed into 14 bits apiece
        val packed = (1199) or (1799 shl 14)
        val head = "RIFF".toByteArray() + bytes(0, 0, 0, 0) + "WEBPVP8L".toByteArray() +
            bytes(0, 0, 0, 0, 0x2F) +
            bytes(packed and 0xFF, (packed shr 8) and 0xFF, (packed shr 16) and 0xFF, packed ushr 24, 0)
        ImageSizeReader.read(head) shouldBe ImageSize(width = 1200, height = 1800)
    }

    @Test
    fun `gives nothing for unknown or cut off data`() {
        ImageSizeReader.read(bytes(1, 2, 3)) shouldBe null
        ImageSizeReader.read(bytes(0x89, 0x50, 0x4E, 0x47)) shouldBe null
    }

    @Test
    fun `shows the size as width by height`() {
        ImageSize(1200, 1800).toString() shouldBe "1200 x 1800"
    }
}
