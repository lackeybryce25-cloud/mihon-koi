package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DiscoverFiltersTest {

    @Test
    fun `no filters is not active and saves as nothing`() {
        val none = DiscoverFilters()

        none.isActive shouldBe false
        none.activeCount shouldBe 0
        none.encode() shouldBe ""
    }

    @Test
    fun `a sort on its own changes the results but is not counted as a filter`() {
        val sorted = DiscoverFilters(sort = DiscoverSort.SCORE)

        sorted.isActive shouldBe true
        sorted.activeCount shouldBe 0
    }

    @Test
    fun `the two years count as one filter`() {
        DiscoverFilters(yearFrom = 2010).activeCount shouldBe 1
        DiscoverFilters(yearFrom = 2010, yearTo = 2020).activeCount shouldBe 1
        val many = DiscoverFilters(genre = "Action", format = DiscoverFormat.TV, yearTo = 2020, minScore = 70)
        many.activeCount shouldBe 4
    }

    @Test
    fun `every option survives being saved and read again`() {
        val every = DiscoverFilters(
            genre = "Slice of Life",
            format = DiscoverFormat.MOVIE,
            status = DiscoverStatus.FINISHED,
            yearFrom = 2005,
            yearTo = 2015,
            minScore = 80,
            sort = DiscoverSort.NEWEST,
        )

        DiscoverFilters.parse(every.encode(), anime = true) shouldBe every
    }

    @Test
    fun `a range given backwards is put in order`() {
        val backwards = DiscoverFilters(yearFrom = 2020, yearTo = 2010).normalized()

        backwards.yearFrom shouldBe 2010
        backwards.yearTo shouldBe 2020
    }

    @Test
    fun `years and the score are held inside their range`() {
        val wild = DiscoverFilters(yearFrom = 10, yearTo = 99_999, minScore = 500).normalized()

        wild.yearFrom shouldBe 1900
        wild.yearTo shouldBe 2100
        wild.minScore shouldBe 100
    }

    @Test
    fun `one year on its own is a range of that year`() {
        val filters = DiscoverFilters(yearFrom = 2019, yearTo = 2019)

        filters.startedAfter() shouldBe 20_181_231
        filters.startedBefore() shouldBe 20_200_101
    }

    @Test
    fun `a missing year has no date`() {
        DiscoverFilters().startedAfter() shouldBe null
        DiscoverFilters().startedBefore() shouldBe null
        DiscoverFilters(yearFrom = 2000).startedBefore() shouldBe null
    }

    @Test
    fun `saved text that is wrong or unknown is left out instead of crashing`() {
        val saved = "genre=Nonsense;format=TV;status=??;from=abc;to=;score=x;sort=up;junk"
        val parsed = DiscoverFilters.parse(saved, anime = false)

        parsed shouldBe DiscoverFilters()
    }

    @Test
    fun `a format from the other tab is dropped`() {
        val saved = DiscoverFilters(format = DiscoverFormat.TV).encode()

        DiscoverFilters.parse(saved, anime = false).format shouldBe null
        DiscoverFilters.parse(saved, anime = true).format shouldBe DiscoverFormat.TV
    }

    @Test
    fun `a saved range that is backwards is read in order`() {
        val parsed = DiscoverFilters.parse("from=2020;to=2010", anime = true)

        parsed.yearFrom shouldBe 2010
        parsed.yearTo shouldBe 2020
    }

    @Test
    fun `the formats of each tab are separate and every format has its own id`() {
        DiscoverFormat.entries.map { it.id }.distinct().size shouldBe DiscoverFormat.entries.size
        DiscoverFormat.entries.any { it.anime } shouldBe true
        DiscoverFormat.entries.any { !it.anime } shouldBe true
    }
}
