package eu.kanade.domain.nemo

/** How the filtered results of Discover are ordered. [DEFAULT] is the best match for a search and popularity if not. */
enum class DiscoverSort(val id: String) {
    DEFAULT("default"),
    POPULARITY("popularity"),
    SCORE("score"),
    NEWEST("newest"),
}

/** A format to filter by. The [id] is the name AniList uses, and it is also what is saved. */
enum class DiscoverFormat(val id: String, val anime: Boolean) {
    TV("TV", anime = true),
    TV_SHORT("TV_SHORT", anime = true),
    MOVIE("MOVIE", anime = true),
    OVA("OVA", anime = true),
    ONA("ONA", anime = true),
    SPECIAL("SPECIAL", anime = true),
    MANGA("MANGA", anime = false),
    ONE_SHOT("ONE_SHOT", anime = false),
    NOVEL("NOVEL", anime = false),
}

/** A release status to filter by. The [id] is the name AniList uses, and it is also what is saved. */
enum class DiscoverStatus(val id: String) {
    RELEASING("RELEASING"),
    FINISHED("FINISHED"),
    NOT_YET_RELEASED("NOT_YET_RELEASED"),
    HIATUS("HIATUS"),
}

val DiscoverGenres: List<String> = listOf(
    "Action",
    "Adventure",
    "Comedy",
    "Drama",
    "Fantasy",
    "Horror",
    "Mahou Shoujo",
    "Mecha",
    "Music",
    "Mystery",
    "Psychological",
    "Romance",
    "Sci-Fi",
    "Slice of Life",
    "Sports",
    "Supernatural",
    "Thriller",
)

/** The scores the minimum can be set to. */
val DiscoverMinScores: List<Int> = listOf(60, 70, 80, 90)

/**
 * What Discover is narrowed down by. Every field that is null is not used. The years are the first and last year a
 * title started in, and [normalized] puts them in order so no range is ever empty.
 */
data class DiscoverFilters(
    val genre: String? = null,
    val format: DiscoverFormat? = null,
    val status: DiscoverStatus? = null,
    val yearFrom: Int? = null,
    val yearTo: Int? = null,
    val minScore: Int? = null,
    val sort: DiscoverSort = DiscoverSort.DEFAULT,
) {

    /** How many of the filters are on, with the two years counting as one. The sort is not a filter. */
    val activeCount: Int
        get() = listOf(genre, format, status, minScore).count { it != null } +
            if (yearFrom != null || yearTo != null) 1 else 0

    /** Whether the filters or the sort change what Discover shows, so the usual shelves give way to the results. */
    val isActive: Boolean get() = activeCount > 0 || sort != DiscoverSort.DEFAULT

    /** The filters with the years in order and inside the usual range, and the score from 0 to 100. */
    fun normalized(): DiscoverFilters {
        val first = yearFrom?.coerceIn(MIN_YEAR, MAX_YEAR)
        val last = yearTo?.coerceIn(MIN_YEAR, MAX_YEAR)
        val inOrder = first == null || last == null || first <= last
        return copy(
            yearFrom = if (inOrder) first else last,
            yearTo = if (inOrder) last else first,
            minScore = minScore?.coerceIn(0, 100),
        )
    }

    /** The date AniList wants for "started after", as YYYYMMDD, which is the last day of the year before the first. */
    fun startedAfter(): Int? = yearFrom?.let { (it - 1) * 10_000 + 1231 }

    /** The date AniList wants for "started before", as YYYYMMDD, which is the first day of the year after the last. */
    fun startedBefore(): Int? = yearTo?.let { (it + 1) * 10_000 + 101 }

    fun encode(): String {
        return listOfNotNull(
            genre?.let { "genre=$it" },
            format?.let { "format=${it.id}" },
            status?.let { "status=${it.id}" },
            yearFrom?.let { "from=$it" },
            yearTo?.let { "to=$it" },
            minScore?.let { "score=$it" },
            sort.takeIf { it != DiscoverSort.DEFAULT }?.let { "sort=${it.id}" },
        ).joinToString(";")
    }

    companion object {
        /** The filters saved by [encode] for the [anime] or manga tab. Anything it does not understand is left out. */
        fun parse(saved: String, anime: Boolean): DiscoverFilters {
            val values = saved.split(';')
                .mapNotNull { part -> part.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }
                .toMap()
            return DiscoverFilters(
                genre = values["genre"]?.takeIf { it in DiscoverGenres },
                format = DiscoverFormat.entries.firstOrNull { it.id == values["format"] && it.anime == anime },
                status = DiscoverStatus.entries.firstOrNull { it.id == values["status"] },
                yearFrom = values["from"]?.toIntOrNull(),
                yearTo = values["to"]?.toIntOrNull(),
                minScore = values["score"]?.toIntOrNull(),
                sort = DiscoverSort.entries.firstOrNull { it.id == values["sort"] } ?: DiscoverSort.DEFAULT,
            ).normalized()
        }
    }
}

private const val MIN_YEAR = 1900
private const val MAX_YEAR = 2100
