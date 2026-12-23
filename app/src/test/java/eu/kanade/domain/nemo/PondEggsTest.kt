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
    ) = pondEggFor(title, genres, readCount, addedOn, moment, CustomEggs(own = parseCustomEggs(custom)))

    @Test
    fun `gives one piece its straw hat`() {
        egg("One Piece").accessory shouldBe PondAccessory.STRAW_HAT
    }

    @Test
    fun `gives titles their own nods`() {
        val nods = mapOf(
            "One Piece" to PondEgg(
                species = PondSpecies.SHIPFISH,
                accessory = PondAccessory.STRAW_HAT,
                aura = PondAura.COINS,
                quirk = PondQuirk.STRETCH,
            ),
            "MAD" to PondEgg(
                species = PondSpecies.INVADERFISH,
                accessory = PondAccessory.RADIO,
                aura = PondAura.SIGNAL,
                quirk = PondQuirk.MUTATE,
            ),
            "VERSUS" to PondEgg(
                species = PondSpecies.CHIMERA,
                accessory = PondAccessory.CROSSED_SWORDS,
                aura = PondAura.PORTAL,
                quirk = PondQuirk.RIVALS,
            ),
            "Centuria" to PondEgg(
                species = PondSpecies.KRAKENFISH,
                accessory = PondAccessory.SHACKLE,
                aura = PondAura.WISPS,
                quirk = PondQuirk.SOULS,
            ),
            "PLINIVS" to PondEgg(
                species = PondSpecies.VOLCANOFISH,
                accessory = PondAccessory.LAUREL,
                aura = PondAura.ASH,
                quirk = PondQuirk.ERUPT,
            ),
            "Gon" to PondEgg(
                species = PondSpecies.DINOFISH,
                accessory = PondAccessory.MEAT,
                aura = PondAura.LEAVES,
                quirk = PondQuirk.STOMP,
            ),
            "The Skeleton Soldier Failed to Defend the Dungeon" to
                PondEgg(accessory = PondAccessory.SKULL_HELM, quirk = PondQuirk.REWIND),
            "The Greatest Estate Developer" to PondEgg(accessory = PondAccessory.HARD_HAT, aura = PondAura.COINS),
            "The Color of the End - Mission in the Apocalypse" to PondEgg(
                species = PondSpecies.RUINFISH,
                accessory = PondAccessory.GAS_MASK,
                aura = PondAura.ASH,
                quirk = PondQuirk.RECOLOR,
            ),
            "Slam Dunk" to PondEgg(aura = PondAura.BASKETBALL),
            "Eyeshield 21" to PondEgg(accessory = PondAccessory.FOOTBALL_HELMET, quirk = PondQuirk.DASH),
            "Berserk" to PondEgg(accessory = PondAccessory.GREATSWORD, aura = PondAura.FLAMES, quirk = PondQuirk.EYES),
            "Vagabond" to PondEgg(accessory = PondAccessory.KATANA, aura = PondAura.LEAVES, quirk = PondQuirk.SLASH),
            "Dorohedoro" to
                PondEgg(species = PondSpecies.GAR, accessory = PondAccessory.MUSHROOM, aura = PondAura.SMOKE),
            "Mushishi" to PondEgg(accessory = PondAccessory.MEDICINE_BOX, aura = PondAura.MUSHI),
            "Gantz" to PondEgg(accessory = PondAccessory.BLACK_ORB, quirk = PondQuirk.BEAM_IN),
            "Golden Kamuy" to
                PondEgg(accessory = PondAccessory.GOLD_NUGGET, aura = PondAura.SNOW, quirk = PondQuirk.SHINE),
            "Land of the Lustrous" to
                PondEgg(species = PondSpecies.GEMFISH, accessory = PondAccessory.CRYSTALS, quirk = PondQuirk.SHINE),
            "Chainsaw Man" to
                PondEgg(species = PondSpecies.SAWFISH, accessory = PondAccessory.PULL_CORD, quirk = PondQuirk.REV),
            "Death Note" to PondEgg(accessory = PondAccessory.NOTEBOOK, aura = PondAura.APPLE, quirk = PondQuirk.CLOCK),
            "Death Note Short Stories" to
                PondEgg(accessory = PondAccessory.NOTEBOOK, aura = PondAura.APPLE, quirk = PondQuirk.CLOCK),
            "Ranking Of Kings" to
                PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.SPARKLES, quirk = PondQuirk.LOOM),
            "Fool Night" to PondEgg(accessory = PondAccessory.SPROUT, aura = PondAura.MOON, quirk = PondQuirk.BLOOM),
            "Ghost in the Shell" to PondEgg(accessory = PondAccessory.CABLES, ghost = true, quirk = PondQuirk.CLOAK),
            "Sousou no Frieren" to
                PondEgg(accessory = PondAccessory.MAGE_STAFF, aura = PondAura.FLOWERS, quirk = PondQuirk.BLOOM),
            "Gachiakuta" to PondEgg(accessory = PondAccessory.SPRAY_CAN, aura = PondAura.ASH, quirk = PondQuirk.SPLAT),
            "Lord Of Mysteries" to
                PondEgg(accessory = PondAccessory.TOP_HAT, aura = PondAura.RED_MOON, quirk = PondQuirk.EYES),
            "DanDaDan" to PondEgg(accessory = PondAccessory.GLASSES, aura = PondAura.SAUCER, ghost = true),
            "To Be Hero X" to
                PondEgg(accessory = PondAccessory.HERO_CAPE, aura = PondAura.SPARKLES, quirk = PondQuirk.SHINE),
            "Zom 100: Bucket List of the Dead" to
                PondEgg(accessory = PondAccessory.CHECKLIST, aura = PondAura.CONFETTI, quirk = PondQuirk.SPLAT),
            "Jujutsu Kaisen" to PondEgg(accessory = PondAccessory.SUNGLASSES, quirk = PondQuirk.HOLLOW),
            "JJK 0" to PondEgg(accessory = PondAccessory.SUNGLASSES, quirk = PondQuirk.HOLLOW),
            "The Darwin Incident" to
                PondEgg(species = PondSpecies.APEFISH, accessory = PondAccessory.GRAD_CAP, aura = PondAura.LEAVES),
            "Hellper" to PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.FLAMES, quirk = PondQuirk.PUNCH),
            "Apocalypse Hotel" to PondEgg(accessory = PondAccessory.BELLHOP_CAP, aura = PondAura.LEAVES),
            "Clevatess" to PondEgg(
                accessory = PondAccessory.CROWN,
                aura = PondAura.FLAMES,
                eye = PondEyeStyle.SLIT,
                quirk = PondQuirk.LOOM,
            ),
            "Lazarus" to PondEgg(accessory = PondAccessory.HALO, aura = PondAura.NOTES, quirk = PondQuirk.PULSE),
            "Porco Rosso" to PondEgg(
                species = PondSpecies.FLYING_FISH,
                accessory = PondAccessory.SUNGLASSES,
                aura = PondAura.CLOUDS,
            ),
            "Kaguya-sama: Love Is War" to PondEgg(accessory = PondAccessory.BOW, aura = PondAura.HEARTS),
            "The Tale of the Princess Kaguya" to
                PondEgg(accessory = PondAccessory.BAMBOO, aura = PondAura.MOON, quirk = PondQuirk.SHINE),
            "Ergo Proxy" to
                PondEgg(accessory = PondAccessory.BUNNY_EARS, eye = PondEyeStyle.SHADED, quirk = PondQuirk.PULSE),
            "A Witch's Life in Mongol" to PondEgg(accessory = PondAccessory.OPEN_BOOK, aura = PondAura.STARS),
            "Jaadugar: A Witch in Mongolia" to PondEgg(accessory = PondAccessory.OPEN_BOOK, aura = PondAura.STARS),
            "Blood Wing Hunter" to
                PondEgg(accessory = PondAccessory.BLOOD_WINGS, aura = PondAura.FLAMES, eye = PondEyeStyle.SLIT),
            "Drifting Dragons" to PondEgg(accessory = PondAccessory.HARPOON, aura = PondAura.CLOUDS),
            "Fire Punch" to PondEgg(aura = PondAura.BLAZE, eye = PondEyeStyle.EMBER, quirk = PondQuirk.PUNCH),
            "The Bugle Call: Song of War" to
                PondEgg(accessory = PondAccessory.BUGLE, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
            "Sekiro: No Defeat" to
                PondEgg(accessory = PondAccessory.SHINOBI_SCARF, aura = PondAura.PETALS, quirk = PondQuirk.DEFLECT),
            "Goodbye, Eri" to PondEgg(accessory = PondAccessory.PHONE, quirk = PondQuirk.EXPLOSION),
            "Look Back" to
                PondEgg(accessory = PondAccessory.PENCIL, aura = PondAura.PANELS, quirk = PondQuirk.LOOK_BACK),
            "Alien Headbutt" to PondEgg(
                species = PondSpecies.BUMPHEAD,
                accessory = PondAccessory.ALIEN_ANTENNAE,
                aura = PondAura.SAUCER,
                quirk = PondQuirk.HEADBUTT,
            ),
            "An Extremely Attractive Gorilla" to PondEgg(
                species = PondSpecies.APEFISH,
                accessory = PondAccessory.ROSE,
                aura = PondAura.SPARKLES,
                quirk = PondQuirk.SHINE,
            ),
            "Ayashimon" to PondEgg(accessory = PondAccessory.ONI_MASK, aura = PondAura.WISPS, quirk = PondQuirk.PUNCH),
            "Bibliomania" to PondEgg(
                species = PondSpecies.MORAY,
                accessory = PondAccessory.BUTTERFLY_BOW,
                aura = PondAura.BUTTERFLIES,
                quirk = PondQuirk.PAGES,
            ),
            "Inuyashiki" to PondEgg(accessory = PondAccessory.GLASSES, quirk = PondQuirk.JET),
            "Maison and the Man-Eating Apartment" to
                PondEgg(species = PondSpecies.APARTMENT, accessory = PondAccessory.KEYS, quirk = PondQuirk.CLOCK),
            "Sweet Home" to PondEgg(accessory = PondAccessory.SHOCK_SPEAR, quirk = PondQuirk.EYES),
            "The Brave-Tuber" to
                PondEgg(accessory = PondAccessory.SWORD_CAMERA, aura = PondAura.CHAT, quirk = PondQuirk.ON_AIR),
            "Tokyo Revengers" to PondEgg(accessory = PondAccessory.POMPADOUR, quirk = PondQuirk.REWIND),
            "Tokyo卍Revengers" to PondEgg(accessory = PondAccessory.POMPADOUR, quirk = PondQuirk.REWIND),
            "Monster" to PondEgg(accessory = PondAccessory.SURGEON_CAP, quirk = PondQuirk.LOOM),
            "Another Monster" to PondEgg(accessory = PondAccessory.SURGEON_CAP, quirk = PondQuirk.LOOM),
            "Mou Hitotsu no Monster" to PondEgg(accessory = PondAccessory.SURGEON_CAP, quirk = PondQuirk.LOOM),
            "20th Century Boys" to
                PondEgg(accessory = PondAccessory.GUITAR, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
            "20 Seiki Shounen" to
                PondEgg(accessory = PondAccessory.GUITAR, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
            "20 Seiki Shounen Tanteidan" to
                PondEgg(accessory = PondAccessory.GUITAR, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
            "21st Century Boys" to
                PondEgg(accessory = PondAccessory.PAPER_MASK, aura = PondAura.NOTES, quirk = PondQuirk.LOOM),
            "21 Seiki Shounen" to
                PondEgg(accessory = PondAccessory.PAPER_MASK, aura = PondAura.NOTES, quirk = PondQuirk.LOOM),
            "Pluto" to PondEgg(
                species = PondSpecies.COWFISH,
                accessory = PondAccessory.ANTENNA,
                aura = PondAura.FLOWERS,
                quirk = PondQuirk.BLOOM,
            ),
            "Pluto: Urasawa x Tezuka" to PondEgg(
                species = PondSpecies.COWFISH,
                accessory = PondAccessory.ANTENNA,
                aura = PondAura.FLOWERS,
                quirk = PondQuirk.BLOOM,
            ),
            "Billy Bat" to PondEgg(
                species = PondSpecies.BATFISH,
                accessory = PondAccessory.FEDORA,
                aura = PondAura.MOON,
                quirk = PondQuirk.HANG,
            ),
            "Master Keaton" to PondEgg(accessory = PondAccessory.AMPHORA, quirk = PondQuirk.SHINE),
            "Master Keaton Remaster" to PondEgg(accessory = PondAccessory.AMPHORA, quirk = PondQuirk.SHINE),
            "Keaton Doubutsuki" to PondEgg(accessory = PondAccessory.AMPHORA, quirk = PondQuirk.SHINE),
            "Yawara!" to PondEgg(accessory = PondAccessory.JUDO_BELT, aura = PondAura.PETALS, quirk = PondQuirk.THROW),
            "Jigoro!" to PondEgg(accessory = PondAccessory.JUDO_BELT, quirk = PondQuirk.THROW),
            "Happy!" to
                PondEgg(accessory = PondAccessory.TENNIS_RACKET, aura = PondAura.TENNIS_BALL, quirk = PondQuirk.DASH),
            "Pineapple Army" to PondEgg(
                species = PondSpecies.PINEAPPLEFISH,
                accessory = PondAccessory.LEAF_CROWN,
                quirk = PondQuirk.EXPLOSION,
            ),
            "Asadora!" to PondEgg(
                species = PondSpecies.FLYING_FISH,
                accessory = PondAccessory.GOGGLES,
                aura = PondAura.CLOUDS,
                quirk = PondQuirk.LOOM,
            ),
            "Mujirushi: The Sign of Dreams" to
                PondEgg(accessory = PondAccessory.BERET, aura = PondAura.STARS, quirk = PondQuirk.FRAME),
            "Saigo no Manga Kyoushitsu" to
                PondEgg(accessory = PondAccessory.PEN_NIB, aura = PondAura.PANELS, quirk = PondQuirk.FOCUS_LINES),
            "The Final Manga Classroom" to
                PondEgg(accessory = PondAccessory.PEN_NIB, aura = PondAura.PANELS, quirk = PondQuirk.FOCUS_LINES),
            "NASA" to PondEgg(accessory = PondAccessory.ASTRONAUT_HELMET, aura = PondAura.STARS, quirk = PondQuirk.JET),
            "Sneeze: Naoki Urasawa Story Collection" to
                PondEgg(accessory = PondAccessory.TISSUES, quirk = PondQuirk.SNEEZE),
            "Kushami" to PondEgg(accessory = PondAccessory.TISSUES, quirk = PondQuirk.SNEEZE),
            "Odoru Keikan" to
                PondEgg(accessory = PondAccessory.POLICE_CAP, aura = PondAura.NOTES, quirk = PondQuirk.DANCE),
            "The Rock 'n Roll Band" to
                PondEgg(accessory = PondAccessory.GUITAR, aura = PondAura.NOTES, quirk = PondQuirk.DANCE),
            "Late Night Hunger" to PondEgg(accessory = PondAccessory.NOODLES, aura = PondAura.MOON),
            "Shousa Yori Ai wo Komete" to PondEgg(accessory = PondAccessory.BUGLE, aura = PondAura.HEARTS),
            "Shoki no Urasawa" to PondEgg(accessory = PondAccessory.PENCIL, aura = PondAura.PANELS),
            "Tensai-tachi no Kyouen" to PondEgg(accessory = PondAccessory.PEN_NIB, aura = PondAura.SPARKLES),
            "Afterschool Connection" to PondEgg(accessory = PondAccessory.GRAD_CAP, aura = PondAura.HEARTS),
            "Attack on Titan" to PondEgg(accessory = PondAccessory.RED_SCARF, quirk = PondQuirk.STEAM),
            "Shingeki no Kyojin" to PondEgg(accessory = PondAccessory.RED_SCARF, quirk = PondQuirk.STEAM),
            "Fullmetal Alchemist" to PondEgg(accessory = PondAccessory.POCKET_WATCH, quirk = PondQuirk.TRANSMUTE),
            "Hagane no Renkinjutsushi" to PondEgg(accessory = PondAccessory.POCKET_WATCH, quirk = PondQuirk.TRANSMUTE),
            "Akira" to PondEgg(accessory = PondAccessory.CAPSULE, quirk = PondQuirk.DASH),
            "Tokyo Ghoul" to PondEgg(accessory = PondAccessory.RED_TENDRILS, eye = PondEyeStyle.EMBER),
            "Parasyte" to PondEgg(accessory = PondAccessory.EYE_STALKS, quirk = PondQuirk.EYES),
            "Kiseijuu" to PondEgg(accessory = PondAccessory.EYE_STALKS, quirk = PondQuirk.EYES),
            "BLAME!" to PondEgg(accessory = PondAccessory.ANTENNA, aura = PondAura.SIGNAL, quirk = PondQuirk.RAIL),
            "Uzumaki" to PondEgg(accessory = PondAccessory.SNAIL_SHELL, quirk = PondQuirk.SPIRAL),
            "Hunter x Hunter" to PondEgg(accessory = PondAccessory.FISHING_ROD, aura = PondAura.WISPS),
            "Delicious in Dungeon" to PondEgg(accessory = PondAccessory.COOK_POT, quirk = PondQuirk.STEAM),
            "Dungeon Meshi" to PondEgg(accessory = PondAccessory.COOK_POT, quirk = PondQuirk.STEAM),
            "Vinland Saga" to PondEgg(accessory = PondAccessory.DAGGERS, aura = PondAura.SNOW, quirk = PondQuirk.SLASH),
            "Made In Abyss" to PondEgg(accessory = PondAccessory.LAMP_HELMET, aura = PondAura.FLOWERS),
            "Witch Hat Atelier" to
                PondEgg(accessory = PondAccessory.WITCH_HAT, aura = PondAura.STARS, quirk = PondQuirk.TRANSMUTE),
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
    fun `titles that are common words have to be the whole title`() {
        val others = listOf(
            "Home Sweet Home",
            "Happy! Days",
            "The Blame Game",
            "Akira's Diary",
            "Pluto and Me",
            "Gon Gon",
            "Us Versus Them",
        )
        others.forEach { title -> egg(title) shouldBe PondEgg() }
    }

    @Test
    fun `every part and every fish only nods give is used or can be named`() {
        PondNods.mapNotNull { (_, egg) -> egg.species }.toSet() shouldBe PondSpecies.special.toSet()
        parseCustomEggs("title = flying fish").single().second.species shouldBe PondSpecies.FLYING_FISH
        egg("Plain Title", custom = "plain = sawfish").species shouldBe PondSpecies.SAWFISH
    }

    @Test
    fun `a title's own nod wins over a general word in it`() {
        egg("Land of the Lustrous").accessory shouldBe PondAccessory.CRYSTALS
        egg("Mad Princess").accessory shouldBe PondAccessory.CROWN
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
