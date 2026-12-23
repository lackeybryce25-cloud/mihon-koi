package eu.kanade.domain.nemo

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test
import java.time.LocalDate

class PondPackTest {

    private val ordinaryDay = PondMoment(today = LocalDate.of(2026, 6, 10), hour = 14, streak = 0)
    private val text = checkNotNull(javaClass.getResource("/nod-packs/koi-pack-1.json")).readText()
    private val pack = parsePondPack(text)

    private fun egg(title: String, vararg packs: PondPack, own: String = "") = pondEggFor(
        title = title,
        genres = emptyList(),
        readCount = 10,
        addedOn = null,
        moment = ordinaryDay,
        customEggs = CustomEggs(own = parseCustomEggs(own), packs = packs.toList()),
    )

    private fun packOf(id: String, nod: String) =
        parsePondPack("""{"format": 1, "id": "$id", "name": "Pack", "nods": [$nod]}""")

    private fun problemWith(pack: String): String =
        shouldThrow<BadPackException> { parsePondPack(pack) }.message.orEmpty()

    @Test
    fun `gives a title the fish and the item the pack draws`() {
        val train = egg("Galaxy Express 999", pack)
        train.species shouldBe "pack.train_fish"
        train.drawing shouldBe pack.file.fish.getValue("train fish")
        pondSpecFor(1L, train.species, train.drawing).drawing shouldBe train.drawing
        egg("Haikyuu!!", pack).accessory?.name shouldBe "VOLLEYBALL"
    }

    @Test
    fun `can use the parts the app has`() {
        val nod = egg("Naruto", pack)
        nod.accessory shouldBe PondAccessory.HEADBAND
        nod.quirk shouldBe PondQuirk.SPIRAL
        egg("Title", packOf("a", """{"titles": ["title"], "fish": "sawfish"}""")).species shouldBe PondSpecies.SAWFISH
    }

    @Test
    fun `matches a whole title only when the nod says so`() {
        egg("Blue Period", pack).quirk shouldBe PondQuirk.SPLAT
        egg("The Blue Period of Picasso", pack) shouldBe PondEgg()
    }

    @Test
    fun `takes the place of the nod the app has for a title`() {
        val plain = packOf("a", """{"titles": ["Berserk"], "item": "crown"}""")
        egg("Berserk", plain) shouldBe PondEgg(accessory = PondAccessory.CROWN)
        egg("Berserk", plain, own = "berserk = halo").accessory shouldBe PondAccessory.HALO
    }

    @Test
    fun `lets the newest pack win and replaces a pack with the same id`() {
        val first = packOf("a", """{"titles": ["Title"], "item": "crown"}""")
        val second = packOf("b", """{"titles": ["Title"], "item": "halo"}""")
        val corrected = packOf("a", """{"titles": ["Title"], "item": "bow"}""")

        egg("Title", first, second).accessory shouldBe PondAccessory.HALO
        listOf(first, second).withPack(corrected) shouldBe listOf(second, corrected)
    }

    @Test
    fun `reads back what it stores and leaves out what no longer reads`() {
        val stored = encodePondPacks(listOf(pack))
        decodePondPacks(stored).single().file shouldBe pack.file
        decodePondPacks(stored.dropLast(1) + """, {"format": 1}]""").single().id shouldBe pack.id
        decodePondPacks("junk") shouldBe emptyList()
        decodePondPacks("") shouldBe emptyList()
    }

    @Test
    fun `refuses a file that is wrong and says why`() {
        problemWith("hello") shouldContain "not a nod pack"
        problemWith("[]") shouldContain "not a nod pack"
        problemWith("{}") shouldContain "not a nod pack"
        problemWith(text.replace("\"format\": 1", "\"format\": 2")) shouldContain "newer version"
        problemWith(text.replaceFirst("\"titles\"", "\"title\"")) shouldContain "title"
        problemWith(text.replaceFirst("\"quirk\": \"steam", "\"quirk\": \"steem")) shouldContain "steem"
        problemWith(text.replaceFirst("\"#", "\"")) shouldContain "color"
    }

    @Test
    fun `refuses a path the app could not measure`() {
        problemWith(text.replaceFirst("M8,44", "m8,44")) shouldContain "body"
        problemWith(text.replaceFirst("M8,44", "M8")) shouldContain "point missing"
        problemWith(text.replaceFirst("M8,44", "M9999,44")) shouldContain "too far"
        problemWith(text.replaceFirst("M8,44", "M1e3,44")) shouldContain "doesn't read"
        problemWith(text.replaceFirst("M8,44", "M.5,44")) shouldContain "doesn't read"
    }
}
