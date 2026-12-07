package eu.kanade.domain.nemo

/**
 * The fish that go for a pellet, as positions in [distances], which are how far each fish sits from it.
 *
 * The nearest always goes, and the second nearest joins when it is almost as close, so a pellet dropped between two
 * fish is shared and one dropped next to a single fish is not.
 */
fun fishForFood(distances: List<Float>): List<Int> {
    if (distances.isEmpty()) return emptyList()

    val nearestFirst = distances.indices.sortedBy { distances[it] }
    val nearest = nearestFirst.first()
    val second = nearestFirst.getOrNull(1) ?: return listOf(nearest)

    val closeEnough = distances[second] <= distances[nearest] * SECOND_FISH_RATIO + SECOND_FISH_SLACK
    return if (closeEnough) listOf(nearest, second) else listOf(nearest)
}

/** How far down a pellet that sinks from [startY] to [floor] over [sinkMillis] has got after [elapsedMillis]. */
fun foodHeightAt(startY: Float, floor: Float, elapsedMillis: Int, sinkMillis: Int): Float {
    val sunk = (elapsedMillis.toFloat() / sinkMillis).coerceIn(0f, 1f)
    return startY + (floor - startY) * sunk
}

private const val SECOND_FISH_RATIO = 1.5f
private const val SECOND_FISH_SLACK = 24f
