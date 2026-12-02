package eu.kanade.domain.track.model

object TitleMatcher {

    /** Close enough to add without asking. */
    const val CONFIDENT = 0.9

    /** Worth showing as a suggestion. */
    const val POSSIBLE = 0.6

    /** How well [candidate] fits the best of [names], from 0 to 1. */
    fun score(names: List<String>, candidate: String): Double {
        val target = normalize(candidate)
        return names.maxOfOrNull { similarity(normalize(it), target) } ?: 0.0
    }

    internal fun normalize(title: String): String = title.lowercase().filter { it.isLetterOrDigit() }

    /** Sørensen–Dice coefficient over letter pairs. */
    private fun similarity(a: String, b: String): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        if (a == b) return 1.0
        if (a.length < 2 || b.length < 2) return 0.0

        val pairsOfA = a.windowed(2).groupingBy { it }.eachCount()
        val pairsOfB = b.windowed(2).groupingBy { it }.eachCount()
        val shared = pairsOfA.entries.sumOf { (pair, count) -> minOf(count, pairsOfB[pair] ?: 0) }
        return 2.0 * shared / ((a.length - 1) + (b.length - 1))
    }
}
