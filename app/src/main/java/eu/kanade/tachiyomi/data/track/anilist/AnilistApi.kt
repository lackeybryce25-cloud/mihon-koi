package eu.kanade.tachiyomi.data.track.anilist

import android.net.Uri
import androidx.core.net.toUri
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.network.okHttpClient
import eu.kanade.domain.nemo.BecauseRecommendation
import eu.kanade.domain.nemo.BecauseSeed
import eu.kanade.domain.nemo.BecauseSeedLists
import eu.kanade.domain.nemo.DiscoverFilters
import eu.kanade.domain.nemo.DiscoverShelf
import eu.kanade.domain.nemo.DiscoverSort
import eu.kanade.tachiyomi.data.database.models.Track
import eu.kanade.tachiyomi.data.track.anilist.dto.ALUser
import eu.kanade.tachiyomi.data.track.model.TrackSearch
import eu.kanade.tachiyomi.network.dataOrElse
import eu.kanade.tachiyomi.network.interceptor.rateLimit
import eu.kanade.tachiyomi.util.lang.htmlDecode
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import mihon.graphql.anilist.AniListAddMangaMutation
import mihon.graphql.anilist.AniListBecauseSeedsQuery
import mihon.graphql.anilist.AniListBecauseYouQuery
import mihon.graphql.anilist.AniListDeleteMangaMutation
import mihon.graphql.anilist.AniListDiscoverAnimeQuery
import mihon.graphql.anilist.AniListDiscoverDetailQuery
import mihon.graphql.anilist.AniListDiscoverFilteredQuery
import mihon.graphql.anilist.AniListDiscoverMangaQuery
import mihon.graphql.anilist.AniListDiscoverSearchQuery
import mihon.graphql.anilist.AniListDiscoverShelfQuery
import mihon.graphql.anilist.AniListGetAnimeListQuery
import mihon.graphql.anilist.AniListGetCurrentUserQuery
import mihon.graphql.anilist.AniListGetLibMangaQuery
import mihon.graphql.anilist.AniListGetListEntryQuery
import mihon.graphql.anilist.AniListGetMangaDetailsQuery
import mihon.graphql.anilist.AniListGetMangaListQuery
import mihon.graphql.anilist.AniListGetYearEntriesQuery
import mihon.graphql.anilist.AniListSearchMangaQuery
import mihon.graphql.anilist.AniListUpdateAnimeMutation
import mihon.graphql.anilist.AniListUpdateAnimeProgressMutation
import mihon.graphql.anilist.AniListUpdateMangaMutation
import mihon.graphql.anilist.AniListUpdateMangaStatusMutation
import mihon.graphql.anilist.type.FuzzyDateInput
import mihon.graphql.anilist.type.MediaFormat
import mihon.graphql.anilist.type.MediaListStatus
import mihon.graphql.anilist.type.MediaSeason
import mihon.graphql.anilist.type.MediaSort
import mihon.graphql.anilist.type.MediaStatus
import mihon.graphql.anilist.type.MediaType
import okhttp3.OkHttpClient
import tachiyomi.core.common.util.system.logcat
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import tachiyomi.domain.track.model.Track as DomainTrack

class AnilistApi(
    val trackerId: Long,
    val client: OkHttpClient,
    interceptor: AnilistInterceptor,
) {

    private val authClient = client.newBuilder()
        .addInterceptor(interceptor)
        .rateLimit(permits = 25, period = 1.minutes)
        .build()

    private val graphQlClient by lazy {
        ApolloClient.Builder()
            .serverUrl("https://graphql.anilist.co")
            .okHttpClient(authClient)
            .dispatcher(Dispatchers.IO)
            // required to log the error body in dataOrElse, which also properly closes it
            .httpExposeErrorBody(true)
            .build()
    }

    suspend fun addLibManga(track: Track): Track {
        return graphQlClient
            .mutation(
                AniListAddMangaMutation(
                    manga_id = track.remote_id.toInt(),
                    progress = track.last_chapter_read.toInt(),
                    status = track.toApiStatus(),
                    private = track.private,
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to add manga",
                default = { null },
            ) {
                it.SaveMediaListEntry?.id?.let { libraryId ->
                    track.library_id = libraryId.toLong()
                    track
                }
            }
            ?: throw Exception("Failed to add manga")
    }

    suspend fun updateLibManga(track: Track): Track {
        val libraryId = track.library_id
        requireNotNull(libraryId) { "AniList cannot update track with null library_id" }

        return graphQlClient
            .mutation(
                AniListUpdateMangaMutation(
                    library_id = libraryId.toInt(),
                    progress = track.last_chapter_read.toInt(),
                    status = track.toApiStatus(),
                    private = track.private,
                    score = track.score.toInt(),
                    startedAt = createFuzzyDate(track.started_reading_date),
                    completedAt = createFuzzyDate(track.finished_reading_date),
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to update manga",
                default = { null },
            ) {
                it.SaveMediaListEntry?.id?.let { remoteLibraryId ->
                    track.library_id = remoteLibraryId.toLong()
                    track
                }
            }
            ?: throw Exception("Failed to update manga")
    }

    /** Changes only the status, so progress and score on AniList are left as they are. */
    suspend fun updateMangaStatus(libraryId: Long, status: Long) {
        val _ = graphQlClient
            .mutation(
                AniListUpdateMangaStatusMutation(
                    library_id = libraryId.toInt(),
                    status = status.toApiStatus(),
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to update manga status",
                default = { null },
            ) { it.SaveMediaListEntry?.id }
            ?: throw Exception("Failed to update manga status")
    }

    suspend fun deleteLibManga(track: DomainTrack) {
        val libraryId = track.libraryId
        requireNotNull(libraryId) { "AniList cannot delete track with null library_id" }

        val deletion = graphQlClient
            .mutation(
                AniListDeleteMangaMutation(library_id = libraryId.toInt()),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to delete manga",
                default = { null },
            ) {
                it.DeleteMediaListEntry?.deleted?.let { deleted ->
                    if (deleted) {
                        logcat { "AniList: Deleted manga ${track.libraryId} successfully" }
                    }
                }
            }
        if (deletion == null) throw Exception("Failed to delete manga")
    }

    suspend fun search(search: String): List<TrackSearch> {
        return graphQlClient
            .query(
                AniListSearchMangaQuery(search = search),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Search failed",
                default = { emptyList() },
            ) {
                it.Page?.media
                    ?.mapNotNull { alManga -> alManga?.toTrackSearch(trackerId) }
                    ?: emptyList()
            }
    }

    suspend fun findLibManga(track: Track, userId: Int): Track? {
        return graphQlClient
            .query(
                AniListGetLibMangaQuery(
                    user_id = userId,
                    manga_id = track.remote_id.toInt(),
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to find manga in library",
                default = { null },
            ) {
                it.Page?.mediaList
                    ?.firstOrNull()
                    ?.toTrack(trackerId)
            }
    }

    /** The user's whole manga list, which AniList serves in chunks. */
    suspend fun getMangaList(userId: Int): List<AnilistListEntry> {
        val entries = mutableMapOf<Int, AnilistListEntry>()
        var chunk = 1
        var hasNextChunk: Boolean
        do {
            val page = graphQlClient
                .query(AniListGetMangaListQuery(user_id = userId, chunk = chunk))
                .execute()
                .dataOrElse(
                    errorLog = "AniList: Failed to get manga list",
                    default = { null },
                ) { it.MediaListCollection }
                ?: throw Exception("Failed to get AniList manga list")

            // Custom lists repeat entries, so key them by entry id.
            page.lists.orEmpty().filterNotNull()
                .flatMap { it.entries.orEmpty().filterNotNull() }
                .forEach { entries[it.mangaListEntryFragment.id] = it.mangaListEntryFragment.toListEntry(trackerId) }
            hasNextChunk = page.hasNextChunk == true
            chunk++
        } while (hasNextChunk)

        return entries.values.toList()
    }

    /** The user's whole anime list, which AniList serves in chunks. */
    suspend fun getAnimeList(userId: Int): List<AnilistAnimeEntry> {
        val entries = mutableMapOf<Int, AnilistAnimeEntry>()
        var chunk = 1
        var hasNextChunk: Boolean
        do {
            val page = graphQlClient
                .query(AniListGetAnimeListQuery(user_id = userId, chunk = chunk))
                .execute()
                .dataOrElse(
                    errorLog = "AniList: Failed to get anime list",
                    default = { null },
                ) { it.MediaListCollection }
                ?: throw Exception("Failed to get AniList anime list")

            // Custom lists repeat entries, so key them by entry id.
            page.lists.orEmpty().filterNotNull()
                .flatMap { it.entries.orEmpty().filterNotNull() }
                .forEach { entries[it.id] = it.toAnimeEntry() }
            hasNextChunk = page.hasNextChunk == true
            chunk++
        } while (hasNextChunk)

        return entries.values.toList()
    }

    /** Every anime and manga entry on the user's lists, which the year in review sorts into years. */
    suspend fun getYearEntries(userId: Int): List<AnilistYearEntry> {
        return getYearEntries(userId, MediaType.ANIME) + getYearEntries(userId, MediaType.MANGA)
    }

    private suspend fun getYearEntries(userId: Int, type: MediaType): List<AnilistYearEntry> {
        val entries = mutableMapOf<Int, AnilistYearEntry>()
        var chunk = 1
        var hasNextChunk: Boolean
        do {
            val page = graphQlClient
                .query(AniListGetYearEntriesQuery(user_id = userId, type = type, chunk = chunk))
                .execute()
                .dataOrElse(
                    errorLog = "AniList: Failed to get the lists for the year in review",
                    default = { null },
                ) { it.MediaListCollection }
                ?: throw Exception("Failed to get the AniList lists")

            // Custom lists repeat entries, so key them by entry id.
            page.lists.orEmpty().filterNotNull()
                .flatMap { it.entries.orEmpty().filterNotNull() }
                .forEach { entries[it.id] = it.toYearEntry(isAnime = type == MediaType.ANIME) }
            hasNextChunk = page.hasNextChunk == true
            chunk++
        } while (hasNextChunk)

        return entries.values.toList()
    }

    suspend fun updateAnimeProgress(libraryId: Long, progress: Int, status: Long) {
        val _ = graphQlClient
            .mutation(
                AniListUpdateAnimeProgressMutation(
                    library_id = libraryId.toInt(),
                    progress = progress,
                    status = status.toApiStatus(),
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to update anime progress",
                default = { null },
            ) { it.SaveMediaListEntry?.id }
            ?: throw Exception("Failed to update anime progress")
    }

    /** Saves everything the user can change on an anime, which replaces what AniList has. */
    suspend fun updateAnimeEntry(entry: AnilistAnimeEntry) {
        val _ = graphQlClient
            .mutation(
                AniListUpdateAnimeMutation(
                    library_id = entry.libraryId.toInt(),
                    progress = entry.progress,
                    status = entry.status.toApiStatus(),
                    score = entry.score,
                    startedAt = createFuzzyDate(entry.startedAt),
                    completedAt = createFuzzyDate(entry.completedAt),
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to update anime",
                default = { null },
            ) { it.SaveMediaListEntry?.id }
            ?: throw Exception("Failed to update anime")
    }

    suspend fun deleteAnimeEntry(libraryId: Long) {
        val deleted = graphQlClient
            .mutation(AniListDeleteMangaMutation(library_id = libraryId.toInt()))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to delete anime",
                default = { null },
            ) { it.DeleteMediaListEntry?.deleted }
        if (deleted != true) throw Exception("Failed to delete anime")
    }

    /** The shows airing in [season] of [year], most popular first. */
    suspend fun getSeasonalAnime(season: MediaSeason, year: Int): List<AnilistDiscoverItem> {
        return graphQlClient
            .query(AniListDiscoverAnimeQuery(season = season, year = year))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get seasonal anime",
                default = { null },
            ) { data ->
                data.Page?.media.orEmpty().filterNotNull().map { media ->
                    AnilistDiscoverItem(
                        mediaId = media.id.toLong(),
                        title = media.title?.userPreferred ?: media.title?.romaji ?: media.title?.english ?: "",
                        coverUrl = media.coverImage?.large,
                        averageScore = media.averageScore,
                        genres = media.genres.orEmpty().filterNotNull(),
                        onList = media.mediaListEntry != null,
                        planning = media.mediaListEntry?.status == MediaListStatus.PLANNING,
                    )
                }
            }
            ?: throw Exception("Failed to get AniList seasonal anime")
    }

    /** The manga people are reading most right now. */
    suspend fun getTrendingManga(): List<AnilistDiscoverItem> {
        return graphQlClient
            .query(AniListDiscoverMangaQuery())
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get trending manga",
                default = { null },
            ) { data ->
                data.Page?.media.orEmpty().filterNotNull().map { media ->
                    AnilistDiscoverItem(
                        mediaId = media.id.toLong(),
                        title = media.title?.userPreferred ?: media.title?.romaji ?: media.title?.english ?: "",
                        coverUrl = media.coverImage?.large,
                        averageScore = media.averageScore,
                        genres = media.genres.orEmpty().filterNotNull(),
                        onList = media.mediaListEntry != null,
                        planning = media.mediaListEntry?.status == MediaListStatus.PLANNING,
                    )
                }
            }
            ?: throw Exception("Failed to get AniList trending manga")
    }

    /** The titles on [shelf], which is one of the shelves that are not the season or the trending manga. */
    suspend fun getDiscoverShelf(shelf: DiscoverShelf): List<AnilistDiscoverItem> {
        val query = when (shelf) {
            DiscoverShelf.AIRING -> shelfQuery(anime = true, MediaSort.TRENDING_DESC, status = MediaStatus.RELEASING)
            DiscoverShelf.TOP_ANIME -> shelfQuery(anime = true, MediaSort.SCORE_DESC, popularityAbove = 20_000)
            DiscoverShelf.GEMS_ANIME -> shelfQuery(
                anime = true,
                MediaSort.SCORE_DESC,
                scoreAbove = 74,
                popularityAbove = 3_000,
                popularityBelow = 20_000,
            )
            DiscoverShelf.UPCOMING -> shelfQuery(
                anime = true,
                MediaSort.POPULARITY_DESC,
                status = MediaStatus.NOT_YET_RELEASED,
            )
            DiscoverShelf.TOP_MANGA -> shelfQuery(anime = false, MediaSort.SCORE_DESC, popularityAbove = 15_000)
            DiscoverShelf.GEMS_MANGA -> shelfQuery(
                anime = false,
                MediaSort.SCORE_DESC,
                scoreAbove = 74,
                popularityAbove = 2_000,
                popularityBelow = 15_000,
            )
            DiscoverShelf.SEASON, DiscoverShelf.TRENDING_MANGA ->
                throw IllegalArgumentException("${shelf.id} has its own query")
            DiscoverShelf.BECAUSE_WATCHED, DiscoverShelf.BECAUSE_READ ->
                throw IllegalArgumentException("${shelf.id} has its own query")
        }
        return graphQlClient
            .query(query)
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get the ${shelf.id} shelf",
                default = { null },
            ) { data ->
                data.Page?.media.orEmpty().filterNotNull().map { media ->
                    discoverItem(
                        id = media.id,
                        title = media.title?.let { it.userPreferred ?: it.romaji ?: it.english },
                        coverUrl = media.coverImage?.large,
                        averageScore = media.averageScore,
                        genres = media.genres,
                        onList = media.mediaListEntry != null,
                        planning = media.mediaListEntry?.status == MediaListStatus.PLANNING,
                    )
                }
            }
            ?: throw Exception("Failed to get the AniList ${shelf.id} shelf")
    }

    /** [page] of the anime or manga that match [filters] and the words in [search], if there are any. */
    suspend fun getFilteredMedia(
        type: MediaType,
        filters: DiscoverFilters,
        search: String?,
        page: Int,
    ): AnilistDiscoverPage {
        val searchText = search?.takeIf { it.isNotBlank() }
        val sort = when (filters.sort) {
            DiscoverSort.DEFAULT -> if (searchText != null) MediaSort.SEARCH_MATCH else MediaSort.POPULARITY_DESC
            DiscoverSort.POPULARITY -> MediaSort.POPULARITY_DESC
            DiscoverSort.SCORE -> MediaSort.SCORE_DESC
            DiscoverSort.NEWEST -> MediaSort.START_DATE_DESC
        }
        val query = AniListDiscoverFilteredQuery(
            page = page,
            type = type,
            sort = listOf(sort),
            search = Optional.presentIfNotNull(searchText),
            genre = Optional.presentIfNotNull(filters.genre),
            format = Optional.presentIfNotNull(filters.format?.let { MediaFormat.safeValueOf(it.id) }),
            status = Optional.presentIfNotNull(filters.status?.let { MediaStatus.safeValueOf(it.id) }),
            scoreAbove = Optional.presentIfNotNull(filters.minScore?.let { it - 1 }),
            startedAfter = Optional.presentIfNotNull(filters.startedAfter()),
            startedBefore = Optional.presentIfNotNull(filters.startedBefore()),
        )
        return graphQlClient
            .query(query)
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get filtered media",
                default = { null },
            ) { data ->
                val items = data.Page?.media.orEmpty().filterNotNull().map { media ->
                    discoverItem(
                        id = media.id,
                        title = media.title?.let { it.userPreferred ?: it.romaji ?: it.english },
                        coverUrl = media.coverImage?.large,
                        averageScore = media.averageScore,
                        genres = media.genres,
                        onList = media.mediaListEntry != null,
                        planning = media.mediaListEntry?.status == MediaListStatus.PLANNING,
                    )
                }
                AnilistDiscoverPage(items, hasNextPage = data.Page?.pageInfo?.hasNextPage == true)
            }
            ?: throw Exception("Failed to get filtered AniList media")
    }

    private fun shelfQuery(
        anime: Boolean,
        sort: MediaSort,
        status: MediaStatus? = null,
        scoreAbove: Int? = null,
        popularityAbove: Int? = null,
        popularityBelow: Int? = null,
    ) = AniListDiscoverShelfQuery(
        type = if (anime) MediaType.ANIME else MediaType.MANGA,
        sort = listOf(sort),
        status = Optional.presentIfNotNull(status),
        scoreAbove = Optional.presentIfNotNull(scoreAbove),
        popularityAbove = Optional.presentIfNotNull(popularityAbove),
        popularityBelow = Optional.presentIfNotNull(popularityBelow),
    )

    /** Anime or manga matching [text], best match first. */
    suspend fun searchMedia(type: MediaType, text: String): List<AnilistDiscoverItem> {
        return graphQlClient
            .query(AniListDiscoverSearchQuery(type = type, search = text))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to search",
                default = { null },
            ) { data ->
                data.Page?.media.orEmpty().filterNotNull().map { media ->
                    discoverItem(
                        id = media.id,
                        title = media.title?.let { it.userPreferred ?: it.romaji ?: it.english },
                        coverUrl = media.coverImage?.large,
                        averageScore = media.averageScore,
                        genres = media.genres,
                        onList = media.mediaListEntry != null,
                        planning = media.mediaListEntry?.status == MediaListStatus.PLANNING,
                    )
                }
            }
            ?: throw Exception("Failed to search AniList")
    }

    suspend fun getDiscoverDetail(mediaId: Long): AnilistDiscoverDetail {
        return graphQlClient
            .query(AniListDiscoverDetailQuery(id = mediaId.toInt()))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get the details",
                default = { null },
            ) { data ->
                val media = data.Media ?: return@dataOrElse null
                AnilistDiscoverDetail(
                    item = discoverItem(
                        id = media.id,
                        title = media.title?.let { it.userPreferred ?: it.romaji ?: it.english },
                        coverUrl = media.coverImage?.large,
                        averageScore = media.averageScore,
                        genres = media.genres,
                        onList = media.mediaListEntry != null,
                        planning = media.mediaListEntry?.status == MediaListStatus.PLANNING,
                    ),
                    isAnime = media.type == MediaType.ANIME,
                    description = media.description?.htmlDecode()?.trim(),
                    format = media.format?.rawValue,
                    status = media.status?.rawValue,
                    count = if (media.type == MediaType.ANIME) media.episodes else media.chapters,
                    year = media.startDate?.year,
                    studios = media.studios?.nodes.orEmpty().mapNotNull { it?.name },
                    recommendations = media.recommendations?.nodes.orEmpty()
                        .mapNotNull { it?.mediaRecommendation }
                        .map { recommended ->
                            discoverItem(
                                id = recommended.id,
                                title = recommended.title?.let { it.userPreferred ?: it.romaji ?: it.english },
                                coverUrl = recommended.coverImage?.large,
                                averageScore = recommended.averageScore,
                                genres = recommended.genres,
                                onList = recommended.mediaListEntry != null,
                                planning = recommended.mediaListEntry?.status == MediaListStatus.PLANNING,
                            )
                        },
                    names = (listOf(media.title?.english, media.title?.romaji) + media.synonyms.orEmpty())
                        .mapNotNull { name -> name?.takeIf { it.isNotBlank() } },
                )
            }
            ?: throw Exception("Failed to get the AniList details")
    }

    /** The seeds for Because you read or watched, from [userId]'s list of the [type]. */
    suspend fun getBecauseSeeds(userId: Int, type: MediaType, withRecent: Boolean): BecauseSeedLists {
        return graphQlClient
            .query(AniListBecauseSeedsQuery(userId = userId, type = type, withRecent = withRecent))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get the titles to recommend from",
                default = { null },
            ) { data ->
                val topScored = data.scored?.mediaList.orEmpty().filterNotNull()
                    // A list sorted by score ends with the entries that have none
                    .filter { (it.score ?: 0.0) > 0.0 }
                    .mapNotNull { entry ->
                        val media = entry.media ?: return@mapNotNull null
                        val title = media.title?.let { it.userPreferred ?: it.romaji ?: it.english }
                        BecauseSeed(media.id.toLong(), title.orEmpty())
                    }
                val recent = data.recent?.mediaList.orEmpty().filterNotNull()
                    .mapNotNull { entry ->
                        val media = entry.media ?: return@mapNotNull null
                        val title = media.title?.let { it.userPreferred ?: it.romaji ?: it.english }
                        BecauseSeed(media.id.toLong(), title.orEmpty())
                    }
                BecauseSeedLists(topScored, recent)
            }
            ?: throw Exception("Failed to get the AniList titles to recommend from")
    }

    /** What AniList's users recommend next to each of [seedIds], leaving out what isn't of the [type]. */
    suspend fun getBecauseRecommendations(seedIds: List<Long>, type: MediaType): List<BecauseRecommendation> {
        return graphQlClient
            .query(AniListBecauseYouQuery(ids = seedIds.map { it.toInt() }))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get the recommendations",
                default = { null },
            ) { data ->
                data.Page?.media.orEmpty().filterNotNull().flatMap { seed ->
                    seed.recommendations?.nodes.orEmpty().filterNotNull().mapNotNull { node ->
                        val recommended = node.mediaRecommendation
                            ?.takeIf { it.isAdult != true && it.type == type }
                            ?: return@mapNotNull null
                        BecauseRecommendation(
                            seedId = seed.id.toLong(),
                            rating = node.rating ?: 0,
                            item = discoverItem(
                                id = recommended.id,
                                title = recommended.title?.let { it.userPreferred ?: it.romaji ?: it.english },
                                coverUrl = recommended.coverImage?.large,
                                averageScore = recommended.averageScore,
                                genres = recommended.genres,
                                onList = recommended.mediaListEntry != null,
                                planning = recommended.mediaListEntry?.status == MediaListStatus.PLANNING,
                            ),
                        )
                    }
                }
            }
            ?: throw Exception("Failed to get the AniList recommendations")
    }

    private fun discoverItem(
        id: Int,
        title: String?,
        coverUrl: String?,
        averageScore: Int?,
        genres: List<String?>?,
        onList: Boolean,
        planning: Boolean,
    ) = AnilistDiscoverItem(
        mediaId = id.toLong(),
        title = title.orEmpty(),
        coverUrl = coverUrl,
        averageScore = averageScore,
        genres = genres.orEmpty().filterNotNull(),
        onList = onList,
        planning = planning,
    )

    /** Whether a manga or anime is on the user's list. Throws when AniList can't say. */
    suspend fun isOnList(mediaId: Long): Boolean {
        return graphQlClient
            .query(AniListGetListEntryQuery(id = mediaId.toInt()))
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to look for the list entry",
                default = { null },
            ) { data -> data.Media?.let { it.mediaListEntry != null } }
            ?: throw Exception("Failed to look for the title on the AniList list")
    }

    /**
     * Puts a manga or anime on the user's list as Planning. AniList takes the same call for both. On a title that is
     * on the list already this starts it over, so check [isOnList] first.
     */
    suspend fun addToPlanning(mediaId: Long) {
        val _ = graphQlClient
            .mutation(
                AniListAddMangaMutation(
                    manga_id = mediaId.toInt(),
                    progress = 0,
                    status = Anilist.PLAN_TO_READ.toApiStatus(),
                    private = false,
                ),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to add to planning",
                default = { null },
            ) { it.SaveMediaListEntry?.id }
            ?: throw Exception("Failed to add to Planning on AniList")
    }

    suspend fun getCurrentUser(): ALUser {
        return graphQlClient
            .query(AniListGetCurrentUserQuery())
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get current user",
                default = { null },
            ) {
                it.Viewer?.toALUser()
            }
            ?: throw Exception("Failed to get AniList user data")
    }

    suspend fun getMangaDetails(id: Int): TrackSearch? {
        return graphQlClient
            .query(
                AniListGetMangaDetailsQuery(manga_id = id),
            )
            .execute()
            .dataOrElse(
                errorLog = "AniList: Failed to get manga details",
                default = { null },
            ) {
                it.Page?.media
                    ?.firstOrNull()
                    ?.toTrackSearch(trackerId)
            }
    }

    private fun createFuzzyDate(date: LocalDate?): FuzzyDateInput {
        // all absent/null
        if (date == null) return FuzzyDateInput()

        return FuzzyDateInput(
            year = Optional.present(date.year),
            month = Optional.present(date.month.number),
            day = Optional.present(date.day),
        )
    }

    private fun createFuzzyDate(dateValue: Long): FuzzyDateInput {
        // all absent/null
        if (dateValue == 0L) return FuzzyDateInput()

        val dateTime = Instant.fromEpochMilliseconds(dateValue).toLocalDateTime(TimeZone.currentSystemDefault())
        return FuzzyDateInput(
            year = Optional.present(dateTime.year),
            month = Optional.present(dateTime.month.number),
            day = Optional.present(dateTime.day),
        )
    }

    companion object {
        private const val CLIENT_ID = "16329"

        fun authUrl(): Uri = "https://anilist.co/api/v2/oauth/authorize".toUri().buildUpon()
            .appendQueryParameter("client_id", CLIENT_ID)
            .appendQueryParameter("response_type", "token")
            .build()
    }
}
