package eu.kanade.domain.nemo

import tachiyomi.domain.library.model.LibraryManga
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** A title being read, as a fish in the living pond. */
data class PondFish(
    val mangaId: Long,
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
        .map { libraryManga ->
            val manga = libraryManga.manga
            val total = libraryManga.totalChapters
            val lastRead = libraryManga.lastRead
            val latestUpload = libraryManga.latestUpload
            PondFish(
                mangaId = libraryManga.id,
                title = manga.title,
                progress = if (total > 0) {
                    (libraryManga.readCount.toFloat() / total).coerceIn(0f, 1f)
                } else {
                    UNKNOWN_PROGRESS
                },
                hasNewChapters = libraryManga.unreadCount > 0 &&
                    latestUpload != null &&
                    (lastRead == null || latestUpload > lastRead),
                caughtUp = total > 0 && libraryManga.unreadCount == 0L,
                spec = pondSpecFor(libraryManga.id),
                stage = pondStageFor(libraryManga.readCount, total),
                egg = pondEggFor(
                    title = manga.title,
                    genres = manga.genre.orEmpty(),
                    readCount = libraryManga.readCount,
                    addedOn = manga.favoriteAt?.let { localDate(it.epochSeconds, zone) },
                    moment = moment,
                    customEggs = customEggs,
                ),
            )
        }
    return PondSchool(fish, overflow = (size - fish.size).coerceAtLeast(0))
}

private fun localDate(epochSeconds: Long, zone: ZoneId): LocalDate =
    Instant.ofEpochSecond(epochSeconds).atZone(zone).toLocalDate()

/** Whether a library category gets the living pond rather than the aquarium. */
fun isLivingPondCategory(name: String): Boolean = LivingPondCategories.any { it.equals(name.trim(), ignoreCase = true) }

private val LivingPondCategories = listOf("Reading", "Rereading")

const val LIVING_POND_LIMIT = 15
private const val UNKNOWN_PROGRESS = 0.5f
