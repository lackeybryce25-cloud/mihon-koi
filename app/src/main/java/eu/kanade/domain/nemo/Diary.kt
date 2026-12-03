package eu.kanade.domain.nemo

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A dated line in the diary of one title.
 *
 * It is kept in the preferences, so backups and the fork settings file carry it. [subject] says which title it
 * belongs to, see [mangaDiarySubject] and [animeDiarySubject].
 */
@Serializable
data class DiaryEntry(
    val subject: String,
    /** When it was written, in milliseconds. It also tells entries of one title apart. */
    val id: Long,
    val text: String,
    /** The chapter or episode the user had reached when writing it, or null when nothing was read yet. */
    val progress: Double? = null,
) {

    fun encode(): String = diaryJson.encodeToString(this)

    companion object {

        fun decode(stored: String): DiaryEntry? {
            return runCatching { diaryJson.decodeFromString<DiaryEntry>(stored) }.getOrNull()
        }
    }
}

/**
 * Manga are told apart by source and address, not by their id in the library, because ids change when a backup
 * is restored.
 */
fun mangaDiarySubject(sourceId: Long, url: String): String = "manga|$sourceId|$url"

fun animeDiarySubject(mediaId: Long): String = "anime|$mediaId"

/** The entries of [subject], newest first. */
fun Set<String>.diaryOf(subject: String): List<DiaryEntry> {
    return mapNotNull { DiaryEntry.decode(it) }
        .filter { it.subject == subject }
        .sortedByDescending { it.id }
}

/** These entries with [entry] added, or replacing the one with the same subject and id. */
fun Set<String>.withDiaryEntry(entry: DiaryEntry): Set<String> = withoutDiaryEntry(entry) + entry.encode()

fun Set<String>.withoutDiaryEntry(entry: DiaryEntry): Set<String> {
    return filterNot { stored ->
        val existing = DiaryEntry.decode(stored)
        existing != null && existing.subject == entry.subject && existing.id == entry.id
    }.toSet()
}

/** A note the user keeps for one anime. Manga already have notes of their own. */
@Serializable
data class AnimeNote(
    val mediaId: Long,
    val text: String,
) {

    fun encode(): String = diaryJson.encodeToString(this)

    companion object {

        fun decode(stored: String): AnimeNote? {
            return runCatching { diaryJson.decodeFromString<AnimeNote>(stored) }.getOrNull()
        }
    }
}

fun Set<String>.animeNoteOf(mediaId: Long): String {
    return firstNotNullOfOrNull { AnimeNote.decode(it)?.takeIf { note -> note.mediaId == mediaId } }?.text.orEmpty()
}

/** These notes with the note of [mediaId] set to [text], or dropped when [text] is blank. */
fun Set<String>.withAnimeNote(mediaId: Long, text: String): Set<String> {
    val others = filterNot { AnimeNote.decode(it)?.mediaId == mediaId }.toSet()
    return if (text.isBlank()) others else others + AnimeNote(mediaId, text).encode()
}

private val diaryJson = Json { ignoreUnknownKeys = true }
