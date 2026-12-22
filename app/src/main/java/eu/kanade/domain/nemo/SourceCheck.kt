package eu.kanade.domain.nemo

import eu.kanade.domain.track.model.TitleMatcher
import eu.kanade.tachiyomi.source.model.SManga
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

/** What came of looking for a title on one source. */
sealed interface SourceCheck {
    data object Searching : SourceCheck

    /** [manga] is the closest title there. When it isn't [certain] it may be another title with a similar name. */
    data class Found(val manga: SManga, val score: Double) : SourceCheck {
        val certain: Boolean get() = score >= TitleMatcher.CONFIDENT
    }

    data object NotFound : SourceCheck
    data object TimedOut : SourceCheck
    data object Failed : SourceCheck
}

data class CheckedSource(val sourceId: Long, val name: String, val check: SourceCheck)

/** The [sources] looked through for the AniList entry [mediaId], in the order they are searched. */
data class SourceChecks(val mediaId: Long, val sources: List<CheckedSource>) {

    val finished: Int get() = sources.count { it.check != SourceCheck.Searching }

    /** The sources that have it, the closest title first. */
    val found: List<CheckedSource>
        get() = sources.filter { it.check is SourceCheck.Found }
            .sortedByDescending { (it.check as SourceCheck.Found).score }

    val unanswered: List<CheckedSource>
        get() = sources.filter { it.check == SourceCheck.TimedOut || it.check == SourceCheck.Failed }

    fun with(sourceId: Long, check: SourceCheck): SourceChecks {
        return copy(sources = sources.map { if (it.sourceId == sourceId) it.copy(check = check) else it })
    }
}

/**
 * Looks for a title known as [names] with [search], which asks one source. The first two names are searched for, as
 * a source may list it under its English or its original one, and the results are compared with all of them.
 */
suspend fun checkSource(
    names: List<String>,
    timeout: Duration,
    search: suspend (query: String) -> List<SManga>,
): SourceCheck {
    return try {
        withTimeoutOrNull(timeout) {
            var best: SourceCheck.Found? = null
            for (query in names.distinctBy(TitleMatcher::normalize).take(NAMES_SEARCHED)) {
                val closest = search(query)
                    .map { SourceCheck.Found(it, TitleMatcher.score(names, it.title)) }
                    .filter { it.score >= TitleMatcher.POSSIBLE }
                    .maxByOrNull { it.score }
                if (closest != null && closest.score > (best?.score ?: 0.0)) best = closest
                if (best?.certain == true) break
            }
            best ?: SourceCheck.NotFound
        } ?: SourceCheck.TimedOut
    } catch (e: Throwable) {
        // A source can also stop itself with a cancellation, which isn't the user leaving
        currentCoroutineContext().ensureActive()
        SourceCheck.Failed
    }
}

private const val NAMES_SEARCHED = 2
