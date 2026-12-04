package eu.kanade.presentation.theme

import eu.kanade.domain.nemo.PondSpecies
import eu.kanade.domain.nemo.pondSpecFor
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondCatalogTest {

    @Test
    fun `has a drawing for every species a fish can have`() {
        PondSpecies.all.forEach { species -> PondCatalog.has(species) shouldBe true }
    }

    @Test
    fun `draws the species of every fish from the catalog`() {
        val ids = listOf(0L, 1L, -1L, Long.MAX_VALUE, Long.MIN_VALUE)

        ids.forEach { id -> PondCatalog.has(pondSpecFor(id).species) shouldBe true }
    }

    @Test
    fun `does not claim a drawing for a species it lacks`() {
        PondCatalog.has("body.missing") shouldBe false
    }
}
