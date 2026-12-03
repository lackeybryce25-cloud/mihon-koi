package eu.kanade.presentation.more.stats.data

import androidx.compose.runtime.Immutable
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import tachiyomi.domain.history.model.HistoryWithRelations

/**
 * How much was read lately, from the history. A chapter counts on the day it was last read, so reading one again
 * moves it instead of counting it twice.
 */
@Immutable
data class ReadingActivity(
    /** The last [WEEKS] weeks, oldest first, ending with the week of today. */
    val weeks: List<Week>,
    val currentStreak: Int,
    val longestStreak: Int,
) {

    @Immutable
    data class Week(val start: LocalDate, val chapters: Int, val readDuration: Long)

    companion object {
        const val WEEKS = 8

        fun from(history: List<HistoryWithRelations>, today: LocalDate, zone: TimeZone): ReadingActivity {
            val reads = history.mapNotNull { item ->
                item.readAt?.let { it.toLocalDateTime(zone).date to item.readDuration }
            }
            val days = reads.map { (date, _) -> date }.toSet()

            val thisWeek = today.startOfWeek()
            val readsByWeek = reads.groupBy { (date, _) -> date.startOfWeek() }
            val weeks = (WEEKS - 1 downTo 0).map { weeksAgo ->
                val start = thisWeek.minus(weeksAgo * DAYS_PER_WEEK, DateTimeUnit.DAY)
                val inWeek = readsByWeek[start].orEmpty()
                Week(start, chapters = inWeek.size, readDuration = inWeek.sumOf { (_, duration) -> duration })
            }

            return ReadingActivity(
                weeks = weeks,
                currentStreak = currentStreak(days, today),
                longestStreak = longestStreak(days),
            )
        }

        /** Counts back from today, or from yesterday while today has no reading yet, so the day isn't lost early. */
        private fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int {
            val yesterday = today.minus(1, DateTimeUnit.DAY)
            var day = if (today in days) today else yesterday
            var streak = 0
            while (day in days) {
                streak++
                day = day.minus(1, DateTimeUnit.DAY)
            }
            return streak
        }

        internal fun longestStreak(days: Set<LocalDate>): Int {
            return days
                .filter { it.minus(1, DateTimeUnit.DAY) !in days }
                .maxOfOrNull { first ->
                    var length = 0
                    var day = first
                    while (day in days) {
                        length++
                        day = day.plus(1, DateTimeUnit.DAY)
                    }
                    length
                }
                ?: 0
        }

        private fun LocalDate.startOfWeek(): LocalDate = minus(dayOfWeek.ordinal, DateTimeUnit.DAY)

        private const val DAYS_PER_WEEK = 7
    }
}
