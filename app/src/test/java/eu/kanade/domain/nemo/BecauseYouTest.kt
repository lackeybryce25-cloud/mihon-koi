package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverItem
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class BecauseYouTest {

    private val frieren = BecauseSeed(1, "Frieren")
    private val berserk = BecauseSeed(2, "Berserk")

    private fun item(mediaId: Long, onList: Boolean = false) = AnilistDiscoverItem(
        mediaId = mediaId,
        title = "Title $mediaId",
        coverUrl = null,
        averageScore = null,
        genres = emptyList(),
        onList = onList,
    )

    private fun recommendation(seed: BecauseSeed, mediaId: Long, rating: Int, onList: Boolean = false) =
        BecauseRecommendation(seedId = seed.mediaId, rating = rating, item = item(mediaId, onList))

    @Test
    fun `a title more seeds recommend comes before a higher rated one`() {
        val ranked = rankBecauseYou(
            seeds = listOf(frieren, berserk),
            recommendations = listOf(
                recommendation(frieren, 10, rating = 500),
                recommendation(frieren, 11, rating = 20),
                recommendation(berserk, 11, rating = 30),
            ),
            excluded = emptySet(),
        )

        ranked.map { it.mediaId } shouldBe listOf(11L, 10L)
    }

    @Test
    fun `titles with as many seeds go by their total rating`() {
        val ranked = rankBecauseYou(
            seeds = listOf(frieren),
            recommendations = listOf(recommendation(frieren, 10, rating = 5), recommendation(frieren, 11, rating = 50)),
            excluded = emptySet(),
        )

        ranked.map { it.mediaId } shouldBe listOf(11L, 10L)
    }

    @Test
    fun `ties keep the order they came in`() {
        val ranked = rankBecauseYou(
            seeds = listOf(frieren),
            recommendations = listOf(recommendation(frieren, 12, rating = 7), recommendation(frieren, 10, rating = 7)),
            excluded = emptySet(),
        )

        ranked.map { it.mediaId } shouldBe listOf(12L, 10L)
    }

    @Test
    fun `seeds, titles on the list and excluded titles never show up`() {
        val ranked = rankBecauseYou(
            seeds = listOf(frieren, berserk),
            recommendations = listOf(
                recommendation(frieren, berserk.mediaId, rating = 100),
                recommendation(frieren, 20, rating = 100, onList = true),
                recommendation(frieren, 21, rating = 100),
                recommendation(frieren, 22, rating = 1),
            ),
            excluded = setOf(21L),
        )

        ranked.map { it.mediaId } shouldBe listOf(22L)
    }

    @Test
    fun `each title is said to be like the seed that recommends it most`() {
        val ranked = rankBecauseYou(
            seeds = listOf(frieren, berserk),
            recommendations = listOf(recommendation(frieren, 10, rating = 3), recommendation(berserk, 10, rating = 9)),
            excluded = emptySet(),
        )

        ranked.single().because shouldBe "Berserk"
    }

    @Test
    fun `no seeds give no titles`() {
        rankBecauseYou(emptyList(), listOf(recommendation(frieren, 10, rating = 5)), emptySet()) shouldBe emptyList()
    }

    @Test
    fun `seeds take a few of each kind without repeats`() {
        val scored = (1L..5L).map { BecauseSeed(it, "Scored $it") }
        val recent = listOf(BecauseSeed(2, "Scored 2"), BecauseSeed(8, "Recent 8"), BecauseSeed(9, "Recent 9"))

        becauseSeeds(scored, recent).map { it.mediaId } shouldBe listOf(1L, 2L, 3L, 8L, 9L)
    }
}
