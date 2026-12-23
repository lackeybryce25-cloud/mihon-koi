package eu.kanade.domain.nemo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Nods read from a file, so new ones don't need an update of the app. docs/nod-packs.md describes the file. */
class PondPack(val file: PackFile, val nods: List<PackNod>) {
    val id = file.id
    val name = file.name
}

/** The look a pack gives the titles with one of its [titles] in their name, or as their [whole] name. */
class PackNod(val titles: List<String>, whole: Boolean, val egg: PondEgg) {
    private val regexes = titles.map { if (whole) wholeTitleRegex(it.lowercase()) else keywordRegex(it.lowercase()) }

    fun matches(lowerTitle: String): Boolean = regexes.any { it.containsMatchIn(lowerTitle) }
}

/** An item a pack draws, around the spot on the fish that [anchor] names. */
data class PackItem(
    override val name: String,
    val anchor: PackAnchor,
    val parts: List<PackShape>,
) : PondItem

/** The file as it is written. */
@Serializable
data class PackFile(
    val format: Int,
    /** A pack replaces the one with the same id, so a corrected pack takes the place of the first. */
    val id: String,
    val name: String,
    val fish: Map<String, PackFish> = emptyMap(),
    val items: Map<String, PackItemFile> = emptyMap(),
    val nods: List<PackNodFile>,
)

@Serializable
data class PackNodFile(
    val titles: List<String>,
    val whole: Boolean = false,
    val fish: String? = null,
    val item: String? = null,
    val aura: String? = null,
    val eye: String? = null,
    val quirk: String? = null,
    val ghost: Boolean = false,
)

@Serializable
data class PackItemFile(val anchor: PackAnchor = PackAnchor.HEAD_TOP, val parts: List<PackShape>)

@Serializable
enum class PackAnchor {
    @SerialName("head top")
    HEAD_TOP,

    @SerialName("eye")
    EYE,

    @SerialName("back")
    BACK,

    @SerialName("spine")
    SPINE,

    @SerialName("mouth")
    MOUTH,
}

/**
 * One shape: a line [line] thick, or filled in when that is null. The [color] is `#RRGGBB`, `#AARRGGBB` or taken from
 * the color of the fish: `body` for an item, and `shade`, `light` or `glint` for a detail of a fish.
 */
@Serializable
data class PackShape(val path: String, val color: String, val line: Float? = null)

@Serializable
data class PackPoint(val x: Float, val y: Float)

@Serializable
data class PackFin(val path: String, val pivot: PackPoint, val front: Boolean = false)

/** A kind of fish a pack draws, with the same parts as the ones in the app. */
@Serializable
data class PackFish(
    val body: String,
    val fins: List<PackFin> = emptyList(),
    val eye: PackPoint,
    val eyeRadius: Float = 3f,
    val headTop: PackPoint,
    val back: PackPoint,
    val spine: PackPoint,
    val tailRoot: PackPoint,
    val mouth: PackPoint,
    val tailScale: Float = 1f,
    val tails: List<String> = listOf("fork"),
    /** The patterns it can have, or none for a fish that is covered in [details] already. */
    val patterns: List<String> = emptyList(),
    val details: List<PackShape> = emptyList(),
) {
    val tailIds: List<String>
        get() = tails.map { "tail.$it" }
    val patternIds: List<String>
        get() = patterns.map { "pattern.${it.replace(' ', '_')}" }.ifEmpty { listOf(PondPatterns.NONE) }
}

/** Why a pack can't be used, in words that say where in the file to look. */
class BadPackException(message: String) : Exception(message)

/** Reads a pack from the [text] of its file, or throws a [BadPackException] when any part of it is wrong. */
fun parsePondPack(text: String): PondPack {
    val element = try {
        packJson.parseToJsonElement(text)
    } catch (e: SerializationException) {
        throw BadPackException("It is not a nod pack. ${e.firstLine()}")
    }
    return parsePondPack(element)
}

private fun parsePondPack(element: JsonElement): PondPack {
    val format = runCatching { element.jsonObject.getValue("format").jsonPrimitive.int }
        .getOrElse { throw BadPackException("It is not a nod pack") }
    // Read before the rest, as a newer format has parts this version doesn't know
    ensure(format in 1..PACK_FORMAT) { "It needs a newer version of the app" }
    val file = try {
        packJson.decodeFromJsonElement<PackFile>(element)
    } catch (e: IllegalArgumentException) {
        throw BadPackException(e.firstLine())
    }
    return file.toPack()
}

/** Every pack in [stored], as [encodePondPacks] wrote them. One that no longer reads is left out. */
fun decodePondPacks(stored: String): List<PondPack> {
    if (stored.isEmpty()) return emptyList()
    val packs = runCatching { packJson.parseToJsonElement(stored) }.getOrNull() as? JsonArray ?: return emptyList()
    return packs.mapNotNull { pack -> runCatching { parsePondPack(pack) }.getOrNull() }
}

fun encodePondPacks(packs: List<PondPack>): String = packJson.encodeToString(packs.map { it.file })

/** These packs with [pack] as the newest, in place of an earlier one with its id. */
fun List<PondPack>.withPack(pack: PondPack): List<PondPack> = filterNot { it.id == pack.id } + pack

private fun PackFile.toPack(): PondPack {
    ensure(id.isNotBlank() && id.length <= MAX_NAME) { "The id is missing or too long" }
    ensure(name.isNotBlank() && name.length <= MAX_NAME) { "The name is missing or too long" }
    ensure(nods.isNotEmpty()) { "It has no nods" }
    ensure(nods.size <= MAX_NODS) { "It has more than $MAX_NODS nods" }
    ensure(fish.size <= MAX_DRAWINGS && items.size <= MAX_DRAWINGS) { "It has more than $MAX_DRAWINGS drawings" }
    fish.forEach { (fishName, drawing) -> drawing.checkDrawing("Fish \"$fishName\"") }
    items.forEach { (itemName, item) -> item.parts.checkShapes("Item \"$itemName\"", ItemBodyColors) }

    val ownFish = fish.mapKeys { (fishName, _) -> partName(fishName) }
    val ownItems = items.entries.associate { (itemName, item) ->
        partName(itemName) to PackItem(partName(itemName), item.anchor, item.parts)
    }
    return PondPack(file = this, nods = nods.map { it.toNod(ownFish, ownItems) })
}

private fun PackNodFile.toNod(ownFish: Map<String, PackFish>, ownItems: Map<String, PackItem>): PackNod {
    ensure(titles.isNotEmpty() && titles.all { it.isNotBlank() && it.length <= MAX_TITLE }) { "A nod has no title" }
    val nod = "The nod for \"${titles.first()}\""

    val drawing = fish?.let { ownFish[partName(it)] }
    val species = fish?.let { fishName ->
        if (drawing != null) {
            "pack.${partName(fishName).lowercase()}"
        } else {
            findPart(nod, "fish", fishName, PondSpecies.all + PondSpecies.special) { pondSpeciesName(it) }
        }
    }
    val egg = PondEgg(
        species = species,
        drawing = drawing,
        accessory = item?.let { itemName ->
            ownItems[partName(itemName)] ?: findPart(nod, "item", itemName, PondAccessory.entries) { it.name }
        },
        aura = aura?.let { findPart(nod, "aura", it, PondAura.entries) { part -> part.name } },
        ghost = ghost,
        eye = eye?.let { findPart(nod, "eye", it, PondEyeStyle.entries) { part -> part.name } },
        quirk = quirk?.let { findPart(nod, "quirk", it, PondQuirk.entries) { part -> part.name } },
    )
    ensure(egg != PondEgg()) { "$nod is empty" }
    return PackNod(titles.map { it.trim() }, whole, egg)
}

private fun <T> findPart(nod: String, kind: String, wanted: String, parts: List<T>, nameOf: (T) -> String): T {
    return parts.firstOrNull { nameOf(it) == partName(wanted) }
        ?: throw BadPackException("$nod has an unknown $kind, \"$wanted\"")
}

private fun PackFish.checkDrawing(where: String) {
    checkPath("$where, body", body)
    // The fish is scaled to fit its box by the size of its body, which can't be nothing
    val numbers = PathNumbers.findAll(body).map { it.value.toFloat() }.toList()
    val width = numbers.filterIndexed { index, _ -> index % 2 == 0 }.let { it.max() - it.min() }
    val height = numbers.filterIndexed { index, _ -> index % 2 == 1 }.let { it.max() - it.min() }
    ensure(width >= MIN_BODY && height >= MIN_BODY) { "$where has a body that is too small" }
    ensure(fins.size <= MAX_FINS) { "$where has more than $MAX_FINS fins" }
    fins.forEach { checkPath("$where, fin", it.path) }
    ensure((listOf(eye, headTop, back, spine, tailRoot, mouth) + fins.map { it.pivot }).all { it.isNearBox }) {
        "$where has a spot too far from the fish"
    }
    ensure(eyeRadius in 0.5f..12f) { "$where has an eye of the wrong size" }
    ensure(tailScale in 0.2f..3f) { "$where has a tail of the wrong size" }
    ensure(tailIds.isNotEmpty() && tailIds.all { it in PondTails.all }) { "$where has an unknown tail" }
    ensure(patternIds.all { it in PondPatterns.all }) { "$where has an unknown pattern" }
    if (details.isNotEmpty()) details.checkShapes(where, DetailBodyColors)
}

private fun List<PackShape>.checkShapes(where: String, bodyColors: Set<String>) {
    ensure(isNotEmpty()) { "$where has no shapes" }
    ensure(size <= MAX_SHAPES) { "$where has more than $MAX_SHAPES shapes" }
    forEachIndexed { index, shape ->
        val spot = "$where, shape ${index + 1}"
        checkPath(spot, shape.path)
        ensure(shape.color in bodyColors || HexColor.matches(shape.color)) {
            "$spot has an unknown color, \"${shape.color}\""
        }
        ensure(shape.line == null || shape.line in 0.1f..30f) { "$spot has a line of the wrong width" }
    }
}

/**
 * Checks that [path] only has absolute M, L, C, Q and Z commands with all their points and none far outside the box,
 * since the size of a fish is read straight from those numbers.
 */
private fun checkPath(where: String, path: String) {
    ensure(path.startsWith("M")) { "$where has a path that doesn't start with M" }
    ensure(path.length <= MAX_PATH) { "$where has a path that is too long" }
    val covered = PathCommands.findAll(path).sumOf { it.value.length }
    ensure(covered == path.length) { "$where has a path that doesn't read" }
    PathCommands.findAll(path).forEach { command ->
        val numbers = PathNumbers.findAll(command.value).map { it.value.toFloat() }.toList()
        val perPart = PointNumbers.getValue(command.value.first())
        val isWhole = if (perPart == 0) numbers.isEmpty() else numbers.isNotEmpty() && numbers.size % perPart == 0
        ensure(isWhole) { "$where has a path with a point missing" }
        ensure(numbers.all { it in BoxReach }) { "$where has a path that goes too far from the fish" }
    }
}

private inline fun ensure(isRight: Boolean, problem: () -> String) {
    if (!isRight) throw BadPackException(problem())
}

private val PackPoint.isNearBox: Boolean
    get() = x in BoxReach && y in BoxReach

private fun Exception.firstLine(): String = message.orEmpty().lineSequence().first()

private val ItemBodyColors = setOf("body")
private val DetailBodyColors = setOf("shade", "light", "glint")

private const val PACK_FORMAT = 1
private const val MAX_NAME = 60
private const val MAX_TITLE = 200
private const val MAX_NODS = 200
private const val MAX_DRAWINGS = 100
private const val MAX_SHAPES = 80
private const val MAX_FINS = 16
private const val MAX_PATH = 4_000
private const val MIN_BODY = 20f

private val BoxReach = -200f..320f
private val HexColor = Regex("#([0-9A-Fa-f]{2})?[0-9A-Fa-f]{6}")
private val PathNumbers = Regex("""-?\d+(?:\.\d+)?""")
private val PathCommands = Regex("""[MLCQZ](?:[ ,]*-?\d+(?:\.\d+)?(?![\d.]))*[ ,]*""")
private val PointNumbers = mapOf('M' to 2, 'L' to 2, 'C' to 6, 'Q' to 4, 'Z' to 0)

private val packJson = Json
