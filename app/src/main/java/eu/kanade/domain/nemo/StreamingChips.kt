package eu.kanade.domain.nemo

/** The user's own choice to show or hide one chip of one anime, which wins over hiding by site. */
data class ChipChoice(
    val mediaId: Long,
    val address: String,
    val hidden: Boolean,
) {

    fun encode(): String = "$mediaId$SEPARATOR${if (hidden) HIDDEN else SHOWN}$SEPARATOR$address"

    companion object {

        fun decode(stored: String): ChipChoice? {
            val parts = stored.split(SEPARATOR, limit = 3).takeIf { it.size == 3 } ?: return null
            val mediaId = parts[0].toLongOrNull() ?: return null
            val hidden = when (parts[1]) {
                HIDDEN -> true
                SHOWN -> false
                else -> return null
            }
            return ChipChoice(mediaId, parts[2], hidden)
        }
    }
}

/** The main web address of [address] without a leading www., so https://www.Site.com/watch/1 is site.com. */
fun hostOf(address: String): String {
    return address.substringAfter("://")
        .substringBefore('/')
        .substringBefore('?')
        .substringBefore('#')
        .substringAfter('@')
        .substringBefore(':')
        .lowercase()
        .removePrefix("www.")
}

/**
 * Whether the chip for [address] is hidden on one anime. A chip for a whole site is hidden once the anime has a
 * saved link on the same site, since that link is the better one. A [choices] entry for the chip overrides this.
 */
fun isChipHidden(
    mediaId: Long,
    address: String,
    isSiteWide: Boolean,
    savedLinks: List<SavedStreamingLink>,
    choices: Collection<ChipChoice>,
): Boolean {
    val choice = choices.firstOrNull { it.mediaId == mediaId && it.address == address }
    if (choice != null) return choice.hidden
    if (!isSiteWide) return false

    val host = hostOf(address)
    return savedLinks.any { it.mediaId == mediaId && hostOf(it.address) == host }
}

/** [this] with [choice] in place of any earlier choice for the same chip. */
fun Set<String>.withChipChoice(choice: ChipChoice): Set<String> {
    val others = filterNot { stored ->
        val earlier = ChipChoice.decode(stored)
        earlier != null && earlier.mediaId == choice.mediaId && earlier.address == choice.address
    }
    return (others + choice.encode()).toSet()
}

private const val SEPARATOR = "\t"
private const val HIDDEN = "hidden"
private const val SHOWN = "shown"
