package eu.kanade.domain.nemo

import eu.kanade.domain.track.model.TitleMatcher
import tachiyomi.domain.chapter.model.Chapter
import kotlin.math.abs

/**
 * The chapter in [candidates], from another source, that is [chapter]: the first with its number, or with its name
 * when it has no number. Null when there's none, rather than a guess that would show the wrong pages.
 */
fun matchingChapter(chapter: Chapter, candidates: List<Chapter>): Chapter? {
    if (chapter.isRecognizedNumber) {
        return candidates.firstOrNull {
            it.isRecognizedNumber && abs(it.chapterNumber - chapter.chapterNumber) < NUMBER_TOLERANCE
        }
    }
    val name = TitleMatcher.normalize(chapter.name)
    if (name.isEmpty()) return null
    return candidates.firstOrNull { TitleMatcher.normalize(it.name) == name }
}

// Numbers are rounded to 3 decimals when stored
private const val NUMBER_TOLERANCE = 0.0005
