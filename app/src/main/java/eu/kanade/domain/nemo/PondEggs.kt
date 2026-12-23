package eu.kanade.domain.nemo

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

/** Something a fish wears or carries: one the app draws, or one a pack does. */
sealed interface PondItem {
    val name: String
}

/** The items the app draws. */
enum class PondAccessory : PondItem {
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
    ALIEN_ANTENNAE,
    ROSE,
    ONI_MASK,
    BUTTERFLY_BOW,
    PULL_CORD,
    GLASSES,
    KEYS,
    SHOCK_SPEAR,
    SWORD_CAMERA,
    POMPADOUR,
    KATANA,
    GUITAR,
    PAPER_MASK,
    FEDORA,
    AMPHORA,
    JUDO_BELT,
    TENNIS_RACKET,
    LEAF_CROWN,
    GOGGLES,
    BERET,
    PEN_NIB,
    ASTRONAUT_HELMET,
    TISSUES,
    POLICE_CAP,
    NOODLES,
    GREATSWORD,
    MEDICINE_BOX,
    SPROUT,
    CABLES,
    MAGE_STAFF,
    SPRAY_CAN,
    TOP_HAT,
    HERO_CAPE,
    CHECKLIST,
    BELLHOP_CAP,
    BAMBOO,
    RED_SCARF,
    POCKET_WATCH,
    CAPSULE,
    RED_TENDRILS,
    EYE_STALKS,
    SNAIL_SHELL,
    FISHING_ROD,
    COOK_POT,
    DAGGERS,
    LAMP_HELMET,
    RADIO,
    MEAT,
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
    BASKETBALL,
    TENNIS_BALL,
    APPLE,
    SAUCER,
    WISPS,
    BUTTERFLIES,
    LEAVES,
    SMOKE,
    MUSHI,
    CHAT,
    FLOWERS,
    RED_MOON,
    CONFETTI,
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

    /** Light glints off the fish. */
    SHINE,

    /** The fish throws two punches. */
    PUNCH,

    /** Pages come loose and blow away. */
    PAGES,

    /** The fish shakes like a motor and sparks fly off its snout. */
    REV,

    /** A clock runs up to its last second behind the fish. */
    CLOCK,

    /** Two jets light up at the tail. */
    JET,

    /** Eyes open in the dark around the fish. */
    EYES,

    /** The fish is filmed live, with hearts coming in. */
    ON_AIR,

    /** The fish is pulled back through where it was. */
    REWIND,

    /** Two strokes of a blade cross the fish. */
    SLASH,

    /** The fish backs up and rams what is in front of it. */
    HEADBUTT,

    /** The fish hangs upside down for a moment. */
    HANG,

    /** The fish is thrown head over tail. */
    THROW,

    /** The fish sways and hops. */
    DANCE,

    /** The fish draws back and sneezes. */
    SNEEZE,

    /** A golden picture frame closes around the fish. */
    FRAME,

    /** The lines of a manga panel point at the fish. */
    FOCUS_LINES,

    /** The fish stretches like rubber. */
    STRETCH,

    /** The fish shoots forward and leaves a trail. */
    DASH,

    /** The fish turns almost invisible. */
    CLOAK,

    /** Flowers open all over the fish. */
    BLOOM,

    /** Paint splashes over the fish. */
    SPLAT,

    /** A red and a blue light meet and turn purple. */
    HOLLOW,

    /** A spiral winds up behind the fish. */
    SPIRAL,

    /** A magic circle turns behind the fish. */
    TRANSMUTE,

    /** The fish fires one long beam and is knocked back. */
    RAIL,

    /** Steam bursts out around the fish. */
    STEAM,

    /** The fish jumps up and lands so hard that dust flies. */
    STOMP,

    /** A pale crew of fish swims alongside in rows. */
    SOULS,

    /** The fish turns into something dark with glowing eyes while lightning strikes around it. */
    MUTATE,

    /** Lava is thrown up from the back of the fish. */
    ERUPT,

    /** The fish loses its color, which then comes back from its snout to its tail. */
    RECOLOR,

    /** Two giant fish clash behind it. */
    RIVALS,
}

/** The look a title gives its fish. */
data class PondEgg(
    /** The id of the kind of fish it is, for the few titles that have a fish of their own. */
    val species: String? = null,
    /** How a pack draws [species], or null for one the app draws. */
    val drawing: PackFish? = null,
    val accessory: PondItem? = null,
    val aura: PondAura? = null,
    val ghost: Boolean = false,
    val eye: PondEyeStyle? = null,
    val quirk: PondQuirk? = null,
)

/** The nods the user added: their own `keyword = name` pairs, and [packs] with the newest last. */
class CustomEggs(val own: List<Pair<String, PondEgg>> = emptyList(), val packs: List<PondPack> = emptyList())

/** When the pond is being looked at, for the eggs that depend on the day. */
data class PondMoment(val today: LocalDate, val hour: Int, val streak: Int)

private val TitleEggs: List<Pair<List<String>, PondEgg>> = listOf(
    // Nods to particular titles come first so they win over the general words below. No word is in two entries.
    listOf("one piece") to PondEgg(
        species = PondSpecies.SHIPFISH,
        accessory = PondAccessory.STRAW_HAT,
        aura = PondAura.COINS,
        quirk = PondQuirk.STRETCH,
    ),
    listOf("mad") to PondEgg(
        species = PondSpecies.INVADERFISH,
        accessory = PondAccessory.RADIO,
        aura = PondAura.SIGNAL,
        quirk = PondQuirk.MUTATE,
    ),
    listOf("versus") to PondEgg(
        species = PondSpecies.CHIMERA,
        accessory = PondAccessory.CROSSED_SWORDS,
        aura = PondAura.PORTAL,
        quirk = PondQuirk.RIVALS,
    ),
    listOf("centuria") to PondEgg(
        species = PondSpecies.KRAKENFISH,
        accessory = PondAccessory.SHACKLE,
        aura = PondAura.WISPS,
        quirk = PondQuirk.SOULS,
    ),
    listOf("plinivs", "plinius") to PondEgg(
        species = PondSpecies.VOLCANOFISH,
        accessory = PondAccessory.LAUREL,
        aura = PondAura.ASH,
        quirk = PondQuirk.ERUPT,
    ),
    listOf("gon") to PondEgg(
        species = PondSpecies.DINOFISH,
        accessory = PondAccessory.MEAT,
        aura = PondAura.LEAVES,
        quirk = PondQuirk.STOMP,
    ),
    listOf("skeleton soldier") to PondEgg(accessory = PondAccessory.SKULL_HELM, quirk = PondQuirk.REWIND),
    listOf("estate developer") to PondEgg(accessory = PondAccessory.HARD_HAT, aura = PondAura.COINS),
    listOf("color of the end", "usuzumi no hate") to PondEgg(
        species = PondSpecies.RUINFISH,
        accessory = PondAccessory.GAS_MASK,
        aura = PondAura.ASH,
        quirk = PondQuirk.RECOLOR,
    ),
    listOf("slam dunk") to PondEgg(aura = PondAura.BASKETBALL),
    listOf("eyeshield") to PondEgg(accessory = PondAccessory.FOOTBALL_HELMET, quirk = PondQuirk.DASH),
    listOf("berserk") to PondEgg(accessory = PondAccessory.GREATSWORD, aura = PondAura.FLAMES, quirk = PondQuirk.EYES),
    listOf("vagabond") to PondEgg(accessory = PondAccessory.KATANA, aura = PondAura.LEAVES, quirk = PondQuirk.SLASH),
    listOf("dorohedoro") to
        PondEgg(species = PondSpecies.GAR, accessory = PondAccessory.MUSHROOM, aura = PondAura.SMOKE),
    listOf("mushishi") to PondEgg(accessory = PondAccessory.MEDICINE_BOX, aura = PondAura.MUSHI),
    listOf("gantz") to PondEgg(accessory = PondAccessory.BLACK_ORB, quirk = PondQuirk.BEAM_IN),
    listOf("kamuy") to PondEgg(accessory = PondAccessory.GOLD_NUGGET, aura = PondAura.SNOW, quirk = PondQuirk.SHINE),
    listOf("lustrous", "houseki no kuni") to
        PondEgg(species = PondSpecies.GEMFISH, accessory = PondAccessory.CRYSTALS, quirk = PondQuirk.SHINE),
    listOf("chainsaw man") to
        PondEgg(species = PondSpecies.SAWFISH, accessory = PondAccessory.PULL_CORD, quirk = PondQuirk.REV),
    listOf("death note") to PondEgg(accessory = PondAccessory.NOTEBOOK, aura = PondAura.APPLE, quirk = PondQuirk.CLOCK),
    listOf("ranking of kings", "ousama ranking") to
        PondEgg(accessory = PondAccessory.CROWN, aura = PondAura.SPARKLES, quirk = PondQuirk.LOOM),
    listOf("fool night") to PondEgg(accessory = PondAccessory.SPROUT, aura = PondAura.MOON, quirk = PondQuirk.BLOOM),
    listOf("ghost in the shell", "koukaku kidoutai") to
        PondEgg(accessory = PondAccessory.CABLES, ghost = true, quirk = PondQuirk.CLOAK),
    listOf("frieren") to
        PondEgg(accessory = PondAccessory.MAGE_STAFF, aura = PondAura.FLOWERS, quirk = PondQuirk.BLOOM),
    listOf("gachiakuta") to PondEgg(accessory = PondAccessory.SPRAY_CAN, aura = PondAura.ASH, quirk = PondQuirk.SPLAT),
    listOf("lord of mysteries") to
        PondEgg(accessory = PondAccessory.TOP_HAT, aura = PondAura.RED_MOON, quirk = PondQuirk.EYES),
    listOf("dandadan", "dan da dan") to
        PondEgg(accessory = PondAccessory.GLASSES, aura = PondAura.SAUCER, ghost = true),
    listOf("to be hero x") to
        PondEgg(accessory = PondAccessory.HERO_CAPE, aura = PondAura.SPARKLES, quirk = PondQuirk.SHINE),
    listOf("zom 100") to
        PondEgg(accessory = PondAccessory.CHECKLIST, aura = PondAura.CONFETTI, quirk = PondQuirk.SPLAT),
    listOf("jujutsu kaisen", "jjk") to PondEgg(accessory = PondAccessory.SUNGLASSES, quirk = PondQuirk.HOLLOW),
    listOf("darwin incident") to
        PondEgg(species = PondSpecies.APEFISH, accessory = PondAccessory.GRAD_CAP, aura = PondAura.LEAVES),
    listOf("hellper") to PondEgg(accessory = PondAccessory.HORNS, aura = PondAura.FLAMES, quirk = PondQuirk.PUNCH),
    listOf("apocalypse hotel") to PondEgg(accessory = PondAccessory.BELLHOP_CAP, aura = PondAura.LEAVES),
    listOf("clevatess") to PondEgg(
        accessory = PondAccessory.CROWN,
        aura = PondAura.FLAMES,
        eye = PondEyeStyle.SLIT,
        quirk = PondQuirk.LOOM,
    ),
    listOf("lazarus") to PondEgg(accessory = PondAccessory.HALO, aura = PondAura.NOTES, quirk = PondQuirk.PULSE),
    listOf("porco rosso", "kurenai no buta") to
        PondEgg(species = PondSpecies.FLYING_FISH, accessory = PondAccessory.SUNGLASSES, aura = PondAura.CLOUDS),
    listOf("kaguya-sama", "kaguya sama") to PondEgg(accessory = PondAccessory.BOW, aura = PondAura.HEARTS),
    listOf("princess kaguya", "kaguya-hime", "kaguyahime") to
        PondEgg(accessory = PondAccessory.BAMBOO, aura = PondAura.MOON, quirk = PondQuirk.SHINE),
    listOf("ergo proxy") to
        PondEgg(accessory = PondAccessory.BUNNY_EARS, eye = PondEyeStyle.SHADED, quirk = PondQuirk.PULSE),
    listOf("life in mongol", "life in mongolia", "witch in mongolia", "jaadugar", "jadugar", "jādūgar") to
        PondEgg(accessory = PondAccessory.OPEN_BOOK, aura = PondAura.STARS),
    listOf("blood wing hunter", "chiyoku no karyuudo") to
        PondEgg(accessory = PondAccessory.BLOOD_WINGS, aura = PondAura.FLAMES, eye = PondEyeStyle.SLIT),
    listOf("drifting dragons", "kuutei dragons") to PondEgg(accessory = PondAccessory.HARPOON, aura = PondAura.CLOUDS),
    listOf("fire punch") to PondEgg(aura = PondAura.BLAZE, eye = PondEyeStyle.EMBER, quirk = PondQuirk.PUNCH),
    listOf("bugle call", "sensou kyoushitsu") to
        PondEgg(accessory = PondAccessory.BUGLE, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
    listOf("sekiro") to
        PondEgg(accessory = PondAccessory.SHINOBI_SCARF, aura = PondAura.PETALS, quirk = PondQuirk.DEFLECT),
    listOf("goodbye, eri", "goodbye eri", "sayonara eri") to
        PondEgg(accessory = PondAccessory.PHONE, quirk = PondQuirk.EXPLOSION),
    listOf("look back") to
        PondEgg(accessory = PondAccessory.PENCIL, aura = PondAura.PANELS, quirk = PondQuirk.LOOK_BACK),
    listOf("alien headbutt") to PondEgg(
        species = PondSpecies.BUMPHEAD,
        accessory = PondAccessory.ALIEN_ANTENNAE,
        aura = PondAura.SAUCER,
        quirk = PondQuirk.HEADBUTT,
    ),
    listOf("attractive gorilla", "ikemen sugiru gorilla") to PondEgg(
        species = PondSpecies.APEFISH,
        accessory = PondAccessory.ROSE,
        aura = PondAura.SPARKLES,
        quirk = PondQuirk.SHINE,
    ),
    listOf("ayashimon") to PondEgg(accessory = PondAccessory.ONI_MASK, aura = PondAura.WISPS, quirk = PondQuirk.PUNCH),
    listOf("bibliomania") to PondEgg(
        species = PondSpecies.MORAY,
        accessory = PondAccessory.BUTTERFLY_BOW,
        aura = PondAura.BUTTERFLIES,
        quirk = PondQuirk.PAGES,
    ),
    listOf("inuyashiki") to PondEgg(accessory = PondAccessory.GLASSES, quirk = PondQuirk.JET),
    listOf("man-eating apartment") to
        PondEgg(species = PondSpecies.APARTMENT, accessory = PondAccessory.KEYS, quirk = PondQuirk.CLOCK),
    listOf("sweet home") to PondEgg(accessory = PondAccessory.SHOCK_SPEAR, quirk = PondQuirk.EYES),
    listOf("brave-tuber", "brave tuber") to
        PondEgg(accessory = PondAccessory.SWORD_CAMERA, aura = PondAura.CHAT, quirk = PondQuirk.ON_AIR),
    listOf("tokyo revengers", "tokyo卍revengers") to
        PondEgg(accessory = PondAccessory.POMPADOUR, quirk = PondQuirk.REWIND),
    // Everything by Naoki Urasawa
    listOf("monster", "naoki urasawa's monster", "another monster", "mou hitotsu no monster") to
        PondEgg(accessory = PondAccessory.SURGEON_CAP, quirk = PondQuirk.LOOM),
    listOf("20th century boys", "20 seiki shounen") to
        PondEgg(accessory = PondAccessory.GUITAR, aura = PondAura.NOTES, quirk = PondQuirk.FANFARE),
    listOf("21st century boys", "21 seiki shounen") to
        PondEgg(accessory = PondAccessory.PAPER_MASK, aura = PondAura.NOTES, quirk = PondQuirk.LOOM),
    listOf("pluto", "pluto: urasawa") to PondEgg(
        species = PondSpecies.COWFISH,
        accessory = PondAccessory.ANTENNA,
        aura = PondAura.FLOWERS,
        quirk = PondQuirk.BLOOM,
    ),
    listOf("billy bat") to PondEgg(
        species = PondSpecies.BATFISH,
        accessory = PondAccessory.FEDORA,
        aura = PondAura.MOON,
        quirk = PondQuirk.HANG,
    ),
    listOf("master keaton", "keaton") to PondEgg(accessory = PondAccessory.AMPHORA, quirk = PondQuirk.SHINE),
    listOf("yawara") to PondEgg(accessory = PondAccessory.JUDO_BELT, aura = PondAura.PETALS, quirk = PondQuirk.THROW),
    listOf("jigoro") to PondEgg(accessory = PondAccessory.JUDO_BELT, quirk = PondQuirk.THROW),
    listOf("happy!") to
        PondEgg(accessory = PondAccessory.TENNIS_RACKET, aura = PondAura.TENNIS_BALL, quirk = PondQuirk.DASH),
    listOf("pineapple army") to
        PondEgg(species = PondSpecies.PINEAPPLEFISH, accessory = PondAccessory.LEAF_CROWN, quirk = PondQuirk.EXPLOSION),
    listOf("asadora") to PondEgg(
        species = PondSpecies.FLYING_FISH,
        accessory = PondAccessory.GOGGLES,
        aura = PondAura.CLOUDS,
        quirk = PondQuirk.LOOM,
    ),
    listOf("mujirushi", "sign of dreams") to
        PondEgg(accessory = PondAccessory.BERET, aura = PondAura.STARS, quirk = PondQuirk.FRAME),
    listOf("final manga classroom", "last manga classroom", "saigo no manga kyoushitsu") to
        PondEgg(accessory = PondAccessory.PEN_NIB, aura = PondAura.PANELS, quirk = PondQuirk.FOCUS_LINES),
    listOf("nasa") to PondEgg(accessory = PondAccessory.ASTRONAUT_HELMET, aura = PondAura.STARS, quirk = PondQuirk.JET),
    listOf("sneeze", "sneeze: naoki urasawa", "kushami") to
        PondEgg(accessory = PondAccessory.TISSUES, quirk = PondQuirk.SNEEZE),
    listOf("dancing policeman", "odoru keikan") to
        PondEgg(accessory = PondAccessory.POLICE_CAP, aura = PondAura.NOTES, quirk = PondQuirk.DANCE),
    listOf("rock 'n roll band", "rock n roll band") to
        PondEgg(accessory = PondAccessory.GUITAR, aura = PondAura.NOTES, quirk = PondQuirk.DANCE),
    listOf("late night hunger") to PondEgg(accessory = PondAccessory.NOODLES, aura = PondAura.MOON),
    listOf("with love from the major", "shousa yori ai wo komete") to
        PondEgg(accessory = PondAccessory.BUGLE, aura = PondAura.HEARTS),
    listOf("early urasawa", "shoki no urasawa") to PondEgg(accessory = PondAccessory.PENCIL, aura = PondAura.PANELS),
    listOf("tensai-tachi no kyouen", "tensaitachi no kyouen") to
        PondEgg(accessory = PondAccessory.PEN_NIB, aura = PondAura.SPARKLES),
    listOf("afterschool connection") to PondEgg(accessory = PondAccessory.GRAD_CAP, aura = PondAura.HEARTS),
    // More well known titles
    listOf("attack on titan", "shingeki no kyojin") to
        PondEgg(accessory = PondAccessory.RED_SCARF, quirk = PondQuirk.STEAM),
    listOf("fullmetal alchemist", "hagane no renkinjutsushi") to
        PondEgg(accessory = PondAccessory.POCKET_WATCH, quirk = PondQuirk.TRANSMUTE),
    listOf("akira") to PondEgg(accessory = PondAccessory.CAPSULE, quirk = PondQuirk.DASH),
    listOf("tokyo ghoul") to PondEgg(accessory = PondAccessory.RED_TENDRILS, eye = PondEyeStyle.EMBER),
    listOf("parasyte", "kiseijuu") to PondEgg(accessory = PondAccessory.EYE_STALKS, quirk = PondQuirk.EYES),
    listOf("blame!", "blame") to
        PondEgg(accessory = PondAccessory.ANTENNA, aura = PondAura.SIGNAL, quirk = PondQuirk.RAIL),
    listOf("uzumaki") to PondEgg(accessory = PondAccessory.SNAIL_SHELL, quirk = PondQuirk.SPIRAL),
    listOf("hunter x hunter", "hunter×hunter", "hunterxhunter") to
        PondEgg(accessory = PondAccessory.FISHING_ROD, aura = PondAura.WISPS),
    listOf("delicious in dungeon", "dungeon meshi") to
        PondEgg(accessory = PondAccessory.COOK_POT, quirk = PondQuirk.STEAM),
    listOf("vinland saga") to PondEgg(accessory = PondAccessory.DAGGERS, aura = PondAura.SNOW, quirk = PondQuirk.SLASH),
    listOf("made in abyss") to PondEgg(accessory = PondAccessory.LAMP_HELMET, aura = PondAura.FLOWERS),
    listOf("witch hat atelier", "tongari boushi") to
        PondEgg(accessory = PondAccessory.WITCH_HAT, aura = PondAura.STARS, quirk = PondQuirk.TRANSMUTE),
    // The general words
    listOf("pirate", "pirates") to PondEgg(accessory = PondAccessory.EYEPATCH),
    listOf("ninja", "shinobi") to PondEgg(accessory = PondAccessory.HEADBAND),
    listOf("sword", "swords", "blade", "swordsman") to PondEgg(accessory = PondAccessory.SWORD),
    listOf("samurai", "ronin") to PondEgg(accessory = PondAccessory.KATANA),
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
    listOf("soccer", "football", "volleyball", "baseball") to PondEgg(aura = PondAura.BALL),
    listOf("basketball") to PondEgg(aura = PondAura.BASKETBALL),
    listOf("tennis") to PondEgg(accessory = PondAccessory.TENNIS_RACKET, aura = PondAura.TENNIS_BALL),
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
private val WholeTitles = setOf(
    "mad",
    "versus",
    "gon",
    "monster",
    "look back",
    "sweet home",
    "pluto",
    "happy!",
    "nasa",
    "sneeze",
    "kushami",
    "akira",
    "blame!",
    "blame",
)

private fun titleRegex(keyword: String): Regex {
    return if (keyword in WholeTitles) wholeTitleRegex(keyword) else keywordRegex(keyword)
}

internal fun wholeTitleRegex(title: String) = Regex("^${Regex.escape(title)}$")

internal fun keywordRegex(keyword: String) = Regex("(?<![\\p{L}\\p{N}])${Regex.escape(keyword)}(?![\\p{L}\\p{N}])")

private val TitleRegexes = TitleEggs.map { (keywords, egg) -> keywords.map(::titleRegex) to egg }

/**
 * Reads the user's own eggs, written as `keyword = name` pairs separated by commas or new lines, where the name is
 * an accessory, an aura, an eye, a quirk, one of the fish only nods give or "ghost". Pairs that don't read are skipped.
 */
fun parseCustomEggs(text: String): List<Pair<String, PondEgg>> {
    return text.split(',', '\n', ';')
        .mapNotNull { pair ->
            val keyword = pair.substringBefore('=', "").trim().lowercase()
            val name = pair.substringAfter('=', "").let(::partName)
            if (keyword.isEmpty() || name.isEmpty()) return@mapNotNull null
            val egg = when (name) {
                "GHOST" -> PondEgg(ghost = true)
                else -> PondAccessory.entries.firstOrNull { it.name == name }?.let { PondEgg(accessory = it) }
                    ?: PondAura.entries.firstOrNull { it.name == name }?.let { PondEgg(aura = it) }
                    ?: PondEyeStyle.entries.firstOrNull { it.name == name }?.let { PondEgg(eye = it) }
                    ?: PondQuirk.entries.firstOrNull { it.name == name }?.let { PondEgg(quirk = it) }
                    ?: PondSpecies.special.firstOrNull { pondSpeciesName(it) == name }?.let { PondEgg(species = it) }
            }
            egg?.let { keyword to it }
        }
}

/** The name of a part the way the app writes it, from how a user or a pack does. */
internal fun partName(text: String): String = text.trim().uppercase().replace(' ', '_').replace('-', '_')

/** Every built in nod with the name to show it by, for checking one on a sample fish. */
val PondNods: List<Pair<String, PondEgg>> = TitleEggs
    .map { (keywords, egg) -> capitalizedWords(keywords.first()) to egg }
    .distinctBy { (name, _) -> name }

private fun capitalizedWords(text: String): String {
    return text.split(' ').joinToString(" ") { word -> word.replaceFirstChar(Char::uppercase) }
}

/** The name of the species with [id], written like the names of the other parts. */
fun pondSpeciesName(id: String): String = id.substringAfter('.').uppercase()

/** The names the user can give their own eggs, as they would type them. */
val PondEggNames: List<String> =
    PondAccessory.entries.map { it.name }
        .plus(PondAura.entries.map { it.name })
        .plus(PondEyeStyle.entries.map { it.name })
        .plus(PondQuirk.entries.map { it.name })
        .plus(PondSpecies.special.map(::pondSpeciesName))
        .plus("GHOST")
        .map { it.lowercase().replace('_', ' ') }

/**
 * The look of a fish for a title. The user's own eggs win, then the title, then the day, then the genres. Each
 * part can come from a different place, so a dragon title still gets a hat in December. A title that a pack has a nod
 * for only gets that one, so a pack can also take a part away from a built in nod.
 */
fun pondEggFor(
    title: String,
    genres: List<String>,
    readCount: Long,
    addedOn: LocalDate?,
    moment: PondMoment,
    customEggs: CustomEggs,
): PondEgg {
    val lowerTitle = title.lowercase()
    val lowerGenres = genres.map { it.trim().lowercase() }

    val custom = customEggs.own
        .filter { (keyword, _) -> keywordRegex(keyword).containsMatchIn(lowerTitle) }
        .map { it.second }
    val fromPack = customEggs.packs.asReversed()
        .firstNotNullOfOrNull { pack -> pack.nods.firstOrNull { it.matches(lowerTitle) } }
    val fromTitle = if (fromPack != null) {
        listOf(fromPack.egg)
    } else {
        TitleRegexes
            .filter { (regexes, _) -> regexes.any { it.containsMatchIn(lowerTitle) } }
            .map { it.second }
    }
    val fromGenres = GenreEggs.filter { (genre, _) -> genre in lowerGenres }.map { it.second }
    val fromDay = dayEggs(readCount, addedOn, moment)

    val ordered = custom + fromTitle + fromDay + fromGenres
    val withFish = ordered.firstOrNull { it.species != null }
    return PondEgg(
        species = withFish?.species,
        drawing = withFish?.drawing,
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
