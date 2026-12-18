package eu.kanade.domain.nemo

/**
 * The numbers the episode wheel offers: from zero up to the show's [episodes], or when AniList does not know them
 * yet, well past [progress] so a long running show can still be set to where you are. A progress above the count
 * stays on the wheel, so it can be seen and changed.
 */
fun episodeWheelRange(progress: Int, episodes: Int?): IntRange {
    val last = if (episodes != null && episodes > 0) {
        maxOf(episodes, progress)
    } else {
        maxOf(progress + UNKNOWN_COUNT_ROOM, UNKNOWN_COUNT_MINIMUM)
    }
    return 0..last
}

private const val UNKNOWN_COUNT_ROOM = 500
private const val UNKNOWN_COUNT_MINIMUM = 1500
