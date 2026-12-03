package eu.kanade.domain.nemo

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

/** Something a fish wears on its head. */
enum class PondAccessory {
    STRAW_HAT,
    EYEPATCH,
    HEADBAND,
    SWORD,
    CAT_EARS,
    BUNNY_EARS,
    CROWN,
    MAGNIFIER,
    CHEF_HAT,
    GRAD_CAP,
    WITCH_HAT,
    HORNS,
    HALO,
    SUNGLASSES,
    ANTENNA,
    BOW,
    PARTY_HAT,
    SANTA_HAT,
    SLEEP_CAP,
}

/** Something that floats around a fish. */
enum class PondAura {
    FLAMES,
    NOTES,
    STARS,
    HEARTS,
    SNOW,
    COINS,
    BALL,
    MOON,
    BUBBLES,
    PORTAL,
    SPARKLES,
    PUMPKIN,
}

/** The look a title gives its fish. */
data class PondEgg(
    val accessory: PondAccessory? = null,
    val aura: PondAura? = null,
    val ghost: Boolean = false,
)

/** When the pond is being looked at, for the eggs that depend on the day. */
data class PondMoment(val today: LocalDate, val hour: Int, val streak: Int)

private val TitleEggs: List<Pair<List<String>, PondEgg>> = listOf(
    listOf("one piece") to PondEgg(accessory = PondAccessory.STRAW_HAT),
    listOf("pirate", "pirates") to PondEgg(accessory = PondAccessory.EYEPATCH),
    listOf("ninja", "shinobi") to PondEgg(accessory = PondAccessory.HEADBAND),
    listOf("sword", "swords", "blade", "samurai", "swordsman") to PondEgg(accessory = PondAccessory.SWORD),
    listOf("cat", "cats", "neko", "kitten") to PondEgg(accessory = PondAccessory.CAT_EARS),
    listOf("bunny", "rabbit", "usagi") to PondEgg(accessory = PondAccessory.BUNNY_EARS),
    listOf("king", "queen", "prince", "princess", "emperor", "empress") to PondEgg(accessory = PondAccessory.CROWN),
    listOf("detective", "mystery") to PondEgg(accessory = PondAccessory.MAGNIFIER),
    listOf("chef", "cook", "cooking", "restaurant", "food") to PondEgg(accessory = PondAccessory.CHEF_HAT),
    listOf("school", "academy", "student", "classroom") to PondEgg(accessory = PondAccessory.GRAD_CAP),
    listOf("witch", "wizard", "magic", "mage", "sorcerer", "sorcery") to PondEgg(accessory = PondAccessory.WITCH_HAT),
    listOf("demon", "demons", "devil", "oni") to PondEgg(accessory = PondAccessory.HORNS),
    listOf("angel", "angels", "god", "goddess", "saint") to PondEgg(accessory = PondAccessory.HALO),
    listOf("summer", "beach", "sunshine") to PondEgg(accessory = PondAccessory.SUNGLASSES),
    listOf("robot", "mecha", "android", "cyborg", "machine") to PondEgg(accessory = PondAccessory.ANTENNA),
    listOf("idol", "lady", "villainess", "maid") to PondEgg(accessory = PondAccessory.BOW),
    listOf("dragon", "dragons", "fire", "flame", "flames", "blaze", "inferno") to PondEgg(aura = PondAura.FLAMES),
    listOf("music", "band", "song", "piano", "guitar", "orchestra") to PondEgg(aura = PondAura.NOTES),
    listOf("space", "star", "stars", "galaxy", "cosmic", "planet") to PondEgg(aura = PondAura.STARS),
    listOf("love", "romance", "kiss", "heart", "hearts", "crush") to PondEgg(aura = PondAura.HEARTS),
    listOf("ice", "frozen", "snow", "winter", "frost") to PondEgg(aura = PondAura.SNOW),
    listOf("gold", "treasure", "money", "rich", "fortune") to PondEgg(aura = PondAura.COINS),
    listOf("soccer", "football", "basketball", "volleyball", "baseball", "tennis") to PondEgg(aura = PondAura.BALL),
    listOf("moon", "lunar", "night", "midnight") to PondEgg(aura = PondAura.MOON),
    listOf("koi", "fish", "aquarium", "mermaid", "ocean") to PondEgg(aura = PondAura.BUBBLES),
    listOf("isekai", "reincarnated", "reincarnation", "another world") to PondEgg(aura = PondAura.PORTAL),
    listOf("ghost", "ghosts", "spirit", "phantom", "haunted") to PondEgg(ghost = true),
)

private val GenreEggs: List<Pair<String, PondEgg>> = listOf(
    "romance" to PondEgg(aura = PondAura.HEARTS),
    "music" to PondEgg(aura = PondAura.NOTES),
    "sports" to PondEgg(aura = PondAura.BALL),
    "cooking" to PondEgg(accessory = PondAccessory.CHEF_HAT),
    "gourmet" to PondEgg(accessory = PondAccessory.CHEF_HAT),
    "horror" to PondEgg(ghost = true),
    "isekai" to PondEgg(aura = PondAura.PORTAL),
    "mecha" to PondEgg(accessory = PondAccessory.ANTENNA),
    "magic" to PondEgg(accessory = PondAccessory.WITCH_HAT),
    "school life" to PondEgg(accessory = PondAccessory.GRAD_CAP),
)

private val Milestones = listOf(100L, 250L, 500L, 1000L)
private const val MILESTONE_WINDOW = 5L
private const val STREAK_SPARKLES = 7
private const val NIGHT_END_HOUR = 5

private fun keywordRegex(keyword: String) = Regex("(?<![\\p{L}\\p{N}])${Regex.escape(keyword)}(?![\\p{L}\\p{N}])")

private val TitleRegexes = TitleEggs.map { (keywords, egg) -> keywords.map(::keywordRegex) to egg }

/**
 * Reads the user's own eggs, written as `keyword = name` pairs separated by commas or new lines, where the name is
 * an accessory, an aura or "ghost". Pairs that don't read are skipped.
 */
fun parseCustomEggs(text: String): List<Pair<String, PondEgg>> {
    return text.split(',', '\n', ';')
        .mapNotNull { pair ->
            val keyword = pair.substringBefore('=', "").trim().lowercase()
            val name = pair.substringAfter('=', "").trim().uppercase().replace(' ', '_').replace('-', '_')
            if (keyword.isEmpty() || name.isEmpty()) return@mapNotNull null
            val egg = when (name) {
                "GHOST" -> PondEgg(ghost = true)
                else -> PondAccessory.entries.firstOrNull { it.name == name }?.let { PondEgg(accessory = it) }
                    ?: PondAura.entries.firstOrNull { it.name == name }?.let { PondEgg(aura = it) }
            }
            egg?.let { keyword to it }
        }
}

/** The names the user can give their own eggs, as they would type them. */
val PondEggNames: List<String> =
    (PondAccessory.entries.map { it.name } + PondAura.entries.map { it.name } + "GHOST")
        .map { it.lowercase().replace('_', ' ') }

/**
 * The look of a fish for a title. The user's own eggs win, then the title, then the day, then the genres. An
 * accessory and an aura can come from different places, so a dragon title still gets a hat in December.
 */
fun pondEggFor(
    title: String,
    genres: List<String>,
    readCount: Long,
    addedOn: LocalDate?,
    moment: PondMoment,
    customEggs: List<Pair<String, PondEgg>>,
): PondEgg {
    val lowerTitle = title.lowercase()
    val lowerGenres = genres.map { it.trim().lowercase() }

    val custom = customEggs
        .filter { (keyword, _) -> keywordRegex(keyword).containsMatchIn(lowerTitle) }
        .map { it.second }
    val fromTitle = TitleRegexes
        .filter { (regexes, _) -> regexes.any { it.containsMatchIn(lowerTitle) } }
        .map { it.second }
    val fromGenres = GenreEggs.filter { (genre, _) -> genre in lowerGenres }.map { it.second }
    val fromDay = dayEggs(readCount, addedOn, moment)

    val ordered = custom + fromTitle + fromDay + fromGenres
    return PondEgg(
        accessory = ordered.firstNotNullOfOrNull { it.accessory },
        aura = ordered.firstNotNullOfOrNull { it.aura },
        ghost = ordered.any { it.ghost } || moment.isFridayThe13th,
    )
}

/** Fish swim upside down on April Fools' Day. */
val PondMoment.isUpsideDownDay: Boolean
    get() = today.month == Month.APRIL && today.dayOfMonth == 1

private val PondMoment.isFridayThe13th: Boolean
    get() = today.dayOfWeek == DayOfWeek.FRIDAY && today.dayOfMonth == 13

private fun dayEggs(readCount: Long, addedOn: LocalDate?, moment: PondMoment): List<PondEgg> {
    val today = moment.today
    val eggs = mutableListOf<PondEgg>()
    val isAnniversary = addedOn != null &&
        addedOn.year < today.year &&
        addedOn.month == today.month &&
        addedOn.dayOfMonth == today.dayOfMonth
    val isMilestone = Milestones.any { readCount in it until it + MILESTONE_WINDOW }
    if (isAnniversary || isMilestone) eggs += PondEgg(accessory = PondAccessory.PARTY_HAT)

    when {
        today.month == Month.JANUARY && today.dayOfMonth == 1 ->
            eggs += PondEgg(accessory = PondAccessory.PARTY_HAT, aura = PondAura.SPARKLES)
        today.month == Month.FEBRUARY && today.dayOfMonth == 14 -> eggs += PondEgg(aura = PondAura.HEARTS)
        today.month == Month.OCTOBER -> eggs += PondEgg(
            accessory = PondAccessory.WITCH_HAT.takeIf { today.dayOfMonth == 31 },
            aura = PondAura.PUMPKIN,
        )
        today.month == Month.DECEMBER -> eggs += PondEgg(accessory = PondAccessory.SANTA_HAT, aura = PondAura.SNOW)
    }
    if (moment.hour < NIGHT_END_HOUR) eggs += PondEgg(accessory = PondAccessory.SLEEP_CAP)
    if (moment.streak >= STREAK_SPARKLES) eggs += PondEgg(aura = PondAura.SPARKLES)
    return eggs
}
