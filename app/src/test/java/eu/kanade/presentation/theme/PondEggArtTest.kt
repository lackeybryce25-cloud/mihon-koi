package eu.kanade.presentation.theme

import eu.kanade.domain.nemo.PondAccessory
import eu.kanade.domain.nemo.PondQuirk
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondEggArtTest {

    @Test
    fun `has a drawing for every item`() {
        PondItemArt.keys shouldBe PondAccessory.entries.toSet()
        PondItemArt.values.all { it.parts.isNotEmpty() } shouldBe true
    }

    @Test
    fun `every quirk starts and ends with the fish in its place`() {
        PondQuirk.entries.forEach { quirk ->
            listOf(0f, 1f).forEach { time ->
                val motion = quirkMotion(quirk, time)

                motion.dx shouldBe (0f plusOrMinus 0.01f)
                motion.dy shouldBe (0f plusOrMinus 0.01f)
                motion.scaleX shouldBe (1f plusOrMinus 0.01f)
                motion.scaleY shouldBe (1f plusOrMinus 0.01f)
                motion.rotation % 360f shouldBe (0f plusOrMinus 0.01f)
            }
        }
    }
}
