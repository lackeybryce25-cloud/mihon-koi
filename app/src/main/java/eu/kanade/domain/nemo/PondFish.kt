package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlinx.datetime.toJavaLocalDate
import tachiyomi.domain.library.model.LibraryManga
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** A title as a fish in a pond. */
data class PondFish(
    val titleId: Long,
    val title: String,
    /** How far through the title, from 0 to 1, which sets the size of its fish. */
    val progress: Float,
    /** Whether chapters came out since the title was last read, which makes its fish glow. */
    val hasNewChapters: Boolean,
    /** Whether every chapter is read, which gives its fish gold fins. */
    val caughtUp: Boolean,
    val spec: PondSpec,
    val stage: PondStage,
    val egg: PondEgg,
    /** Whether the title has gone unread for so long that its fish looks neglected, grey and under a rain cloud. */
    val resting: Boolean = false,
)

/** The fish of the living pond and how many titles had no room in it. */
data class PondSchool(val fish: List<PondFish>, val overflow: Int)

/** The titles read most recently first, as many as the pond has room for, each with its look for [moment]. */
fun List<LibraryManga>.toPondSchool(
    moment: PondMoment,
    zone: ZoneId,
    customEggs: List<Pair<String, PondEgg>>,
    limit: Int = LIVING_POND_LIMIT,
): PondSchool {
    val fish = sortedByDescending { it.lastRead?.epochSeconds ?: Long.MIN_VALUE }
        .take(limit)
        .map { it.toPondFish(moment, zone, customEggs) }
    return PondSchool(fish, overflow = (size - fish.size).coerceAtLeast(0))
}

/** The fish of a title in the library, which is the fish it is in every pond. */
fun LibraryManga.toPondFish(moment: PondMoment, zone: ZoneId, customEggs: List<Pair<String, PondEgg>>): PondFish {
    val total = totalChapters
    val newestUpload = latestUpload
    val lastReadAt = lastRead
    val resting = isPondFishResting(lastReadAt?.let { localDate(it.epochSeconds, zone) }, moment.today)
    val egg = pondEggFor(
        title = manga.title,
        genres = manga.genre.orEmpty(),
        readCount = readCount,
        addedOn = manga.favoriteAt?.let { localDate(it.epochSeconds, zone) },
        moment = moment,
        customEggs = customEggs,
    )
    return PondFish(
        titleId = id,
        title = manga.title,
        progress = if (total > 0) (readCount.toFloat() / total).coerceIn(0f, 1f) else UNKNOWN_PROGRESS,
        hasNewChapters = unreadCount > 0 &&
            newestUpload != null &&
            (lastReadAt == null || newestUpload > lastReadAt),
        caughtUp = total > 0 && unreadCount == 0L,
        spec = pondSpecFor(id),
        stage = pondStageFor(readCount, total),
        // A neglected fish sits under a rain cloud in place of its title's accessory until it is read again
        egg = if (resting) egg.copy(accessory = PondAccessory.RAIN_CLOUD) else egg,
        resting = resting,
    )
}

/** Whether a title last read on [lastReadOn] has gone unread for longer than the pond waits before it rests. */
fun isPondFishResting(lastReadOn: LocalDate?, today: LocalDate): Boolean {
    if (lastReadOn == null) return false
    return ChronoUnit.DAYS.between(lastReadOn, today) > REST_AFTER_DAYS
}

private const val REST_AFTER_DAYS = 90L

/**
 * The shows with an episode airing soonest first, then the ones started most recently, as many as the pond has room
 * for. AniList doesn't say when a show was last watched, so that can't order them.
 */
fun List<AnilistAnimeEntry>.toAnimePondSchool(
    moment: PondMoment,
    customEggs: List<Pair<String, PondEgg>>,
    limit: Int = LIVING_POND_LIMIT,
): PondSchool {
    val soonestFirst = compareBy<AnilistAnimeEntry> { it.nextEpisode?.airsAt?.toEpochMilliseconds() ?: Long.MAX_VALUE }
        .thenByDescending { it.startedAt }
        .thenBy { it.libraryId }
    val fish = sortedWith(soonestFirst)
        .take(limit)
        .map { it.toPondFish(moment, customEggs) }
    return PondSchool(fish, overflow = (size - fish.size).coerceAtLeast(0))
}

/** The fish of an anime on the AniList list, which is the fish it is in every pond. */
fun AnilistAnimeEntry.toPondFish(moment: PondMoment, customEggs: List<Pair<String, PondEgg>>): PondFish {
    val total = episodes
    val finished = status == Anilist.COMPLETED
    // The episodes out so far: those before the next to air, or all of them once the show has aired
    val aired = nextEpisode?.let { it.number - 1 } ?: total
    return PondFish(
        titleId = libraryId,
        title = title,
        progress = when {
            total != null && total > 0 -> (progress.toFloat() / total).coerceIn(0f, 1f)
            finished -> 1f
            else -> UNKNOWN_PROGRESS
        },
        hasNewChapters = aired != null && progress < aired,
        caughtUp = finished || (aired != null && aired > 0 && progress >= aired),
        spec = pondSpecFor(libraryId),
        stage = pondStageFor(progress.toLong(), total?.toLong() ?: 0L),
        egg = pondEggFor(
            title = title,
            genres = genres,
            readCount = progress.toLong(),
            addedOn = startedAt?.toJavaLocalDate(),
            moment = moment,
            customEggs = customEggs,
        ),
    )
}

private fun localDate(epochSeconds: Long, zone: ZoneId): LocalDate =
    Instant.ofEpochSecond(epochSeconds).atZone(zone).toLocalDate()

/** Whether a library category gets the living pond rather than the aquarium. */
fun isLivingPondCategory(name: String): Boolean = LivingPondCategories.any { it.equals(name.trim(), ignoreCase = true) }

private val LivingPondCategories = listOf("Reading", "Rereading")

/** Whether an anime with this AniList status gets the living pond rather than the aquarium. */
fun isLivingPondStatus(status: Long): Boolean = status == Anilist.READING || status == Anilist.REREADING

const val LIVING_POND_LIMIT = 15
private const val UNKNOWN_PROGRESS = 0.5f
