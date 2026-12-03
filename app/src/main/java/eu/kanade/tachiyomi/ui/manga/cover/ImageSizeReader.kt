package eu.kanade.tachiyomi.ui.manga.cover

data class ImageSize(val width: Int, val height: Int) {
    override fun toString() = "$width x $height"
}

/** Reads the pixel size of a PNG, JPEG, GIF or WebP from the first bytes of the file, without decoding it. */
object ImageSizeReader {

    fun read(head: ByteArray): ImageSize? {
        return when {
            head.startsWith(PNG_SIGNATURE) -> readPng(head)
            head.startsWith(JPEG_SIGNATURE) -> readJpeg(head)
            head.startsWith(GIF_SIGNATURE) -> readGif(head)
            head.startsWith(RIFF_SIGNATURE) && head.matchesAt(8, WEBP_SIGNATURE) -> readWebp(head)
            else -> null
        }
    }

    private fun readPng(head: ByteArray): ImageSize? {
        if (head.size < 24) return null
        return ImageSize(width = head.int32At(16), height = head.int32At(20))
    }

    private fun readGif(head: ByteArray): ImageSize? {
        if (head.size < 10) return null
        return ImageSize(width = head.int16LeAt(6), height = head.int16LeAt(8))
    }

    private fun readJpeg(head: ByteArray): ImageSize? {
        var position = 2
        while (position + 9 < head.size) {
            if (head.byteAt(position) != 0xFF) {
                position++
                continue
            }
            val marker = head.byteAt(position + 1)
            when {
                marker == 0xFF -> position++
                marker == 0x01 || marker in 0xD0..0xD9 -> position += 2
                marker in JPEG_FRAME_MARKERS -> {
                    return ImageSize(width = head.int16At(position + 7), height = head.int16At(position + 5))
                }
                else -> position += 2 + head.int16At(position + 2)
            }
        }
        return null
    }

    private fun readWebp(head: ByteArray): ImageSize? {
        return when {
            head.size >= 30 && head.matchesAt(12, "VP8 ".toByteArray()) -> ImageSize(
                width = head.int16LeAt(26) and 0x3FFF,
                height = head.int16LeAt(28) and 0x3FFF,
            )
            head.size >= 25 && head.matchesAt(12, "VP8L".toByteArray()) -> {
                val bits = head.int32LeAt(21)
                ImageSize(width = (bits and 0x3FFF) + 1, height = ((bits ushr 14) and 0x3FFF) + 1)
            }
            head.size >= 30 && head.matchesAt(12, "VP8X".toByteArray()) -> ImageSize(
                width = head.int24LeAt(24) + 1,
                height = head.int24LeAt(27) + 1,
            )
            else -> null
        }
    }

    private fun ByteArray.byteAt(index: Int) = this[index].toInt() and 0xFF

    private fun ByteArray.int16At(index: Int) = (byteAt(index) shl 8) or byteAt(index + 1)

    private fun ByteArray.int16LeAt(index: Int) = byteAt(index) or (byteAt(index + 1) shl 8)

    private fun ByteArray.int24LeAt(index: Int) = int16LeAt(index) or (byteAt(index + 2) shl 16)

    private fun ByteArray.int32At(index: Int) = (int16At(index) shl 16) or int16At(index + 2)

    private fun ByteArray.int32LeAt(index: Int) = int16LeAt(index) or (int16LeAt(index + 2) shl 16)

    private fun ByteArray.matchesAt(index: Int, expected: ByteArray): Boolean {
        if (size < index + expected.size) return false
        return expected.indices.all { this[index + it] == expected[it] }
    }

    private fun ByteArray.startsWith(expected: ByteArray) = matchesAt(0, expected)

    private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)
    private val JPEG_SIGNATURE = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())
    private val GIF_SIGNATURE = "GIF8".toByteArray()
    private val RIFF_SIGNATURE = "RIFF".toByteArray()
    private val WEBP_SIGNATURE = "WEBP".toByteArray()

    /** Start-of-frame markers, which hold the size; 0xC4, 0xC8 and 0xCC share the range but are not frames. */
    private val JPEG_FRAME_MARKERS = (0xC0..0xCF) - setOf(0xC4, 0xC8, 0xCC)
}
