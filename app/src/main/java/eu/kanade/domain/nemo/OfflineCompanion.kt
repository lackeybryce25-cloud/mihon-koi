package eu.kanade.domain.nemo

import tachiyomi.domain.library.model.LibraryManga

/** The titles the offline companion looks after: started, with chapters left, the most recently read first. */
fun List<LibraryManga>.offlineCandidates(limit: Int = OFFLINE_TITLE_LIMIT): List<LibraryManga> {
    return filter { it.hasStarted && it.unreadCount > 0 }
        .sortedByDescending { it.lastRead }
        .take(limit)
}

const val OFFLINE_TITLE_LIMIT = 10
