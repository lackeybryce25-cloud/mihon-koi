package eu.kanade.domain.nemo

/**
 * A site the user watches on. Sites rarely share one search format, so its [address] opens as entered and the user
 * finds the show there.
 */
data class StreamingSite(
    val name: String,
    val address: String,
) {

    fun encode(): String = "${name.singleLine()}$SEPARATOR$address"

    companion object {

        fun decode(stored: String): StreamingSite? {
            val (name, address) = stored.split(SEPARATOR, limit = 2).takeIf { it.size == 2 } ?: return null
            return StreamingSite(name, address)
        }
    }
}

/** A link the user saved for one anime, for sites AniList doesn't list. */
data class SavedStreamingLink(
    val mediaId: Long,
    val name: String,
    val address: String,
) {

    fun encode(): String = "$mediaId$SEPARATOR${name.singleLine()}$SEPARATOR$address"

    companion object {

        fun decode(stored: String): SavedStreamingLink? {
            val parts = stored.split(SEPARATOR, limit = 3).takeIf { it.size == 3 } ?: return null
            val mediaId = parts[0].toLongOrNull() ?: return null
            return SavedStreamingLink(mediaId, parts[1], parts[2])
        }
    }
}

fun isWebAddress(address: String): Boolean {
    val isWeb = address.startsWith("https://") || address.startsWith("http://")
    val hasSite = address.substringAfter("://").substringBefore('/').isNotEmpty()
    return isWeb && hasSite && address.none { it.isWhitespace() }
}

/** The first web address in [text], since apps often share a page as its title followed by the address. */
fun findWebAddress(text: String): String? {
    return text.split(Regex("\\s+")).firstOrNull { isWebAddress(it) }
}

/** A name for the site at [address], such as Crunchyroll for https://www.crunchyroll.com/series/1. */
fun siteNameOf(address: String): String {
    val host = address.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore(':')
    val labels = host.split('.')
    val name = if (labels.size >= 2) labels[labels.size - 2] else host
    return name.replaceFirstChar { it.uppercase() }
}

private const val SEPARATOR = "\t"

private fun String.singleLine(): String = trim().replace(Regex("\\s+"), " ")
