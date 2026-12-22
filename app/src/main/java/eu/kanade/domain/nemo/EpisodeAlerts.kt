package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlin.time.Instant

/** An episode a show was due to air, kept between checks as `media id|episode|air time in seconds`. */
data class EpisodeSnapshot(val mediaId: Long, val episode: Int, val airsAt: Instant) {

    fun encode(): String = "$mediaId|$episode|${airsAt.epochSeconds}"

    companion object {
        fun decode(stored: String): EpisodeSnapshot? {
            val parts = stored.split('|')
            if (parts.size != PARTS) return null

            val mediaId = parts[0].toLongOrNull() ?: return null
            val episode = parts[1].toIntOrNull() ?: return null
            val seconds = parts[2].toLongOrNull() ?: return null
            return EpisodeSnapshot(mediaId, episode, Instant.fromEpochSeconds(seconds))
        }

        private const val PARTS = 3
    }
}

data class AiredEpisode(val mediaId: Long, val title: String, val episode: Int)

/** What a check found, and what to remember for the next one. */
data class EpisodeCheck(val aired: List<AiredEpisode>, val snapshot: Set<String>)

/**
 * Compares the episodes the last check expected with the shows being watched now. An episode that was due by [now]
 * is reported once, unless the show's progress already reached it, and the next check starts from the episodes
 * still to come.
 */
fun checkEpisodes(previous: Set<String>, entries: List<AnilistAnimeEntry>, now: Instant): EpisodeCheck {
    val watching = entries.filter { it.status == Anilist.READING }
    val watchingById = watching.associateBy { it.mediaId }

    val aired = previous
        .mapNotNull(EpisodeSnapshot::decode)
        .filter { it.airsAt <= now }
        .sortedBy { it.airsAt }
        .mapNotNull { expected ->
            val entry = watchingById[expected.mediaId] ?: return@mapNotNull null
            if (entry.progress >= expected.episode) return@mapNotNull null
            // An episode still to come was put off after the last check
            val stillToCome = entry.nextEpisode?.takeIf { it.airsAt > now }
            if (stillToCome != null && stillToCome.number <= expected.episode) return@mapNotNull null
            AiredEpisode(entry.mediaId, entry.title, expected.episode)
        }

    val upcoming = watching
        .mapNotNull { entry -> entry.nextEpisode?.let { EpisodeSnapshot(entry.mediaId, it.number, it.airsAt) } }
        .filter { it.airsAt > now }
        .map { it.encode() }
        .toSet()

    return EpisodeCheck(aired, upcoming)
}
