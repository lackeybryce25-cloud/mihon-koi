package eu.kanade.domain.nemo

import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverItem
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import kotlin.random.Random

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
    fun `a recommendation that was voted down is left out`() {
        val ranked = rankBecauseYou(
            seeds = listOf(frieren),
            recommendations = listOf(recommendation(frieren, 10, rating = -4), recommendation(frieren, 11, rating = 0)),
            excluded = emptySet(),
        )

        ranked.map { it.mediaId } shouldBe listOf(11L)
    }

    @Test
    fun `seeds take a few of each kind without repeats`() {
        val scored = (1L..20L).map { BecauseSeed(it, "Scored $it") }
        // The first is top scored too
        val recent = listOf(1L, 31L, 32L, 33L).map { BecauseSeed(it, "Recent $it") }

        repeat(50) { round ->
            val ids = becauseSeeds(scored, recent, Random(round)).map { it.mediaId }

            ids.distinct() shouldBe ids
            ids.size shouldBe 6
            ids.take(3).all { it in 1L..12L } shouldBe true
            ids.drop(3).all { it == 1L || it in 31L..33L } shouldBe true
        }
    }

    @Test
    fun `other rounds use other top scored titles`() {
        val scored = (1L..20L).map { BecauseSeed(it, "Scored $it") }

        val used = (0..50).flatMap { round -> becauseSeeds(scored, emptyList(), Random(round)) }.distinct()

        used.size shouldBe 12
    }

    @Test
    fun `few titles are all used`() {
        becauseSeeds(listOf(frieren), listOf(berserk), Random(1)) shouldBe listOf(frieren, berserk)
    }
}
