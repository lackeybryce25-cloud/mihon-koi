package eu.kanade.domain.nemo

/** A list in Discover to switch to, for [anime] or for manga. The [id] is what is saved, so it never changes. */
enum class DiscoverShelf(val id: String, val anime: Boolean) {
    SEASON("season", anime = true),
    AIRING("airing", anime = true),
    TOP_ANIME("top_anime", anime = true),
    GEMS_ANIME("gems_anime", anime = true),
    UPCOMING("upcoming", anime = true),
    TRENDING_MANGA("trending_manga", anime = false),
    TOP_MANGA("top_manga", anime = false),
    GEMS_MANGA("gems_manga", anime = false),
    BECAUSE_WATCHED("because_watched", anime = true),
    BECAUSE_READ("because_read", anime = false),
}

data class ShelfSetting(val shelf: DiscoverShelf, val shown: Boolean)

/**
 * The shelves as [saved] says, in the order saved with a dash in front of the ones that are off. Names it does not
 * know are skipped, and shelves it does not mention are added at the end, so a new shelf shows up after an update.
 */
fun parseShelfSettings(saved: String): List<ShelfSetting> {
    val byId = DiscoverShelf.entries.associateBy { it.id }
    val fromSaved = saved.split(',')
        .map { it.trim() }
        .mapNotNull { entry ->
            val shelf = byId[entry.removePrefix("-")] ?: return@mapNotNull null
            ShelfSetting(shelf, shown = !entry.startsWith("-"))
        }
        .distinctBy { it.shelf }
    val missing = DiscoverShelf.entries
        .filter { shelf -> fromSaved.none { it.shelf == shelf } }
        .map { ShelfSetting(it, shown = true) }
    return fromSaved + missing
}

fun encodeShelfSettings(settings: List<ShelfSetting>): String {
    return settings.joinToString(",") { (if (it.shown) "" else "-") + it.shelf.id }
}

/** The shelves to offer on the anime or manga tab, in the saved order. */
fun shelvesFor(settings: List<ShelfSetting>, anime: Boolean): List<DiscoverShelf> {
    return settings.filter { it.shown && it.shelf.anime == anime }.map { it.shelf }
}

/** [shelf] swapped with the next one before ([by] is -1) or after ([by] is 1) it on the same tab. */
fun List<ShelfSetting>.moved(shelf: DiscoverShelf, by: Int): List<ShelfSetting> {
    val from = indexOfFirst { it.shelf == shelf }
    if (from < 0) return this

    val step = if (by < 0) -1 else 1
    var to = from + step
    while (to in indices && this[to].shelf.anime != shelf.anime) to += step
    if (to !in indices) return this

    return toMutableList().also {
        it[from] = this[to]
        it[to] = this[from]
    }
}

/** [shelf] switched on or off. The last shelf shown on a tab stays on, so a tab is never empty. */
fun List<ShelfSetting>.toggled(shelf: DiscoverShelf): List<ShelfSetting> {
    val current = firstOrNull { it.shelf == shelf } ?: return this
    val lastOnTab = current.shown && count { it.shown && it.shelf.anime == shelf.anime } == 1
    if (lastOnTab) return this

    return map { if (it.shelf == shelf) it.copy(shown = !it.shown) else it }
}
