package eu.kanade.domain.nemo

import java.net.URLEncoder

/**
 * A site the user watches on. An [address] holding [TITLE_PLACEHOLDER] is the site's own search address. Any other
 * address falls back to a web search limited to that site, because sites rarely share one search format.
 */
data class StreamingSite(
    val name: String,
    val address: String,
) {

    fun searchFor(title: String): String {
        if (TITLE_PLACEHOLDER in address) {
            return address.replace(TITLE_PLACEHOLDER, URLEncoder.encode(title, "UTF-8"))
        }

        val query = URLEncoder.encode("site:${hostOf(address)} $title", "UTF-8")
        return "https://www.google.com/search?q=$query"
    }

    fun encode(): String = "${name.singleLine()}$SEPARATOR$address"

    companion object {
        const val TITLE_PLACEHOLDER = "{title}"

        fun isValidAddress(address: String): Boolean {
            return isWebAddress(address) && hostOf(address).isNotEmpty()
        }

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
    return isWeb && address.none { it.isWhitespace() }
}

private fun hostOf(address: String): String {
    val authority = address.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore('#')
    return authority.substringAfterLast('@').substringBefore(':').removePrefix("www.")
}

private const val SEPARATOR = "\t"

private fun String.singleLine(): String = trim().replace(Regex("\\s+"), " ")
