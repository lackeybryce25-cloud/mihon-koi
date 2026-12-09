package eu.kanade.domain.nemo

import tachiyomi.domain.category.model.Category

/** The most fish that leave one pond in one go, so a sync that finishes many titles at once stays a short send-off. */
const val MAX_FAREWELLS = 3

/**
 * Whether a title whose categories are now [categories] has moved out of the category [from] and into [to].
 *
 * A title that is in neither, or that is still in [from] because it only dropped out of a filter or the pond's room,
 * has not moved.
 */
fun hasMovedBetween(categories: List<Category>, from: Long, to: String): Boolean {
    val stillThere = categories.any { it.id == from }
    val arrived = categories.any { it.name.trim().equals(to.trim(), ignoreCase = true) }
    return !stillThere && arrived
}

/**
 * Which of the [shownBefore] titles say goodbye: the ones that [moved] since and have not already said goodbye in this
 * session, in the order they were shown and at most [MAX_FAREWELLS] of them.
 */
fun farewellsFor(shownBefore: List<Long>, moved: Set<Long>, alreadySaid: Set<Long>): List<Long> {
    return shownBefore
        .filter { it in moved && it !in alreadySaid }
        .distinct()
        .take(MAX_FAREWELLS)
}

/** A fish for a title that was just finished, which is clearly a trophy and is never neglected. */
fun PondFish.asFinished(newest: Boolean): PondFish {
    val aura = egg.aura ?: PondAura.SPARKLES
    val accessory = egg.accessory ?: if (newest) PondAccessory.CROWN else null
    return copy(
        caughtUp = true,
        resting = false,
        egg = egg.copy(accessory = accessory, aura = aura),
    )
}
