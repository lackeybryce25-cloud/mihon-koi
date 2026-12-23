package eu.kanade.presentation.theme

import eu.kanade.domain.nemo.PondPatterns
import eu.kanade.domain.nemo.PondSpecies
import eu.kanade.domain.nemo.PondStage
import eu.kanade.domain.nemo.PondTails
import eu.kanade.domain.nemo.parsePondPack
import eu.kanade.domain.nemo.pondSpecFor
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondCatalogTest {

    @Test
    fun `has a drawing for every species, tail and pattern a fish can have`() {
        (PondSpecies.all + PondSpecies.special).forEach { species ->
            PondCatalog.hasSpecies(species) shouldBe true
            PondSpecies.tailsOf(species).forEach { tail -> PondCatalog.hasTail(tail) shouldBe true }
            PondSpecies.patternsOf(species).filterNot { it == PondPatterns.NONE }.forEach { pattern ->
                patternShapes(pattern, seed = 7L, art = PondCatalog.artFor(species)).isNotEmpty() shouldBe true
            }
        }
        PondTails.all.forEach { tail -> PondCatalog.hasTail(tail) shouldBe true }
    }

    @Test
    fun `does not claim a drawing for a part it lacks`() {
        PondCatalog.hasSpecies("body.missing") shouldBe false
        PondCatalog.hasTail("tail.missing") shouldBe false
        patternShapes(PondPatterns.NONE, seed = 7L, art = PondCatalog.artFor(PondSpecies.KOI)) shouldBe emptyList()
    }

    @Test
    fun `keeps every fish inside its box at every stage`() {
        val byChance = (1L..300L).map { id -> pondSpecFor(id) }
        val byNod = PondSpecies.special.flatMap { species -> (1L..50L).map { id -> pondSpecFor(id, species) } }
        val packText = checkNotNull(javaClass.getResource("/nod-packs/koi-pack-1.json")).readText()
        val byPack = parsePondPack(packText).file.fish.flatMap { (name, drawing) ->
            (1L..50L).map { id -> pondSpecFor(id, name, drawing) }
        }
        val fish = (byChance + byNod + byPack).flatMap { spec -> PondStage.entries.map { stage -> spec to stage } }
        fish.forEach { (spec, stage) ->
            val art = spec.drawing?.toArt() ?: PondCatalog.artFor(spec.species)
            val geometry = PondFishGeometry(
                art = art,
                traits = spec.traits.at(stage),
                tail = PondCatalog.tailFor(spec.tail),
                extras = if (stage == PondStage.ELDER) whiskersAt(art.mouth) else emptyList(),
            )
            val left = geometry.offset.x + geometry.extent.left * geometry.fit
            val top = geometry.offset.y + geometry.extent.top * geometry.fit
            val right = geometry.offset.x + geometry.extent.right * geometry.fit
            val bottom = geometry.offset.y + geometry.extent.bottom * geometry.fit

            (left >= 0f && top >= 0f && right <= POND_FISH_WIDTH && bottom <= POND_FISH_HEIGHT) shouldBe true
        }
    }

    @Test
    fun `reads the size of a path from its points`() {
        val bounds = pathBounds("M-4,-3 L14,-16 C10,0 10,6 14,16 Z")

        bounds.left shouldBe -4f
        bounds.top shouldBe -16f
        bounds.right shouldBe 14f
        bounds.bottom shouldBe 16f
    }
}
