package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant

/** A show being watched and when its next episode airs, as the home screen widget lists it. */
@Serializable
data class AiringSoon(val title: String, val episode: Int, val airsAtSeconds: Long)

/** The shows being watched that air next, soonest first. */
fun List<AnilistAnimeEntry>.toAiringSoon(limit: Int = AIRING_SOON_LIMIT): List<AiringSoon> {
    return filter { it.status == Anilist.READING }
        .mapNotNull { entry ->
            val next = entry.nextEpisode ?: return@mapNotNull null
            AiringSoon(entry.title, next.number, next.airsAt.epochSeconds)
        }
        .sortedBy { it.airsAtSeconds }
        .take(limit)
}

fun List<AiringSoon>.encode(json: Json): String = json.encodeToString(this)

/** An empty list for anything that does not read back, so a bad value never breaks the widget. */
fun decodeAiringSoon(json: Json, value: String): List<AiringSoon> {
    if (value.isEmpty()) return emptyList()
    return runCatching { json.decodeFromString<List<AiringSoon>>(value) }.getOrDefault(emptyList())
}

/** What is still to come at [now], since the saved list can be hours old. */
fun List<AiringSoon>.upcoming(now: Instant): List<AiringSoon> = filter { it.airsAtSeconds > now.epochSeconds }

const val AIRING_SOON_LIMIT = 3
