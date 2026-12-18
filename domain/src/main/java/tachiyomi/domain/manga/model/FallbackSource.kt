package tachiyomi.domain.manga.model

/** The entry on another source that a manga's chapters are read from when its own source fails. */
data class FallbackSource(
    val sourceId: Long,
    val url: String,
    val title: String,
)
