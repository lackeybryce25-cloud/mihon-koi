package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DiscoverShelfTest {

    @Test
    fun `nothing saved shows every shelf in the usual order`() {
        val settings = parseShelfSettings("")

        settings.map { it.shelf } shouldBe DiscoverShelf.entries
        settings.all { it.shown } shouldBe true
    }

    @Test
    fun `every shelf has its own id`() {
        DiscoverShelf.entries.map { it.id }.distinct().size shouldBe DiscoverShelf.entries.size
    }

    @Test
    fun `saved settings keep their order and which shelves are off`() {
        val saved = "airing,-season,upcoming"
        val settings = parseShelfSettings(saved)

        settings.take(3) shouldBe listOf(
            ShelfSetting(DiscoverShelf.AIRING, shown = true),
            ShelfSetting(DiscoverShelf.SEASON, shown = false),
            ShelfSetting(DiscoverShelf.UPCOMING, shown = true),
        )
        encodeShelfSettings(settings).startsWith(saved) shouldBe true
    }

    @Test
    fun `shelves that were not saved are added at the end and unknown names are skipped`() {
        val settings = parseShelfSettings("upcoming,nonsense,upcoming")

        settings.first() shouldBe ShelfSetting(DiscoverShelf.UPCOMING, shown = true)
        settings.map { it.shelf }.sorted() shouldBe DiscoverShelf.entries.sorted()
    }

    @Test
    fun `encoding and parsing give back the same settings`() {
        val settings = parseShelfSettings("").moved(DiscoverShelf.UPCOMING, by = -1).toggled(DiscoverShelf.AIRING)

        parseShelfSettings(encodeShelfSettings(settings)) shouldBe settings
    }

    @Test
    fun `each tab offers only its own shown shelves in order`() {
        val settings = parseShelfSettings("upcoming,-airing,season")

        shelvesFor(settings, anime = true).take(2) shouldBe listOf(DiscoverShelf.UPCOMING, DiscoverShelf.SEASON)
        shelvesFor(settings, anime = false).all { !it.anime } shouldBe true
        shelvesFor(settings, anime = true).contains(DiscoverShelf.AIRING) shouldBe false
    }

    @Test
    fun `moving swaps with the neighbour on the same tab`() {
        val settings = parseShelfSettings("season,trending_manga,airing,top_manga")

        val down = settings.moved(DiscoverShelf.SEASON, by = 1)
        shelvesFor(down, anime = true).take(2) shouldBe listOf(DiscoverShelf.AIRING, DiscoverShelf.SEASON)
        shelvesFor(down, anime = false).take(2) shouldBe listOf(DiscoverShelf.TRENDING_MANGA, DiscoverShelf.TOP_MANGA)
    }

    @Test
    fun `moving past either end changes nothing`() {
        val settings = parseShelfSettings("")

        settings.moved(settings.first { it.shelf.anime }.shelf, by = -1) shouldBe settings
        settings.moved(settings.last { it.shelf.anime }.shelf, by = 1) shouldBe settings
        settings.moved(settings.first { !it.shelf.anime }.shelf, by = -1) shouldBe settings
        settings.moved(settings.last { !it.shelf.anime }.shelf, by = 1) shouldBe settings
    }

    @Test
    fun `a shelf can be switched off and on again`() {
        val off = parseShelfSettings("").toggled(DiscoverShelf.AIRING)
        off.first { it.shelf == DiscoverShelf.AIRING }.shown shouldBe false

        val on = off.toggled(DiscoverShelf.AIRING)
        on.first { it.shelf == DiscoverShelf.AIRING }.shown shouldBe true
    }

    @Test
    fun `the last shelf shown on a tab cannot be switched off`() {
        val onlyOneEach = parseShelfSettings(
            "season,-airing,-top_anime,-gems_anime,-upcoming,trending_manga,-top_manga,-gems_manga," +
                "-because_watched,-because_read",
        )

        onlyOneEach.toggled(DiscoverShelf.SEASON) shouldBe onlyOneEach
        onlyOneEach.toggled(DiscoverShelf.TRENDING_MANGA) shouldBe onlyOneEach
    }
}
