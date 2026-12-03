// Adapted from https://github.com/null2264/yokai
// Copyright Javier Tomás, null2264 and the Yokai contributors, Apache License 2.0

package eu.kanade.domain.nemo

import java.util.Locale

/** Tells whether a title is made to be read as a long strip, like webtoons and most manhwa. */
object LongStripDetector {

    private const val MIN_STRIP_PAGES = 2

    /** Judges by the title's tags and its source's name, as many sources only carry long strips. */
    fun isLongStrip(genres: List<String>?, sourceName: String): Boolean {
        val tags = genres.orEmpty().map { it.trim().lowercase(Locale.US) }
        if (tags.any { isManhwaTag(it) || it.contains("webtoon") }) return true

        return isLongStripSource(sourceName) && tags.none { isManhuaTag(it) || isComicTag(it) }
    }

    /** A page at least three times as tall as it is wide is a slice of a long strip, not a book page. */
    fun isStripShaped(width: Int, height: Int): Boolean {
        return width > 0 && height >= width * 3
    }

    /**
     * Judges a chapter from the shapes of its first pages. One tall page, like a bonus or credits page in a book
     * manga, is not enough: most of the pages measured must be strip slices.
     */
    fun isLongStripChapter(stripShapes: List<Boolean>): Boolean {
        val stripPages = stripShapes.count { it }
        return stripPages >= MIN_STRIP_PAGES && stripPages * 2 > stripShapes.size
    }

    private fun isManhwaTag(tag: String): Boolean {
        return tag in listOf("long strip", "manhwa", "манхва", "kr") || tag.startsWith("korean")
    }

    private fun isManhuaTag(tag: String): Boolean {
        return tag in listOf("manhua", "маньхуа", "cn", "hk", "zh-hans", "zh-hant") || tag.startsWith("chinese")
    }

    private fun isComicTag(tag: String): Boolean {
        return tag in listOf("comic", "комикс", "en", "gb")
    }

    private fun isLongStripSource(sourceName: String): Boolean {
        return listOf("webtoon", "manhwa", "toonily").any { sourceName.contains(it, ignoreCase = true) }
    }
}
