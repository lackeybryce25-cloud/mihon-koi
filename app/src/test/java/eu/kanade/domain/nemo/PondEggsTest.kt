package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import java.time.LocalDate

class PondEggsTest {

    private val ordinaryDay = PondMoment(today = LocalDate.of(2026, 6, 10), hour = 14, streak = 0)

    private fun egg(
        title: String,
        genres: List<String> = emptyList(),
        readCount: Long = 10,
        addedOn: LocalDate? = null,
        moment: PondMoment = ordinaryDay,
        custom: String = "",
    ) = pondEggFor(title, genres, readCount, addedOn, moment, parseCustomEggs(custom))

    @Test
    fun `gives one piece its straw hat`() {
        egg("One Piece").accessory shouldBe PondAccessory.STRAW_HAT
    }

    @Test
    fun `matches whole words only`() {
        egg("Catch Me").accessory shouldBe null
        egg("The Cat Returns").accessory shouldBe PondAccessory.CAT_EARS
    }

    @Test
    fun `takes an accessory and an aura from different words`() {
        val result = egg("The Dragon King")

        result.accessory shouldBe PondAccessory.CROWN
        result.aura shouldBe PondAura.FLAMES
    }

    @Test
    fun `falls back to the genres`() {
        egg("Plain Title", genres = listOf("Romance")).aura shouldBe PondAura.HEARTS
        egg("Plain Title", genres = listOf("Horror")).ghost shouldBe true
    }

    @Test
    fun `lets the user's own eggs win`() {
        egg("One Piece", custom = "one piece = crown").accessory shouldBe PondAccessory.CROWN
        egg("Berserk", custom = "berserk=flames, monster = ghost").aura shouldBe PondAura.FLAMES
    }

    @Test
    fun `skips own eggs that do not read`() {
        parseCustomEggs("nothing, = crown, title = not a hat").size shouldBe 0
        parseCustomEggs("Title = Party Hat").single().second.accessory shouldBe PondAccessory.PARTY_HAT
    }

    @Test
    fun `dresses up for the season`() {
        val december = ordinaryDay.copy(today = LocalDate.of(2026, 12, 20))
        val result = egg("Plain Title", moment = december)

        result.accessory shouldBe PondAccessory.SANTA_HAT
        result.aura shouldBe PondAura.SNOW
        egg("One Piece", moment = december).accessory shouldBe PondAccessory.STRAW_HAT
    }

    @Test
    fun `celebrates milestones and anniversaries`() {
        egg("Plain Title", readCount = 101).accessory shouldBe PondAccessory.PARTY_HAT
        egg("Plain Title", readCount = 120).accessory shouldBe null
        egg("Plain Title", addedOn = LocalDate.of(2024, 6, 10)).accessory shouldBe PondAccessory.PARTY_HAT
        egg("Plain Title", addedOn = LocalDate.of(2026, 6, 10)).accessory shouldBe null
    }

    @Test
    fun `knows late nights, streaks and odd days`() {
        egg("Plain Title", moment = ordinaryDay.copy(hour = 2)).accessory shouldBe PondAccessory.SLEEP_CAP
        egg("Plain Title", moment = ordinaryDay.copy(streak = 7)).aura shouldBe PondAura.SPARKLES
        egg("Plain Title", moment = ordinaryDay.copy(today = LocalDate.of(2026, 2, 13))).ghost shouldBe true
        ordinaryDay.copy(today = LocalDate.of(2026, 4, 1)).isUpsideDownDay shouldBe true
    }
}
