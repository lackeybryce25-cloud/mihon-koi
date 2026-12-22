package eu.kanade.tachiyomi.ui.reader.loader

import eu.kanade.domain.chapter.model.copyFromSChapter
import eu.kanade.domain.nemo.matchingChapter
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.ui.reader.model.ReaderChapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import mihon.data.cache.ChapterCache
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.chapter.service.ChapterRecognition
import tachiyomi.domain.manga.model.FallbackSource

/**
 * Loads a manga's chapters from its [fallbackSource], for when its own source fails. Progress stays on the manga's
 * own chapters, only the pages come from [source].
 */
class FallbackPageLoaders(
    private val fallbackSource: FallbackSource,
    val source: HttpSource,
    private val chapterCache: ChapterCache,
    private val appScope: CoroutineScope,
    private val canLoadAhead: () -> Boolean,
) {

    private val chaptersLock = Mutex()
    private var chapters: List<Chapter>? = null

    /** A loader for [chapter]'s pages on [source], or null when [source] has no such chapter. */
    suspend fun pageLoaderFor(chapter: ReaderChapter, isBeingRead: () -> Boolean): PageLoader? {
        val match = matchingChapter(chapter.chapter, chapters()) ?: return null
        return HttpPageLoader(
            chapter = chapter,
            source = source,
            chapterCache = chapterCache,
            appScope = appScope,
            canLoadAhead = canLoadAhead,
            sourceChapter = match,
            isBeingRead = isBeingRead,
        )
    }

    // Fetched once and kept while the reader is open, as it moves between chapters
    private suspend fun chapters(): List<Chapter> = chaptersLock.withLock {
        chapters ?: fetchChapters().also { chapters = it }
    }

    private suspend fun fetchChapters(): List<Chapter> {
        val fallbackManga = SManga.create().apply {
            url = fallbackSource.url
            title = fallbackSource.title
        }
        val update = source.getMangaUpdate(
            manga = fallbackManga,
            chapters = emptyList(),
            fetchDetails = true,
            fetchChapters = true,
        )
        // Page lists are cached by manga id and chapter url. Sites built alike share urls, so with the manga's own id
        // this source's pages could be shown as the own source's once that is back
        val fetched = update.chapters()
            .map { Chapter.create().copyFromSChapter(it).copy(mangaId = fallbackSource.sourceId) }
        // Numbered as when syncing, so they compare with the manga's own chapters
        val numberings = ChapterRecognition.parseChapterNumbers(fallbackSource.title, fetched)
        return fetched.zip(numberings) { chapter, numbering ->
            chapter.copy(number = chapter.number?.let { numbering.chapter })
        }
    }
}
