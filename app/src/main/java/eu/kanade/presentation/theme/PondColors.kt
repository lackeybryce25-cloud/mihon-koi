package eu.kanade.presentation.theme

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import coil3.asDrawable
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import eu.kanade.domain.nemo.CoverPalette
import eu.kanade.domain.nemo.coverPalette
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.asMangaCover
import java.util.concurrent.ConcurrentHashMap

/** The colors of a cover for its fish, read from a tiny copy of the cover once and then kept. */
internal object PondColors {

    // Null values are covers with too little color, kept so they aren't read again
    private val known = ConcurrentHashMap<String, Result>()

    @Volatile
    private var restored = false

    private data class Result(val palette: CoverPalette?)

    suspend fun of(context: Context, manga: Manga): CoverPalette? {
        return of(context, key = "${manga.id}|${coverVersion(manga)}", cover = manga.asMangaCover())
    }

    /** The palette of an anime's cover, or null when it has none. */
    suspend fun of(context: Context, entry: AnilistAnimeEntry): CoverPalette? {
        val address = entry.coverUrl ?: return null
        // The letter keeps an anime from sharing a key with a manga of the same id
        return of(context, key = "a${entry.libraryId}|${address.hashCode()}", cover = address)
    }

    private suspend fun of(context: Context, key: String, cover: Any): CoverPalette? {
        val preferences = context.appGraph.nemoPreferences
        if (!restored) {
            preferences.pondColors.get().forEach { line -> parse(line)?.let { (kept, result) -> known[kept] = result } }
            restored = true
        }

        known[key]?.let { return it.palette }

        val palette = read(context, cover) ?: return null
        val result = Result(palette.takeIf { it !== NO_COLOR })
        known[key] = result
        preferences.pondColors.set(
            known.entries
                .take(MAX_KEPT)
                .map { (entryKey, entry) -> format(entryKey, entry) }
                .toSet(),
        )
        return result.palette
    }

    /** The cover's palette, [NO_COLOR] for a cover with too little color, or null when it could not be read. */
    private suspend fun read(context: Context, cover: Any): CoverPalette? {
        return try {
            val request = ImageRequest.Builder(context)
                .data(cover)
                .size(SAMPLE_SIZE)
                // Hardware bitmaps can't hand over their pixels
                .allowHardware(false)
                .build()
            // An error result carries the placeholder image, which says nothing about the cover
            val image = (context.imageLoader.execute(request) as? SuccessResult)?.image ?: return null
            withContext(Dispatchers.Default) {
                val bitmap = image.asDrawable(context.resources)
                    .toBitmap(SAMPLE_SIZE, SAMPLE_SIZE, Bitmap.Config.ARGB_8888)
                val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
                bitmap.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE)
                coverPalette(pixels) ?: NO_COLOR
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logcat(LogPriority.WARN, e) { "Could not read the colors of a cover" }
            null
        }
    }

    private fun coverVersion(manga: Manga): Long {
        val modified = manga.coverLastModified?.toEpochMilliseconds() ?: 0L
        return modified xor manga.thumbnailUrl.hashCode().toLong()
    }

    private fun format(key: String, result: Result): String {
        val palette = result.palette ?: return "$key|$NONE"
        return "$key|${palette.body}|${palette.stripes}"
    }

    private fun parse(line: String): Pair<String, Result>? {
        val parts = line.split('|')
        if (parts.size < 3) return null
        val key = "${parts[0]}|${parts[1]}"
        if (parts[2] == NONE) return key to Result(null)
        val body = parts[2].toIntOrNull() ?: return null
        val stripes = parts.getOrNull(3)?.toIntOrNull() ?: return null
        return key to Result(CoverPalette(body, stripes))
    }

    private val NO_COLOR = CoverPalette(0, 0)
    private const val NONE = "none"
    private const val SAMPLE_SIZE = 32
    private const val MAX_KEPT = 400
}

/** The body and stripe colors of [manga]'s cover, or null until they are read or when it has too little color. */
@Composable
internal fun rememberCoverColors(manga: Manga): State<Pair<Color, Color>?> {
    val context = LocalContext.current
    return produceState<Pair<Color, Color>?>(
        initialValue = null,
        manga.id,
        manga.coverLastModified,
        manga.thumbnailUrl,
    ) {
        value = PondColors.of(context, manga)?.let { Color(it.body) to Color(it.stripes) }
    }
}

/** The body and stripe colors of an anime's cover, or null until they are read or when it has too little color. */
@Composable
internal fun rememberCoverColors(entry: AnilistAnimeEntry): State<Pair<Color, Color>?> {
    val context = LocalContext.current
    return produceState<Pair<Color, Color>?>(initialValue = null, entry.libraryId, entry.coverUrl) {
        value = PondColors.of(context, entry)?.let { Color(it.body) to Color(it.stripes) }
    }
}
