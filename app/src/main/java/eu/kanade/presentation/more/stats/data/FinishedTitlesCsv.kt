package eu.kanade.presentation.more.stats.data

import eu.kanade.tachiyomi.data.track.anilist.AnilistYearEntry
import kotlinx.datetime.LocalDate

/** The completed titles as a table for a spreadsheet, the last finished first and those without a date at the end. */
fun List<AnilistYearEntry>.toFinishedTitlesCsv(): String {
    val rows = filter { it.isCompleted }
        .sortedWith(
            compareByDescending<AnilistYearEntry, LocalDate?>(nullsFirst()) { it.completedAt }
                .thenBy { it.title.lowercase() },
        )
        .map { entry ->
            listOf(
                if (entry.isAnime) "Anime" else "Manga",
                entry.title,
                entry.score.takeIf { it > 0 }?.toString().orEmpty(),
                entry.startedAt?.toString().orEmpty(),
                entry.completedAt?.toString().orEmpty(),
                entry.progress.toString(),
                entry.genres.joinToString(", "),
            )
        }
    // Excel only reads titles in other scripts right when the file starts with this mark
    return (listOf(Header) + rows).joinToString("\r\n", prefix = "\uFEFF") { row ->
        row.joinToString(",") { it.csvField() }
    }
}

private fun String.csvField(): String {
    if (none { it in "\",\r\n" }) return this
    return "\"" + replace("\"", "\"\"") + "\""
}

private val Header = listOf(
    "Type",
    "Title",
    "Score out of 100",
    "Started",
    "Finished",
    "Episodes or chapters",
    "Genres",
)
