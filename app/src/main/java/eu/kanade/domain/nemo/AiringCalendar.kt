package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class AiringShow(val entry: AnilistAnimeEntry, val episode: Int, val airsAt: Instant)

data class AiringDay(val date: LocalDate, val shows: List<AiringShow>)

/** The next [days] days starting today, each with the shows being watched that air their next episode on it. */
fun airingWeek(
    entries: List<AnilistAnimeEntry>,
    today: LocalDate,
    zone: TimeZone,
    days: Int = AIRING_WEEK_DAYS,
): List<AiringDay> {
    val airing = entries
        .filter { it.status == Anilist.READING }
        .mapNotNull { entry -> entry.nextEpisode?.let { AiringShow(entry, it.number, it.airsAt) } }
        .sortedBy { it.airsAt }
    val showsByDate = airing.groupBy { it.airsAt.toLocalDateTime(zone).date }

    return (0 until days).map { offset ->
        val date = today.plus(offset, DateTimeUnit.DAY)
        AiringDay(date, showsByDate[date].orEmpty())
    }
}

const val AIRING_WEEK_DAYS = 7
