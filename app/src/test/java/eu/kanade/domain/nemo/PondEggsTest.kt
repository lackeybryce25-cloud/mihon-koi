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
    fun `gives titles their own nods`() {
        val nods = mapOf(
            "MAD" to PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.SIGNAL),
            "VERSUS" to PondEgg(accessory = PondAccessory.CROSSED_SWORDS, aura = PondAura.SPARKLES),
            "Centuria" to PondEgg(accessory = PondAccessory.SHACKLE, aura = PondAura.BUBBLES),
            "PLINIVS" to PondEgg(accessory = PondAccessory.LAUREL, aura = PondAura.ASH),
            "The Skeleton Soldier Failed to Defend the Dungeon" to PondEgg(accessory = PondAccessory.SKULL_HELM),
            "The Greatest Estate Developer" to PondEgg(accessory = PondAccessory.HARD_HAT, aura = PondAura.COINS),
            "The Color of the End - Mission in the Apocalypse" to
                PondEgg(accessory = PondAccessory.GAS_MASK, aura = PondAura.ASH),
            "Slam Dunk" to PondEgg(aura = PondAura.BALL),
            "Eyeshield 21" to PondEgg(accessory = PondAccessory.FOOTBALL_HELMET),
            "Berserk" to PondEgg(accessory = PondAccessory.SWORD, aura = PondAura.FLAMES),
            "Vagabond" to PondEgg(accessory = PondAccessory.SWORD),
            "Dorohedoro" to PondEgg(accessory = PondAccessory.MUSHROOM, aura = PondAura.SPORES),
            "Mushishi" to PondEgg(aura = PondAura.SPORES),
            "Gantz" to PondEgg(accessory = PondAccessory.BLACK_ORB, quirk = PondQuirk.BEAM_IN),
            "Golden Kamuy" to PondEgg(accessory = PondAccessory.GOLD_NUGGET, aura = PondAura.COINS),
            "Land of the Lustrous" to PondEgg(accessory = PondAccessory.CRYSTALS),
            "Chainsaw Man" to PondEgg(accessory = PondAccessory.BLADE_RING),
            "Death Note Short Stories" to PondEgg(accessory = PondAccessory.NOTEBOOK),
            "Ranking of Kings" to PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.SPARKLES),
            "Fool Night" to PondEgg(aura = PondAura.MOON, ghost = true),
            "Ghost in the Shell" to PondEgg(accessory = PondAccessory.ANTENNA, ghost = true),
            "Sousou no Frieren" to PondEgg(accessory = PondAccessory.WITCH_HAT, aura = PondAura.STARS),
            "Gachiakuta" to PondEgg(aura = PondAura.ASH),
            "Lord of Mysteries" to PondEgg(accessory = PondAccessory.MAGNIFIER, aura = PondAura.MOON),
            "DanDaDan" to PondEgg(aura = PondAura.STARS, ghost = true),
            "To Be Hero X" to PondEgg(aura = PondAura.SIGNAL),
            "Zom 100: Bucket List of the Dead" to PondEgg(aura = PondAura.ASH),
            "Jujutsu Kaisen" to PondEgg(accessory = PondAccessory.SUNGLASSES, aura = PondAura.SIGNAL),
            "JJK 0" to PondEgg(accessory = PondAccessory.SUNGLASSES, aura = PondAura.SIGNAL),
            "The Darwin Incident" to PondEgg(accessory = PondAccessory.GRAD_CAP),
            "Hellper" to PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.FLAMES),
            "Apocalypse Hotel" to PondEgg(accessory = PondAccessory.ANTENNA, aura = PondAura.ASH),
            "Clevatess" to PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.FLAMES),
            "Lazarus" to PondEgg(accessory = PondAccessory.HALO, aura = PondAura.NOTES),
            "Porco Rosso" to PondEgg(accessory = PondAccessory.SUNGLASSES),
            "The Tale of the Princess Kaguya" to PondEgg(accessory = PondAccessory.BOW, aura = PondAura.MOON),
            "Ergo Proxy" to
                PondEgg(accessory = PondAccessory.BUNNY_EARS, eye = PondEyeStyle.SHADED, quirk = PondQuirk.PULSE),
            "A Witch's Life in Mongol" to PondEgg(accessory = PondAccessory.OPEN_BOOK, aura = PondAura.STARS),
            "Jaadugar: A Witch in Mongolia" to PondEgg(accessory = PondAccessory.OPEN_BOOK, aura = PondAura.STARS),
            "Blood Wing Hunter" to
                PondEgg(accessory = PondAccessory.BLOOD_WINGS, aura = PondAura.FLAMES, eye = PondEyeStyle.SLIT),
            "Drifting Dragons" to PondEgg(accessory = PondAccessory.HARPOON, aura = PondAura.CLOUDS),
            "Fire Punch" to PondEgg(aura = PondAura.BLAZE, eye = PondEyeStyle.EMBER),
            "Monster" to PondEgg(accessory = PondAccessory.SURGEON_CAP, quirk = PondQuirk.LOOM),
            "The Bugle Call: Song of War" to
                PondEgg(accessory = PondAccessory.BUGLE, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
            "Goodbye, Eri" to PondEgg(accessory = PondAccessory.PHONE, quirk = PondQuirk.EXPLOSION),
            "Look Back" to
                PondEgg(accessory = PondAccessory.PENCIL, aura = PondAura.PANELS, quirk = PondQuirk.LOOK_BACK),
            "Sekiro: No Defeat" to
                PondEgg(accessory = PondAccessory.SHINOBI_SCARF, aura = PondAura.PETALS, quirk = PondQuirk.DEFLECT),
        )

        nods.forEach { (title, expected) -> egg(title) shouldBe expected }
    }

    @Test
    fun `lists each built in nod once by name for the gallery`() {
        PondNods.map { it.first }.distinct() shouldBe PondNods.map { it.first }
        PondNods.first().first shouldBe "One Piece"
        PondNods.all { (_, egg) -> egg.accessory != null || egg.aura != null || egg.ghost } shouldBe true
    }

    @Test
    fun `a title's own nod wins over a general word in it`() {
        egg("Land of the Lustrous").accessory shouldBe PondAccessory.CRYSTALS
        egg("Mad Princess").accessory shouldBe PondAccessory.HORNS
        egg("Madoka").accessory shouldBe null
    }

    @Test
    fun `monster has to be the whole title`() {
        egg("My Monster Secret").accessory shouldBe null
        egg("Monster Hunter").quirk shouldBe null
        egg("Naoki Urasawa's Monster").quirk shouldBe PondQuirk.LOOM
    }

    @Test
    fun `look back has to be the whole title`() {
        egg("Don't Look Back").quirk shouldBe null
    }

    @Test
    fun `every part a user can name has a name of its own`() {
        PondEggNames.distinct() shouldBe PondEggNames
        parseCustomEggs("title = ember").single().second.eye shouldBe PondEyeStyle.EMBER
        parseCustomEggs("title = beam in").single().second.quirk shouldBe PondQuirk.BEAM_IN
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
