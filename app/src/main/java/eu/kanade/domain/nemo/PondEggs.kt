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
    RAIN_CLOUD,
    CROSSED_SWORDS,
    SHACKLE,
    LAUREL,
    SKULL_HELM,
    HARD_HAT,
    GAS_MASK,
    MUSHROOM,
    BLACK_ORB,
    GOLD_NUGGET,
    CRYSTALS,
    BLADE_RING,
    NOTEBOOK,
    FOOTBALL_HELMET,
    OPEN_BOOK,
    BLOOD_WINGS,
    HARPOON,
    SURGEON_CAP,
    BUGLE,
    SHINOBI_SCARF,
    PHONE,
    PENCIL,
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
    SIGNAL,
    ASH,
    SPORES,
    BLAZE,
    CLOUDS,
    PETALS,
    PANELS,
}

/** A look for the eye of a fish. */
enum class PondEyeStyle {
    SHADED,
    EMBER,
    SLIT,
}

/** Something small a fish does now and then. */
enum class PondQuirk {
    /** The fish is drawn back in, line by line. */
    BEAM_IN,

    /** A big shadow of the fish rises behind it. */
    LOOM,

    /** Sound spreads out in front of the fish. */
    FANFARE,

    /** Sparks fly off the snout, as when two blades meet. */
    DEFLECT,

    /** A slow double heartbeat spreads out around the fish. */
    PULSE,

    /** A blast goes off behind the fish, as at the end of a film. */
    EXPLOSION,

    /** The fish turns round, looks behind it for a moment and turns back. */
    LOOK_BACK,
}

/** The look a title gives its fish. */
data class PondEgg(
    val accessory: PondAccessory? = null,
    val aura: PondAura? = null,
    val ghost: Boolean = false,
    val eye: PondEyeStyle? = null,
    val quirk: PondQuirk? = null,
)

/** When the pond is being looked at, for the eggs that depend on the day. */
data class PondMoment(val today: LocalDate, val hour: Int, val streak: Int)

private val TitleEggs: List<Pair<List<String>, PondEgg>> = listOf(
    // Nods to particular titles come first so they win over the general words below. No word is in two entries.
    listOf("one piece") to PondEgg(accessory = PondAccessory.STRAW_HAT),
    listOf("mad") to PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.SIGNAL),
    listOf("versus") to PondEgg(accessory = PondAccessory.CROSSED_SWORDS, aura = PondAura.SPARKLES),
    listOf("centuria") to PondEgg(accessory = PondAccessory.SHACKLE, aura = PondAura.BUBBLES),
    listOf("plinivs", "plinius") to PondEgg(accessory = PondAccessory.LAUREL, aura = PondAura.ASH),
    listOf("skeleton soldier") to PondEgg(accessory = PondAccessory.SKULL_HELM),
    listOf("estate developer") to PondEgg(accessory = PondAccessory.HARD_HAT, aura = PondAura.COINS),
    listOf("color of the end") to PondEgg(accessory = PondAccessory.GAS_MASK, aura = PondAura.ASH),
    listOf("slam dunk") to PondEgg(aura = PondAura.BALL),
    listOf("eyeshield") to PondEgg(accessory = PondAccessory.FOOTBALL_HELMET),
    listOf("berserk") to PondEgg(accessory = PondAccessory.SWORD, aura = PondAura.FLAMES),
    listOf("vagabond") to PondEgg(accessory = PondAccessory.SWORD),
    listOf("dorohedoro") to PondEgg(accessory = PondAccessory.MUSHROOM, aura = PondAura.SPORES),
    listOf("mushishi") to PondEgg(aura = PondAura.SPORES),
    listOf("gantz") to PondEgg(accessory = PondAccessory.BLACK_ORB, quirk = PondQuirk.BEAM_IN),
    listOf("kamuy") to PondEgg(accessory = PondAccessory.GOLD_NUGGET, aura = PondAura.COINS),
    listOf("lustrous", "houseki no kuni") to PondEgg(accessory = PondAccessory.CRYSTALS),
    listOf("chainsaw man") to PondEgg(accessory = PondAccessory.BLADE_RING),
    listOf("death note") to PondEgg(accessory = PondAccessory.NOTEBOOK),
    listOf("ranking of kings", "ousama ranking") to PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.SPARKLES),
    listOf("fool night") to PondEgg(aura = PondAura.MOON, ghost = true),
    listOf("ghost in the shell") to PondEgg(accessory = PondAccessory.ANTENNA, ghost = true),
    listOf("frieren") to PondEgg(accessory = PondAccessory.WITCH_HAT, aura = PondAura.STARS),
    listOf("gachiakuta") to PondEgg(aura = PondAura.ASH),
    listOf("lord of mysteries") to PondEgg(accessory = PondAccessory.MAGNIFIER, aura = PondAura.MOON),
    listOf("dandadan", "dan da dan") to PondEgg(aura = PondAura.STARS, ghost = true),
    listOf("to be hero x") to PondEgg(aura = PondAura.SIGNAL),
    listOf("zom 100") to PondEgg(aura = PondAura.ASH),
    listOf("jujutsu kaisen", "jjk") to PondEgg(accessory = PondAccessory.SUNGLASSES, aura = PondAura.SIGNAL),
    listOf("darwin incident") to PondEgg(accessory = PondAccessory.GRAD_CAP),
    listOf("hellper") to PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.FLAMES),
    listOf("apocalypse hotel") to PondEgg(accessory = PondAccessory.ANTENNA, aura = PondAura.ASH),
    listOf("clevatess") to PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.FLAMES),
    listOf("lazarus") to PondEgg(accessory = PondAccessory.HALO, aura = PondAura.NOTES),
    listOf("porco rosso") to PondEgg(accessory = PondAccessory.SUNGLASSES),
    listOf("kaguya") to PondEgg(accessory = PondAccessory.BOW, aura = PondAura.MOON),
    listOf("ergo proxy") to
        PondEgg(accessory = PondAccessory.BUNNY_EARS, eye = PondEyeStyle.SHADED, quirk = PondQuirk.PULSE),
    listOf("life in mongol", "life in mongolia", "witch in mongolia", "jaadugar", "jadugar", "jādūgar") to
        PondEgg(accessory = PondAccessory.OPEN_BOOK, aura = PondAura.STARS),
    listOf("blood wing hunter", "chiyoku no karyuudo") to
        PondEgg(accessory = PondAccessory.BLOOD_WINGS, aura = PondAura.FLAMES, eye = PondEyeStyle.SLIT),
    listOf("drifting dragons", "kuutei dragons") to
        PondEgg(accessory = PondAccessory.HARPOON, aura = PondAura.CLOUDS),
    listOf("fire punch") to PondEgg(aura = PondAura.BLAZE, eye = PondEyeStyle.EMBER),
    listOf(MONSTER, "naoki urasawa's monster") to
        PondEgg(accessory = PondAccessory.SURGEON_CAP, quirk = PondQuirk.LOOM),
    listOf("bugle call", "sensou kyoushitsu") to
        PondEgg(accessory = PondAccessory.BUGLE, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
    listOf("sekiro") to
        PondEgg(accessory = PondAccessory.SHINOBI_SCARF, aura = PondAura.PETALS, quirk = PondQuirk.DEFLECT),
    listOf("goodbye, eri", "goodbye eri", "sayonara eri") to
        PondEgg(accessory = PondAccessory.PHONE, quirk = PondQuirk.EXPLOSION),
    listOf(LOOK_BACK) to
        PondEgg(accessory = PondAccessory.PENCIL, aura = PondAura.PANELS, quirk = PondQuirk.LOOK_BACK),
    // The general words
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

// Too common to look for inside other titles, so each has to be the whole title
private const val MONSTER = "monster"
private const val LOOK_BACK = "look back"

private fun titleRegex(keyword: String): Regex {
    return if (keyword == MONSTER || keyword == LOOK_BACK) Regex("^$keyword$") else keywordRegex(keyword)
}

private fun keywordRegex(keyword: String) = Regex("(?<![\\p{L}\\p{N}])${Regex.escape(keyword)}(?![\\p{L}\\p{N}])")

private val TitleRegexes = TitleEggs.map { (keywords, egg) -> keywords.map(::titleRegex) to egg }

/**
 * Reads the user's own eggs, written as `keyword = name` pairs separated by commas or new lines, where the name is
 * an accessory, an aura, an eye, a quirk or "ghost". Pairs that don't read are skipped.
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
                    ?: PondEyeStyle.entries.firstOrNull { it.name == name }?.let { PondEgg(eye = it) }
                    ?: PondQuirk.entries.firstOrNull { it.name == name }?.let { PondEgg(quirk = it) }
            }
            egg?.let { keyword to it }
        }
}

/** Every built in nod with the name to show it by, for checking one on a sample fish. */
val PondNods: List<Pair<String, PondEgg>> = TitleEggs
    .map { (keywords, egg) -> capitalizedWords(keywords.first()) to egg }
    .distinctBy { (name, _) -> name }

private fun capitalizedWords(text: String): String {
    return text.split(' ').joinToString(" ") { word -> word.replaceFirstChar(Char::uppercase) }
}

/** The names the user can give their own eggs, as they would type them. */
val PondEggNames: List<String> =
    PondAccessory.entries.map { it.name }
        .plus(PondAura.entries.map { it.name })
        .plus(PondEyeStyle.entries.map { it.name })
        .plus(PondQuirk.entries.map { it.name })
        .plus("GHOST")
        .map { it.lowercase().replace('_', ' ') }

/**
 * The look of a fish for a title. The user's own eggs win, then the title, then the day, then the genres. Each
 * part can come from a different place, so a dragon title still gets a hat in December.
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
        eye = ordered.firstNotNullOfOrNull { it.eye },
        quirk = ordered.firstNotNullOfOrNull { it.quirk },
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
