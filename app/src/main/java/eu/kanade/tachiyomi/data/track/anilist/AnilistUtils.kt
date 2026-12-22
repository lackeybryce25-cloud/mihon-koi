package eu.kanade.tachiyomi.data.track.anilist

import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.tachiyomi.data.database.models.Track
import eu.kanade.tachiyomi.data.track.anilist.dto.ALUser
import eu.kanade.tachiyomi.data.track.model.TrackSearch
import eu.kanade.tachiyomi.util.lang.htmlDecode
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import mihon.graphql.anilist.AniListGetAnimeListQuery
import mihon.graphql.anilist.AniListGetCurrentUserQuery
import mihon.graphql.anilist.AniListGetLibMangaQuery
import mihon.graphql.anilist.AniListGetMangaDetailsQuery
import mihon.graphql.anilist.AniListGetYearEntriesQuery
import mihon.graphql.anilist.AniListSearchMangaQuery
import mihon.graphql.anilist.fragment.MangaFragment
import mihon.graphql.anilist.fragment.MangaListEntryFragment
import mihon.graphql.anilist.type.ExternalLinkType
import mihon.graphql.anilist.type.MediaFormat
import mihon.graphql.anilist.type.MediaListStatus
import mihon.graphql.anilist.type.ScoreFormat
import kotlin.time.Instant
import tachiyomi.domain.track.model.Track as DomainTrack

internal fun AniListGetCurrentUserQuery.Viewer.toALUser(): ALUser {
    return ALUser(
        id = id,
        name = name,
        scoreFormat = mediaListOptions?.scoreFormat?.rawValue ?: ScoreFormat.POINT_10_DECIMAL.rawValue,
    )
}

internal fun AniListGetLibMangaQuery.MediaList.toTrack(trackId: Long): Track {
    val mediaList = this
    requireNotNull(mediaList.media) { "Missing Media data from AniList" }

    return mediaList.media.mangaFragment
        .toTrackSearch(trackId)
        .apply {
            library_id = mediaList.id.toLong()
            status = when (mediaList.status) {
                MediaListStatus.CURRENT -> Anilist.READING
                MediaListStatus.COMPLETED -> Anilist.COMPLETED
                MediaListStatus.PAUSED -> Anilist.ON_HOLD
                MediaListStatus.DROPPED -> Anilist.DROPPED
                MediaListStatus.PLANNING -> Anilist.PLAN_TO_READ
                MediaListStatus.REPEATING -> Anilist.REREADING
                else -> throw NotImplementedError("Unknown status: ${mediaList.status?.rawValue}")
            }
            score = mediaList.scoreRaw ?: 0.0
            last_chapter_read = mediaList.progress?.toDouble() ?: 0.0

            started_reading_date = mediaList.startedAt.let {
                if (it == null || it.year == null || it.month == null || it.day == null) {
                    0
                } else {
                    LocalDate(it.year, it.month, it.day)
                        .atStartOfDayIn(TimeZone.currentSystemDefault())
                        .toEpochMilliseconds()
                }
            }

            finished_reading_date = mediaList.completedAt.let {
                if (it == null || it.year == null || it.month == null || it.day == null) {
                    0
                } else {
                    LocalDate(it.year, it.month, it.day)
                        .atStartOfDayIn(TimeZone.currentSystemDefault())
                        .toEpochMilliseconds()
                }
            }

            private = mediaList.private ?: false
        }
}

internal fun MangaListEntryFragment.toListEntry(trackId: Long): AnilistListEntry {
    val entry = this
    val media = requireNotNull(entry.media) { "Missing Media data from AniList" }

    val track = Track.create(trackId).apply {
        remote_id = media.id.toLong()
        library_id = entry.id.toLong()
        title = media.title?.userPreferred ?: "(no title)"
        total_chapters = media.chapters?.toLong() ?: 0
        tracking_url = "https://anilist.co/manga/$remote_id"
        status = when (entry.status) {
            MediaListStatus.CURRENT -> Anilist.READING
            MediaListStatus.COMPLETED -> Anilist.COMPLETED
            MediaListStatus.PAUSED -> Anilist.ON_HOLD
            MediaListStatus.DROPPED -> Anilist.DROPPED
            MediaListStatus.PLANNING -> Anilist.PLAN_TO_READ
            MediaListStatus.REPEATING -> Anilist.REREADING
            else -> throw NotImplementedError("Unknown status: ${entry.status?.rawValue}")
        }
        score = entry.scoreRaw ?: 0.0
        last_chapter_read = entry.progress?.toDouble() ?: 0.0
        private = entry.private ?: false
    }

    val titles = listOfNotNull(
        media.title?.userPreferred,
        media.title?.english,
        media.title?.romaji,
        media.title?.native,
    ) + media.synonyms.orEmpty().filterNotNull()

    return AnilistListEntry(track, titles.distinct(), isNovel = media.format == MediaFormat.NOVEL)
}

internal fun AniListSearchMangaQuery.Medium.toTrackSearch(trackId: Long): TrackSearch {
    return mangaFragment.toTrackSearch(trackId)
}

internal fun AniListGetMangaDetailsQuery.Medium.toTrackSearch(trackId: Long): TrackSearch {
    return mangaFragment.toTrackSearch(trackId)
}

private fun MangaFragment.toTrackSearch(trackId: Long): TrackSearch {
    val alManga = this
    return TrackSearch.create(trackId).apply {
        remote_id = alManga.id.toLong()
        title = alManga.title?.userPreferred ?: "(no title)"
        total_chapters = alManga.chapters?.toLong() ?: 0
        cover_url = alManga.coverImage?.large ?: ""
        summary = alManga.description?.htmlDecode() ?: ""
        score = alManga.averageScore?.toDouble() ?: -1.0
        tracking_url = "https://anilist.co/manga/$remote_id"
        publishing_status = alManga.status?.rawValue ?: ""
        publishing_type = if (alManga.format == null) {
            "Manga"
        } else if (alManga.format.rawValue != "MANGA") {
            alManga.format.rawValue.replace("_", "-")
        } else {
            when (alManga.countryOfOrigin) {
                "KR" -> "Manhwa"
                "CN", "TW" -> "Manhua"
                else -> "Manga"
            }
        }
        start_date = alManga.startDate?.let {
            buildString {
                it.year?.let { year -> append(year) }
                it.month?.let { month -> append("-$month") }
                it.day?.let { day -> append("-$day") }
            }.trim('-')
        } ?: ""

        authors = alManga.staff?.edges
            ?.filter { "Story" in (it?.role ?: "") }
            ?.mapNotNull { it?.node?.name?.userPreferred }
            ?: emptyList()

        artists = alManga.staff?.edges
            ?.filter { "Art" in (it?.role ?: "") }
            ?.mapNotNull { it?.node?.name?.userPreferred }
            ?: emptyList()
    }
}

internal fun AniListGetAnimeListQuery.Entry.toAnimeEntry(): AnilistAnimeEntry {
    val anime = requireNotNull(media) { "Missing Media data from AniList" }

    val links = anime.externalLinks.orEmpty().filterNotNull()
        .filter { it.type == ExternalLinkType.STREAMING && it.isDisabled != true && it.url != null }
        .map { AnilistAnimeEntry.StreamingLink(site = it.site, url = it.url!!) }

    return AnilistAnimeEntry(
        libraryId = id.toLong(),
        mediaId = anime.id.toLong(),
        title = anime.title?.userPreferred ?: anime.title?.romaji ?: anime.title?.english ?: "(no title)",
        status = status.toTrackStatus(),
        progress = progress ?: 0,
        score = score?.toInt() ?: 0,
        startedAt = toLocalDateOrNull(startedAt?.year, startedAt?.month, startedAt?.day),
        completedAt = toLocalDateOrNull(completedAt?.year, completedAt?.month, completedAt?.day),
        episodes = anime.episodes,
        description = anime.description?.htmlDecode()?.trim(),
        genres = anime.genres.orEmpty().filterNotNull(),
        coverUrl = anime.coverImage?.large,
        nextEpisode = anime.nextAiringEpisode?.let {
            AnilistAnimeEntry.NextEpisode(number = it.episode, airsAt = Instant.fromEpochSeconds(it.airingAt.toLong()))
        },
        streamingLinks = links,
    )
}

internal fun AniListGetYearEntriesQuery.Entry.toYearEntry(isAnime: Boolean): AnilistYearEntry {
    return AnilistYearEntry(
        isAnime = isAnime,
        progress = progress ?: 0,
        score = score?.toInt() ?: 0,
        startedAt = toLocalDateOrNull(startedAt?.year, startedAt?.month, startedAt?.day),
        completedAt = toLocalDateOrNull(completedAt?.year, completedAt?.month, completedAt?.day),
        episodes = media?.episodes,
        duration = media?.duration,
        genres = media?.genres.orEmpty().filterNotNull(),
        title = media?.title?.userPreferred.orEmpty(),
        isCompleted = status == MediaListStatus.COMPLETED,
    )
}

/** AniList dates can miss a part, and only complete ones are kept. */
private fun toLocalDateOrNull(year: Int?, month: Int?, day: Int?): LocalDate? {
    if (year == null || month == null || day == null) return null
    return try {
        LocalDate(year, month, day)
    } catch (_: IllegalArgumentException) {
        null
    }
}

internal fun MediaListStatus?.toTrackStatus(): Long = when (this) {
    MediaListStatus.CURRENT -> Anilist.READING
    MediaListStatus.COMPLETED -> Anilist.COMPLETED
    MediaListStatus.PAUSED -> Anilist.ON_HOLD
    MediaListStatus.DROPPED -> Anilist.DROPPED
    MediaListStatus.PLANNING -> Anilist.PLAN_TO_READ
    MediaListStatus.REPEATING -> Anilist.REREADING
    else -> throw NotImplementedError("Unknown status: ${this?.rawValue}")
}

internal fun Long.toApiStatus(): MediaListStatus = when (this) {
    Anilist.READING -> MediaListStatus.CURRENT
    Anilist.COMPLETED -> MediaListStatus.COMPLETED
    Anilist.ON_HOLD -> MediaListStatus.PAUSED
    Anilist.DROPPED -> MediaListStatus.DROPPED
    Anilist.PLAN_TO_READ -> MediaListStatus.PLANNING
    Anilist.REREADING -> MediaListStatus.REPEATING
    else -> throw NotImplementedError("Unknown status: $this")
}

internal fun Track.toApiStatus(): MediaListStatus = when (status) {
    Anilist.READING -> MediaListStatus.CURRENT
    Anilist.COMPLETED -> MediaListStatus.COMPLETED
    Anilist.ON_HOLD -> MediaListStatus.PAUSED
    Anilist.DROPPED -> MediaListStatus.DROPPED
    Anilist.PLAN_TO_READ -> MediaListStatus.PLANNING
    Anilist.REREADING -> MediaListStatus.REPEATING
    else -> throw NotImplementedError("Unknown status: $status")
}

internal fun DomainTrack.toApiScore(preferences: TrackPreferences): String = when (preferences.anilistScoreType.get()) {
    // 10 point
    "POINT_10" -> (score.toInt() / 10).toString()
    // 100 point
    "POINT_100" -> score.toInt().toString()
    // 5 stars
    "POINT_5" -> when {
        score == 0.0 -> "0"
        score < 30 -> "1"
        score < 50 -> "2"
        score < 70 -> "3"
        score < 90 -> "4"
        else -> "5"
    }
    // Smiley
    "POINT_3" -> when {
        score == 0.0 -> "0"
        score <= 35 -> ":("
        score <= 60 -> ":|"
        else -> ":)"
    }
    // 10 point decimal
    "POINT_10_DECIMAL" -> (score / 10).toString()
    else -> throw NotImplementedError("Unknown score type")
}
