package eu.kanade.domain.nemo

import java.net.URLEncoder

/** A site the user watches on, searched with the title of an anime. */
data class StreamingSite(
    val name: String,
    val searchAddress: String,
) {

    fun searchFor(title: String): String {
        return searchAddress.replace(TITLE_PLACEHOLDER, URLEncoder.encode(title, "UTF-8"))
    }

    fun encode(): String = "${name.singleLine()}$SEPARATOR$searchAddress"

    companion object {
        const val TITLE_PLACEHOLDER = "{title}"

        fun isValidSearchAddress(address: String): Boolean {
            return isWebAddress(address) && TITLE_PLACEHOLDER in address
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

private const val SEPARATOR = "\t"

private fun String.singleLine(): String = trim().replace(Regex("\\s+"), " ")
