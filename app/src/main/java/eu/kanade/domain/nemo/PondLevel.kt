package eu.kanade.domain.nemo

/** The lifetime chapters read that each pond level asks for, from level 1 up. They slow down, then stay steady. */
internal val PondLevelChapters = listOf(
    0, 25, 100, 200, 400, 650, 1000, 1450, 1950, 2500, 3000, 3500, 4000, 4500, 5000,
)

/** The most decorations drawn at once, newest first, so the pond stays light. */
const val POND_MAX_DECORATIONS = 6

val PondMaxLevel: Int = PondLevelChapters.size

/**
 * A decoration of the pond, drawn once the pond reaches [unlockLevel]. [slot] is where it sits across the pond, from 0
 * to 1, which is fixed so the pond looks the same each time and no decoration moves when another is hidden. One
 * that is [onSurface] floats at the water line and the rest stand on the floor. The entries stay in the order of their
 * unlock levels, since the newest are the ones that win a place in a small pond.
 */
enum class PondDecoration(val unlockLevel: Int, val slot: Float, val onSurface: Boolean = false) {
    PEBBLES(unlockLevel = 1, slot = 0.29f),
    SEAWEED(unlockLevel = 2, slot = 0.17f),
    DRIFTWOOD(unlockLevel = 3, slot = 0.92f),
    LILY_PAD(unlockLevel = 4, slot = 0.66f, onSurface = true),
    LOTUS(unlockLevel = 5, slot = 0.31f, onSurface = true),
    ROCK_ARCH(unlockLevel = 6, slot = 0.42f),
    TREASURE_CHEST(unlockLevel = 8, slot = 0.68f),
    CORAL(unlockLevel = 9, slot = 0.56f),
    LANTERN(unlockLevel = 12, slot = 0.07f),
    SUNKEN_SHIP(unlockLevel = 15, slot = 0.80f),
}

/** The level that [chaptersRead] reaches, from 1. */
fun pondLevelFor(chaptersRead: Int): Int = PondLevelChapters.count { it <= chaptersRead }.coerceAtLeast(1)

/** The level to show: what the chapters give, or the [highest] level reached before when that is more. */
fun pondLevelToShow(chaptersRead: Int, highest: Int): Int {
    return maxOf(pondLevelFor(chaptersRead), highest).coerceIn(1, PondMaxLevel)
}

/** The chapters the next level asks for, or null at the top level. */
fun chaptersForNextLevel(level: Int): Int? = PondLevelChapters.getOrNull(level)

/** The decorations to draw at [level]: the unlocked ones that are not in [hidden], the newest [cap] of them. */
fun decorationsToDraw(level: Int, hidden: Set<String>, cap: Int = POND_MAX_DECORATIONS): List<PondDecoration> {
    return PondDecoration.entries
        .filter { it.unlockLevel <= level && it.name !in hidden }
        .takeLast(cap)
}
