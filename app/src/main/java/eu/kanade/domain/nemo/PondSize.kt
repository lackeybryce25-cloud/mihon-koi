package eu.kanade.domain.nemo

/**
 * How much of the screen the pond takes. The heights are in dp for the living pond of the Reading category and the
 * aquarium of the other categories, and [decorationCap] is how many decorations fit in that much water.
 */
enum class PondSize(val livingHeightDp: Int, val aquariumHeightDp: Int, val decorationCap: Int) {
    COMPACT(livingHeightDp = 120, aquariumHeightDp = 72, decorationCap = 3),
    HALF(livingHeightDp = 168, aquariumHeightDp = 84, decorationCap = 5),
    FULL(livingHeightDp = 240, aquariumHeightDp = 120, decorationCap = POND_MAX_DECORATIONS),
}
