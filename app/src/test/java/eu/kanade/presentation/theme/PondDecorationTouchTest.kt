package eu.kanade.presentation.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import eu.kanade.domain.nemo.PondDecoration
import eu.kanade.domain.nemo.PondDecorationDensity
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondDecorationTouchTest {

    private val phone = Size(width = 360f, height = 200f)

    private fun place(vararg decorations: PondDecoration, held: HeldDecoration? = null) = placeDecorations(
        shown = ShownDecorations(decorations.toList(), PondDecorationDensity.NORMAL),
        heightShare = LIVING_POND_DECORATION_SHARE,
        size = phone,
        density = 1f,
        held = held,
    )

    @Test
    fun `a touch on a decoration finds it and one on open water finds none`() {
        val placed = place(PondDecoration.LANTERN, PondDecoration.SUNKEN_SHIP)

        placed.forEach { it.bounds.isEmpty shouldBe false }
        placed.forEach { placed.decorationAt(it.bounds.center, reach = 8f) shouldBe it }
        placed.decorationAt(Offset(180f, 100f), reach = 8f) shouldBe null
    }

    @Test
    fun `every decoration can be touched inside the pond`() {
        PondDecoration.entries.forEach { decoration ->
            val center = place(decoration).single().bounds.center

            (center.x in 0f..phone.width && center.y in 0f..phone.height) shouldBe true
        }
    }

    @Test
    fun `the nearest of two that overlap is found`() {
        val placed = place(PondDecoration.LILY_PAD, PondDecoration.TREASURE_CHEST, PondDecoration.SUNKEN_SHIP)
        val chest = placed.single { it.spot.decoration == PondDecoration.TREASURE_CHEST }

        placed.decorationAt(chest.bounds.center, reach = 40f) shouldBe chest
    }

    @Test
    fun `a held decoration is where it is held and the others stay`() {
        val still = place(PondDecoration.LANTERN, PondDecoration.CORAL)
        val lantern = still.first()

        val moving = place(
            PondDecoration.LANTERN,
            PondDecoration.CORAL,
            held = HeldDecoration(lantern.spot.key, x = 0.5f),
        )

        moving.first().anchor.x shouldBe (180f plusOrMinus 0.01f)
        moving.first().anchor.y shouldBe lantern.anchor.y
        moving.last() shouldBe still.last()
    }
}
