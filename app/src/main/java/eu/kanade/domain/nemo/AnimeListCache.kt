package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant

/**
 * The anime list as last read from AniList, kept on the device to show when AniList cannot be reached.
 *
 * [userId] says whose list it is, so it is never shown to a different account.
 */
@Serializable
data class AnimeListSnapshot(
    val userId: String,
    val savedAtMillis: Long,
    val entries: List<SavedAnimeEntry>,
)

@Serializable
data class SavedAnimeEntry(
    val libraryId: Long,
    val mediaId: Long,
    val title: String,
    val status: Long,
    val progress: Int,
    val score: Int,
    val startedAt: String?,
    val completedAt: String?,
    val episodes: Int?,
    val description: String?,
    val genres: List<String>,
    val coverUrl: String?,
    val nextEpisodeNumber: Int?,
    val nextEpisodeAirsAtSeconds: Long?,
    val streamingLinks: List<SavedStreamingSite>,
)

@Serializable
data class SavedStreamingSite(val site: String, val url: String)

private val animeListJson = Json { ignoreUnknownKeys = true }

fun List<AnilistAnimeEntry>.toSnapshot(userId: String, savedAtMillis: Long): AnimeListSnapshot {
    return AnimeListSnapshot(userId, savedAtMillis, map { it.toSaved() })
}

fun AnimeListSnapshot.toEntries(): List<AnilistAnimeEntry> = entries.map { it.toEntry() }

fun AnimeListSnapshot.encode(): String = animeListJson.encodeToString(this)

/** Null for anything that does not read back, so a damaged file is treated as no saved list. */
fun decodeAnimeListSnapshot(stored: String): AnimeListSnapshot? {
    return runCatching { animeListJson.decodeFromString<AnimeListSnapshot>(stored) }.getOrNull()
}

private fun AnilistAnimeEntry.toSaved(): SavedAnimeEntry {
    return SavedAnimeEntry(
        libraryId = libraryId,
        mediaId = mediaId,
        title = title,
        status = status,
        progress = progress,
        score = score,
        startedAt = startedAt?.toString(),
        completedAt = completedAt?.toString(),
        episodes = episodes,
        description = description,
        genres = genres,
        coverUrl = coverUrl,
        nextEpisodeNumber = nextEpisode?.number,
        nextEpisodeAirsAtSeconds = nextEpisode?.airsAt?.epochSeconds,
        streamingLinks = streamingLinks.map { SavedStreamingSite(it.site, it.url) },
    )
}

private fun SavedAnimeEntry.toEntry(): AnilistAnimeEntry {
    val airsAtSeconds = nextEpisodeAirsAtSeconds
    val nextEpisode = if (nextEpisodeNumber != null && airsAtSeconds != null) {
        AnilistAnimeEntry.NextEpisode(nextEpisodeNumber, Instant.fromEpochSeconds(airsAtSeconds))
    } else {
        null
    }
    return AnilistAnimeEntry(
        libraryId = libraryId,
        mediaId = mediaId,
        title = title,
        status = status,
        progress = progress,
        score = score,
        startedAt = startedAt?.let { LocalDate.parse(it) },
        completedAt = completedAt?.let { LocalDate.parse(it) },
        episodes = episodes,
        description = description,
        genres = genres,
        coverUrl = coverUrl,
        nextEpisode = nextEpisode,
        streamingLinks = streamingLinks.map { AnilistAnimeEntry.StreamingLink(it.site, it.url) },
    )
}
