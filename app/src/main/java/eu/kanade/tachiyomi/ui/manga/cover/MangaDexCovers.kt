package eu.kanade.tachiyomi.ui.manga.cover

import eu.kanade.domain.track.model.TitleMatcher
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Headers

/** A cover from MangaDex, which lists every volume's cover in several languages. */
data class MangaDexCover(
    val volume: String?,
    val language: String,
    val url: String,
    val thumbnailUrl: String,
)

object MangaDexCovers {

    private val json = Json { ignoreUnknownKeys = true }

    /** MangaDex sends requests with a browser user agent to a bot check, so the API gets one that names the app. */
    val HEADERS: Headers = Headers.headersOf("User-Agent", "MihonKoi cover finder")

    /** Languages offered, in the order they are shown. */
    val LANGUAGES = listOf("en", "ja")

    fun searchUrl(title: String): String {
        val encodedTitle = java.net.URLEncoder.encode(title, "UTF-8")
        return "$API/manga?title=$encodedTitle&limit=$SEARCH_LIMIT&order[relevance]=desc"
    }

    fun coversUrl(mangaId: String): String {
        val languages = LANGUAGES.joinToString("&") { "locales[]=$it" }
        return "$API/cover?manga[]=$mangaId&limit=$COVER_LIMIT&order[volume]=asc&$languages"
    }

    /** The id of the search result whose titles best match [title], if any is close enough. */
    fun bestMatch(searchJson: String, title: String): String? {
        val results = json.decodeFromString<SearchResponse>(searchJson).data
        return results
            .map { result ->
                val titles = result.attributes.title.values + result.attributes.altTitles.flatMap { it.values }
                result.id to (titles.maxOfOrNull { TitleMatcher.score(listOf(title), it) } ?: 0.0)
            }
            .filter { (_, score) -> score >= TitleMatcher.POSSIBLE }
            .maxByOrNull { (_, score) -> score }
            ?.first
    }

    fun parseCovers(coversJson: String, mangaId: String): List<MangaDexCover> {
        return json.decodeFromString<CoverResponse>(coversJson).data
            .mapNotNull { cover ->
                val locale = cover.attributes.locale
                val language = LANGUAGES.firstOrNull { locale.startsWith(it) } ?: return@mapNotNull null
                val url = "$UPLOADS/$mangaId/${cover.attributes.fileName}"
                MangaDexCover(
                    volume = cover.attributes.volume?.takeIf { it.isNotBlank() },
                    language = language,
                    url = url,
                    thumbnailUrl = "$url.$THUMBNAIL_WIDTH.jpg",
                )
            }
            .sortedWith(
                compareBy<MangaDexCover> { LANGUAGES.indexOf(it.language) }
                    .thenBy { it.volume?.toDoubleOrNull() ?: Double.MAX_VALUE },
            )
    }

    @Serializable
    private data class SearchResponse(val data: List<Result> = emptyList()) {
        @Serializable
        data class Result(val id: String, val attributes: Attributes) {
            @Serializable
            data class Attributes(
                val title: Map<String, String> = emptyMap(),
                val altTitles: List<Map<String, String>> = emptyList(),
            )
        }
    }

    @Serializable
    private data class CoverResponse(val data: List<Cover> = emptyList()) {
        @Serializable
        data class Cover(val attributes: Attributes) {
            @Serializable
            data class Attributes(
                val fileName: String,
                val volume: String? = null,
                val locale: String = "",
            )
        }
    }

    private const val API = "https://api.mangadex.org"
    private const val UPLOADS = "https://uploads.mangadex.org/covers"
    private const val SEARCH_LIMIT = 5
    private const val COVER_LIMIT = 100
    private const val THUMBNAIL_WIDTH = 256
}
