package eu.kanade.domain.track.model

import eu.kanade.tachiyomi.source.model.SManga

/** A title the AniList library sync found in a source for an AniList entry, kept so a later sync needn't search. */
data class FoundMatch(
    val mediaId: Long,
    val sourceId: Long,
    val url: String,
    val title: String,
    val thumbnailUrl: String?,
    val score: Double,
) {

    fun toSManga(): SManga = SManga.create().also {
        it.url = url
        it.title = title
        it.thumbnail_url = thumbnailUrl
    }

    fun encode(): String {
        val fields = listOf(mediaId, sourceId, url, title.singleLine(), thumbnailUrl.orEmpty(), score)
        return fields.joinToString(SEPARATOR)
    }

    companion object {

        fun of(add: LibrarySyncChange.Add): FoundMatch {
            return FoundMatch(
                mediaId = add.entry.track.remote_id,
                sourceId = add.sourceId,
                url = add.manga.url,
                title = add.manga.title,
                thumbnailUrl = add.manga.thumbnail_url,
                score = add.score,
            )
        }

        fun decode(stored: String): FoundMatch? {
            val fields = stored.split(SEPARATOR).takeIf { it.size == 6 } ?: return null
            return FoundMatch(
                mediaId = fields[0].toLongOrNull() ?: return null,
                sourceId = fields[1].toLongOrNull() ?: return null,
                url = fields[2],
                title = fields[3],
                thumbnailUrl = fields[4].ifEmpty { null },
                score = fields[5].toDoubleOrNull() ?: return null,
            )
        }
    }
}

private const val SEPARATOR = "\t"

private fun String.singleLine(): String = trim().replace(Regex("\\s+"), " ")
