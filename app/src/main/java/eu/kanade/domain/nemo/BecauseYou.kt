package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverItem

/** A title the user scored highly or read lately, that Because you read or watched recommends from. */
data class BecauseSeed(val mediaId: Long, val title: String)

/** The user's [topScored] titles on AniList, and the ones they updated most [recent]ly when that was asked for. */
data class BecauseSeedLists(val topScored: List<BecauseSeed>, val recent: List<BecauseSeed>)

/** [item], which AniList's users recommend next to the seed [seedId] with a total [rating]. */
data class BecauseRecommendation(val seedId: Long, val rating: Int, val item: AnilistDiscoverItem)

/** The first few of [topScored] and of [recent], without repeats, so both kinds of seed are always used. */
fun becauseSeeds(topScored: List<BecauseSeed>, recent: List<BecauseSeed>): List<BecauseSeed> {
    return (topScored.take(SEEDS_OF_EACH) + recent.take(SEEDS_OF_EACH)).distinctBy { it.mediaId }
}

/**
 * The titles [recommendations] point to, each said to be like the seed that recommends it most strongly. The ones
 * more seeds share come first, then the ones with the higher total rating, then as they came. Seeds, titles on the
 * user's list and [excluded] ones, like those in the library, are left out.
 */
fun rankBecauseYou(
    seeds: List<BecauseSeed>,
    recommendations: List<BecauseRecommendation>,
    excluded: Set<Long>,
): List<AnilistDiscoverItem> {
    val seedsById = seeds.associateBy { it.mediaId }
    return recommendations
        .filter { it.seedId in seedsById && it.item.mediaId !in seedsById }
        .filter { !it.item.onList && it.item.mediaId !in excluded }
        .groupBy { it.item.mediaId }
        .values
        .sortedWith(
            compareByDescending<List<BecauseRecommendation>> { group -> group.distinctBy { it.seedId }.size }
                .thenByDescending { group -> group.sumOf { it.rating.coerceAtLeast(0) } },
        )
        .map { group ->
            val strongest = group.maxBy { it.rating }
            strongest.item.copy(because = seedsById.getValue(strongest.seedId).title)
        }
}

private const val SEEDS_OF_EACH = 3
