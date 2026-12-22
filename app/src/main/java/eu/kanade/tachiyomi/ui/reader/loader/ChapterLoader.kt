package eu.kanade.tachiyomi.ui.reader.loader

import android.content.Context
import eu.kanade.domain.chapter.model.toSChapter
import eu.kanade.tachiyomi.data.download.DownloadManager
import eu.kanade.tachiyomi.data.download.DownloadProvider
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.ui.reader.model.ReaderChapter
import eu.kanade.tachiyomi.ui.reader.model.ReaderPage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import mihon.core.archive.archiveReader
import mihon.core.archive.epubReader
import mihon.data.cache.ChapterCache
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.source.model.StubSource
import tachiyomi.i18n.MR
import tachiyomi.source.local.LocalSource
import tachiyomi.source.local.io.Format

/**
 * Loader used to retrieve the [PageLoader] for a given chapter.
 */
class ChapterLoader(
    private val context: Context,
    private val downloadManager: DownloadManager,
    private val downloadProvider: DownloadProvider,
    private val chapterCache: ChapterCache,
    private val appScope: CoroutineScope,
    private val canLoadAhead: () -> Boolean,
    private val isBeingRead: (ReaderChapter) -> Boolean,
    private val manga: Manga,
    private val source: Source,
    private val fallbackPageLoaders: FallbackPageLoaders?,
    private val onReadFromFallback: () -> Unit,
) {

    /**
     * Assigns the chapter's page loader and loads the its pages. Returns immediately if the chapter
     * is already loaded.
     */
    suspend fun loadChapter(chapter: ReaderChapter) {
        if (chapterIsReady(chapter)) {
            return
        }

        chapter.state = ReaderChapter.State.Loading
        withContext(Dispatchers.IO) {
            logcat { "Loading pages for ${chapter.chapter.name}" }
            try {
                // If the chapter is partially read, set the starting page to the last the user read
                // otherwise use the requested page. Before getPages, which starts loading from it.
                if (!chapter.chapter.read) {
                    chapter.requestedPage = chapter.chapter.lastPageRead
                }

                var ownLoader: PageLoader? = null
                val pages = try {
                    ownLoader = getPageLoader(chapter)
                    loadPages(chapter, ownLoader)
                } catch (e: Throwable) {
                    // A broken download is reported, as the source it came from may be fine
                    if (e is CancellationException || ownLoader?.isLocal == true) throw e
                    ownLoader?.recycle()
                    loadPagesFromFallback(chapter) ?: throw e
                }

                chapter.state = ReaderChapter.State.Loaded(pages)
            } catch (e: Throwable) {
                chapter.state = ReaderChapter.State.Error(e)
                throw e
            }
        }
    }

    private suspend fun loadPages(chapter: ReaderChapter, loader: PageLoader): List<ReaderPage> {
        chapter.pageLoader = loader
        val pages = loader.getPages()
            .onEach { it.chapter = chapter }

        if (pages.isEmpty()) {
            throw Exception(context.stringResource(MR.strings.page_list_empty_error))
        }
        return pages
    }

    /**
     * Loads [chapter] from the backup source after the manga's own source failed. Null when there's no backup
     * source, it doesn't have the chapter or it fails too, so the reader shows the own source's error.
     */
    private suspend fun loadPagesFromFallback(chapter: ReaderChapter): List<ReaderPage>? {
        if (fallbackPageLoaders == null) return null
        return try {
            val loader = fallbackPageLoaders.pageLoaderFor(chapter) { isBeingRead(chapter) } ?: return null
            loadPages(chapter, loader).also { onReadFromFallback() }
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            logcat(LogPriority.WARN, e) { "Backup source ${fallbackPageLoaders.source.name} failed too" }
            null
        }
    }

    /**
     * Checks [chapter] to be loaded based on present pages and loader in addition to state.
     */
    private fun chapterIsReady(chapter: ReaderChapter): Boolean {
        return chapter.state is ReaderChapter.State.Loaded && chapter.pageLoader != null
    }

    /**
     * Returns the page loader to use for this [chapter].
     */
    private suspend fun getPageLoader(chapter: ReaderChapter): PageLoader {
        val dbChapter = chapter.chapter
        val isDownloaded = downloadManager.isChapterDownloadedOnDisk(
            dbChapter.name,
            dbChapter.scanlator,
            dbChapter.url,
            manga.title,
            source,
        )
        return when {
            isDownloaded -> DownloadPageLoader(
                context,
                chapter,
                manga,
                source,
                downloadManager,
                downloadProvider,
            )
            source is LocalSource -> source.getFormat(chapter.chapter.toSChapter()).let { format ->
                when (format) {
                    is Format.Directory -> DirectoryPageLoader(format.file)
                    is Format.Archive -> ArchivePageLoader(format.file.archiveReader(context))
                    is Format.Epub -> EpubPageLoader(format.file.epubReader(context))
                }
            }
            source is HttpSource -> HttpPageLoader(chapter, source, chapterCache, appScope, canLoadAhead) {
                isBeingRead(chapter)
            }
            source is StubSource -> error(context.stringResource(MR.strings.source_not_installed, source.toString()))
            else -> error(context.stringResource(MR.strings.loader_not_implemented_error))
        }
    }
}
