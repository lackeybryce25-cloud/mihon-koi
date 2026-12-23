package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.nemo.CustomEggs
import eu.kanade.domain.nemo.POND_PELLET_CAP
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondMoment
import eu.kanade.domain.nemo.PondSchool
import eu.kanade.domain.nemo.PondSize
import eu.kanade.domain.nemo.PondSwim
import eu.kanade.domain.nemo.PondTempo
import eu.kanade.domain.nemo.asFinished
import eu.kanade.domain.nemo.claimPellets
import eu.kanade.domain.nemo.decodePondPacks
import eu.kanade.domain.nemo.fishForFood
import eu.kanade.domain.nemo.foodHeightAt
import eu.kanade.domain.nemo.isLivingPondCategory
import eu.kanade.domain.nemo.isUpsideDownDay
import eu.kanade.domain.nemo.parseCustomEggs
import eu.kanade.domain.nemo.pondSwimFor
import eu.kanade.domain.nemo.toPondFish
import eu.kanade.domain.nemo.toPondSchool
import eu.kanade.domain.nemo.visitorFor
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.more.stats.data.ReadingActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Favorite
import mihon.icons.materialsymbols.rounded.KeyboardArrowDown
import mihon.icons.materialsymbols.rounded.KeyboardArrowUp
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Clock

/**
 * The pond at the top of the library, when it is turned on: the living pond for the Reading category, where each
 * title being read is a fish, and an aquarium for the other categories. [manga] is what the category shows now.
 */
@Composable
fun LibraryPond(
    category: Category?,
    manga: List<LibraryManga>,
    onOpenManga: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val enabled by preferences.livingPond.collectAsState()
    val collapsed by preferences.livingPondCollapsed.collectAsState()
    val size by preferences.pondSize.collectAsState()
    if (!enabled || category == null) return

    // Outside the fish themes the pond still shows, in the theme's own colors
    val appTheme = LocalDecoratedTheme.current ?: AppTheme.DEFAULT
    val aquariumPicks = remember { mutableMapOf<Long, List<Long>>() }
    val moment = rememberPondMoment(withStreak = !collapsed)
    val customEggs = rememberCustomEggs()
    val decorations = rememberPondDecorations(size)

    PondShell(
        collapsed = collapsed,
        onCollapsedChange = { preferences.livingPondCollapsed.set(it) },
        modifier = modifier,
    ) {
        if (isLivingPondCategory(category.name)) {
            val savedEggs by preferences.unhatchedEggs.collectAsState()
            val unhatched = remember(savedEggs) { savedEggs.mapNotNullTo(HashSet()) { it.toLongOrNull() } }
            val school = remember(manga, moment, customEggs, unhatched) {
                manga.toPondSchool(moment, ZoneId.systemDefault(), customEggs, unhatched = unhatched)
            }
            LaunchedEffect(manga, unhatched) {
                val absent = unhatched - manga.mapTo(HashSet()) { it.id }
                if (absent.isEmpty()) return@LaunchedEffect

                val gone = forgottenMangaIds(context, absent.toList()).mapTo(HashSet()) { it.toString() }
                if (gone.isNotEmpty()) preferences.unhatchedEggs.set(preferences.unhatchedEggs.get() - gone)
            }
            val byId = remember(manga) { manga.associateBy { it.id } }
            val leaving = remember { mutableStateListOf<LeavingFish>() }
            LaunchedEffect(school) {
                sendOffFinished(
                    context = context,
                    categoryId = category.id,
                    finishedName = AnilistListStatus.COMPLETED.categoryName,
                    school = school,
                    byId = byId,
                    leaving = leaving,
                )
            }
            LivingPond(
                appTheme = appTheme,
                school = school,
                moment = moment,
                positions = preferences.pondPositions,
                forgotten = { absent -> forgottenMangaIds(context, absent) },
                colorsOf = { fish -> rememberCoverColors(byId.getValue(fish.titleId).manga) },
                newlyOut = MR.strings.pond_fish_new_chapters,
                onOpen = onOpenManga,
                leaving = leaving,
                onLeft = { id -> leaving.removeAll { it.fish.titleId == id } },
                onHatched = { id -> preferences.unhatchedEggs.set(preferences.unhatchedEggs.get() - id.toString()) },
                decorations = decorations,
                height = size.livingHeightDp.dp,
            )
        } else {
            val swimmers by preferences.aquariumFish.collectAsState()
            val byId = remember(manga) { manga.associateBy { it.id } }
            val zone = remember { ZoneId.systemDefault() }
            val finished = category.name.trim().equals(AnilistListStatus.COMPLETED.categoryName, ignoreCase = true)
            // The finished titles shown are the ones read most recently, so a series just finished turns up first
            val candidates = remember(manga, finished) {
                val ordered = if (finished) {
                    manga.sortedByDescending { it.lastRead?.epochSeconds ?: Long.MIN_VALUE }
                } else {
                    manga
                }
                ordered.map { it.id }
            }
            PondAquarium(
                appTheme = appTheme,
                candidates = candidates,
                recentFirst = finished,
                memory = aquariumPicks,
                memoryKey = category.id,
                swimmers = swimmers,
                fishOf = { id ->
                    val fish = byId.getValue(id).toPondFish(moment, zone, customEggs)
                    if (finished) fish.asFinished(newest = id == candidates.firstOrNull()) else fish
                },
                colorsOf = { fish -> rememberCoverColors(byId.getValue(fish.titleId).manga) },
                upsideDown = moment.isUpsideDownDay,
                waterTint = waterTintFor(category.name),
                decorations = decorations,
                height = size.aquariumHeightDp.dp,
                onOpen = onOpenManga,
            )
        }
    }
}

/** Holds a pond, which the user can fold away to a thin strip and unfold again. */
@Composable
internal fun PondShell(
    collapsed: Boolean,
    onCollapsedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        if (collapsed) {
            CollapsedPond(onExpand = { onCollapsedChange(false) })
        } else {
            content()
            IconButton(
                onClick = { onCollapsedChange(true) },
                modifier = Modifier.align(Alignment.TopEnd).size(CollapseButtonSize),
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(MR.strings.pond_collapse),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

/**
 * The day, the hour and the reading streak the fish dress for. The streak comes from the whole history, so it is read
 * once while the pond is shown and again when the app comes back, and not each time the pond is shown. The day and the
 * hour are read again then too, so night and holiday looks don't go stale.
 */
@Composable
internal fun rememberPondMoment(withStreak: Boolean): PondMoment {
    val context = LocalContext.current
    var streak by remember { mutableIntStateOf(0) }
    var resumes by remember { mutableIntStateOf(0) }
    var loadedAt by remember { mutableIntStateOf(-1) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumes++ }
    LaunchedEffect(withStreak, resumes) {
        if (!withStreak || loadedAt == resumes) return@LaunchedEffect
        streak = loadStreak(context)
        loadedAt = resumes
    }
    return remember(streak, resumes) {
        val now = LocalDateTime.now()
        PondMoment(today = now.toLocalDate(), hour = now.hour, streak = streak)
    }
}

/** The easter eggs and nod packs of the user, read again when they change. */
@Composable
internal fun rememberCustomEggs(): CustomEggs {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val eggsText by preferences.pondEggs.collectAsState()
    val packsText by preferences.pondPacks.collectAsState()
    return remember(eggsText, packsText) {
        CustomEggs(own = parseCustomEggs(eggsText), packs = decodePondPacks(packsText))
    }
}

@Composable
private fun CollapsedPond(onExpand: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(CollapsedHeight)
            .clip(RoundedCornerShape(bottomStart = PondCorner, bottomEnd = PondCorner))
            .background(colors.primaryContainer)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(MR.strings.pond_collapsed),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onPrimaryContainer,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onExpand, modifier = Modifier.size(CollapseButtonSize)) {
            Icon(
                imageVector = MaterialSymbols.Rounded.KeyboardArrowDown,
                contentDescription = stringResource(MR.strings.pond_expand),
                tint = colors.onPrimaryContainer,
            )
        }
    }
}

/** Turns the chapters read today that have not been paid yet into pellets for the pond. */
private suspend fun claimReadingPellets(context: Context) = withContext(Dispatchers.IO) {
    // The pond is only decoration, so a history that can't be read just means no new food
    try {
        val zone = TimeZone.currentSystemDefault()
        val today = Clock.System.now().toLocalDateTime(zone).date
        val readToday = context.appGraph.getHistory.countReadSince(today.atStartOfDayIn(zone))

        val preferences = context.appGraph.nemoPreferences
        val claimedToday = if (preferences.pondPelletDay.get() == today.toString()) {
            preferences.pondPelletsClaimed.get()
        } else {
            0
        }
        val claim = claimPellets(readToday, claimedToday, preferences.pondPellets.get(), POND_PELLET_CAP)
        preferences.pondPellets.set(claim.balance)
        preferences.pondPelletsClaimed.set(claim.claimed)
        preferences.pondPelletDay.set(today.toString())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        logcat(LogPriority.ERROR, e) { "Could not turn today's reading into fish food" }
    }
}

/** The reading streak in days, or 0 when the history can't be read. */
private suspend fun loadStreak(context: Context): Int = withContext(Dispatchers.IO) {
    // A streak is only decoration, so a history that can't be read just means no sparkles
    runCatching {
        val zone = TimeZone.currentSystemDefault()
        ReadingActivity.from(
            history = context.appGraph.getHistory.subscribe("").first(),
            today = Clock.System.now().toLocalDateTime(zone).date,
            zone = zone,
        ).currentStreak
    }.getOrDefault(0)
}

/** The tint of the water for a category, which is dim for the titles put aside. */
internal fun waterTintFor(categoryName: String): Color? {
    return when (categoryName.trim().lowercase()) {
        AnilistListStatus.PAUSED.categoryName.lowercase(),
        AnilistListStatus.DROPPED.categoryName.lowercase(),
        -> Color.Black.copy(alpha = DIM_WATER)
        else -> null
    }
}

/** Which of the [absent] titles are gone from the library altogether, so their saved places can go too. */
private suspend fun forgottenMangaIds(context: Context, absent: List<Long>): List<Long> {
    // A title that is only in another category still keeps its place
    val inLibrary = runCatching { context.appGraph.getFavorites.await().mapTo(HashSet<Long>()) { it.id } }
        .getOrNull()
        ?: return emptyList()
    return absent.filter { it !in inLibrary }
}

/**
 * Each title as a fish: bigger the further through it, glowing when something new is out and dressed up by its easter
 * eggs. Fish drift around a spot that can be dragged, tapping one opens its title and tapping the water feeds them.
 * [positions] keeps the spots, and [forgotten] says which titles that left are no longer worth a spot.
 */
@Composable
internal fun LivingPond(
    appTheme: AppTheme,
    school: PondSchool,
    moment: PondMoment,
    positions: Preference<Set<String>>,
    forgotten: suspend (absent: List<Long>) -> List<Long>,
    colorsOf: @Composable (PondFish) -> State<Pair<Color, Color>?>,
    newlyOut: StringResource,
    onOpen: (Long) -> Unit,
    leaving: List<LeavingFish> = emptyList(),
    onLeft: (Long) -> Unit = {},
    onHatched: (Long) -> Unit = {},
    decorations: ShownDecorations = ShownDecorations.None,
    height: Dp = PondSize.HALF.livingHeightDp.dp,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val pellets by preferences.pondPellets.collectAsState()
    val visitorsOn by preferences.pondVisitors.collectAsState()
    val visitor = remember(moment, visitorsOn) { if (visitorsOn) visitorFor(moment.today, moment.hour) else null }
    val visitPhase = visitor?.let { rememberVisitPhase(it) }

    // Chapters read since the pond was last on screen turn into food
    var resumes by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumes++ }
    LaunchedEffect(resumes) {
        if (resumes > 0) claimReadingPellets(context)
    }

    val homes = remember {
        mutableStateMapOf<Long, Offset>().apply {
            positions.get().forEach { line ->
                val parts = line.split('|')
                val id = parts.getOrNull(0)?.toLongOrNull() ?: return@forEach
                val x = parts.getOrNull(1)?.toFloatOrNull() ?: return@forEach
                val y = parts.getOrNull(2)?.toFloatOrNull() ?: return@forEach
                put(id, Offset(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f)))
            }
        }
    }
    fun saveHomes() {
        positions.set(
            homes.entries.take(MAX_SAVED_HOMES).map { (id, home) -> "$id|${home.x}|${home.y}" }.toSet(),
        )
    }

    // Titles that left would keep a place, and the saved places would fill up with them
    LaunchedEffect(school) {
        val shown = school.fish.mapTo(HashSet()) { it.titleId }
        val absent = homes.keys.filter { it !in shown }
        if (absent.isEmpty()) return@LaunchedEffect

        val gone = forgotten(absent)
        if (gone.isEmpty()) return@LaunchedEffect

        gone.forEach { id -> homes.remove(id) }
        saveHomes()
    }

    val transition = rememberInfiniteTransition(label = "living pond")
    val drift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(DRIFT_MILLIS, easing = LinearEasing)),
        label = "drift",
    )
    val slowDrift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SLOW_DRIFT_MILLIS, easing = LinearEasing)),
        label = "slow drift",
    )
    val quickDrift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(QUICK_DRIFT_MILLIS, easing = LinearEasing)),
        label = "quick drift",
    )
    val sparkle = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(AURA_MILLIS, easing = LinearEasing)),
        label = "aura",
    )
    val glow = transition.animateFloat(
        initialValue = GLOW_LOW,
        targetValue = GLOW_HIGH,
        animationSpec = infiniteRepeatable(tween(GLOW_PULSE_MILLIS), RepeatMode.Reverse),
        label = "glow",
    )

    val quirks = rememberQuirkTurns(school.fish)
    val food = remember { mutableStateListOf<Food>() }
    val hearts = remember { mutableStateListOf<Heart>() }
    // The pellet each fish is going for, by title. A fish that is dragged drops its chase
    val chases = remember { mutableStateMapOf<Long, Chase>() }
    // Where the fish that just hatched came out, until they start swimming from there
    val hatchedAt = remember { mutableStateMapOf<Long, Offset>() }
    val haptic = LocalHapticFeedback.current
    var lastTickMillis by remember { mutableLongStateOf(0L) }
    val upsideDown = moment.isUpsideDownDay
    val faces = swimmerFaces(appTheme)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(bottomStart = PondCorner, bottomEnd = PondCorner))
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.surface))),
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        // The widest a fish sways, kept clear of the sides so a fish at the edge isn't swept out of the pond
        val sideMarginPx = with(density) { DRIFT_DISTANCE.toPx() } * PondSwim.REACH_X.endInclusive
        val topPx = with(density) { HAT_ROOM.toPx() }
        val edgePx = with(density) { EdgeRoom.toPx() }

        fun spotOf(fish: PondFish): FishSpot {
            val width = pondFishWidth(fish.progress)
            val (fishWidthPx, fishHeightPx) = with(density) { width.toPx() to pondFishHeight(width).toPx() }
            return FishSpot(
                width = width,
                widthPx = fishWidthPx,
                heightPx = fishHeightPx,
                roomX = (widthPx - fishWidthPx - 2f * sideMarginPx).coerceAtLeast(1f),
                roomY = (heightPx - fishHeightPx - topPx - edgePx).coerceAtLeast(1f),
            )
        }

        /** Where a fish sits when it is not swaying, which is close enough to tell which one is nearest. */
        fun homeCenter(index: Int, fish: PondFish): Offset {
            val spot = spotOf(fish)
            val home = homes[fish.titleId] ?: defaultHome(index)
            return Offset(
                sideMarginPx + home.x * spot.roomX + spot.widthPx / 2f,
                topPx + home.y * spot.roomY + spot.heightPx / 2f,
            )
        }

        fun movedHome(fish: PondFish, index: Int, by: Offset, spot: FishSpot): Offset {
            val start = homes[fish.titleId] ?: defaultHome(index)
            return Offset(
                (start.x + by.x / spot.roomX).coerceIn(0f, 1f),
                (start.y + by.y / spot.roomY).coerceIn(0f, 1f),
            )
        }

        /** Answers a tap on the visitor with a heart, which costs no food. */
        fun greetVisitor(tap: Offset): Boolean {
            if (visitor == null || visitPhase == null) return false
            if (!visitorAt(tap, visitor, visitPhase.value, Size(widthPx, heightPx))) return false

            hearts.add(Heart(Random.nextLong(), tap.x, tap.y))
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            return true
        }

        fun feed(tap: Offset) {
            val bank = preferences.pondPellets.get()
            if (bank <= 0 || food.size >= MAX_FOOD) return

            preferences.pondPellets.set(bank - 1)

            val distances = school.fish.mapIndexed { index, fish -> (homeCenter(index, fish) - tap).getDistance() }
            val hungry = fishForFood(distances)
            val pellet = Food(Random.nextLong(), tap.x, tap.y, eaten = hungry.isNotEmpty())
            food.add(pellet)
            val meeting = Offset(tap.x, foodHeightAt(tap.y, heightPx, CHASE_MILLIS, FOOD_SINK_MILLIS))
            hungry.forEach { index -> chases[school.fish[index].titleId] = Chase(pellet.id, meeting) }
        }

        // Under the fish, so a tap on a fish opens it, a tap on the water feeds and only a long press moves decorations
        val mover = rememberDecorationMover(decorations)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(school, visitor, widthPx, heightPx) {
                    detectTapGestures { tap -> if (!greetVisitor(tap)) feed(tap) }
                }
                .movableDecorations(decorations, LIVING_POND_DECORATION_SHARE, mover),
        )
        BubbleField(modifier = Modifier.fillMaxSize())
        PondDecorations(decorations, LIVING_POND_DECORATION_SHARE, mover, Modifier.fillMaxSize())
        if (visitor != null && visitPhase != null) PondVisitorLayer(visitor, visitPhase, Modifier.fillMaxSize())
        val eggHeightPx = with(density) { EggHeight.toPx() }
        school.eggs.forEach { title ->
            key(title.titleId) {
                PondEggOnFloor(
                    title = title,
                    colors = eggColors(title, colorsOf),
                    center = eggCenter(title.titleId, widthPx, heightPx, eggHeightPx),
                    time = drift,
                    onOpen = { onOpen(title.titleId) },
                )
            }
        }
        school.hatching.forEach { title ->
            key(title.titleId) {
                val center = eggCenter(title.titleId, widthPx, heightPx, eggHeightPx)
                HatchingEgg(
                    titleId = title.titleId,
                    colors = eggColors(title, colorsOf),
                    center = center,
                    onHatched = {
                        hatchedAt[title.titleId] = center
                        hearts.add(Heart(Random.nextLong(), center.x, center.y))
                        onHatched(title.titleId)
                    },
                )
            }
        }
        food.forEach { pellet ->
            key(pellet.id) {
                FoodPellet(pellet, floor = heightPx, color = colors.primary, onEaten = { food.remove(pellet) })
            }
        }
        school.fish.forEachIndexed { index, fish ->
            key(fish.titleId) {
                val spot = spotOf(fish)
                val bornAt = remember { hatchedAt[fish.titleId] }
                LaunchedEffect(Unit) { hatchedAt.remove(fish.titleId) }
                val swim = remember(fish.titleId, fish.resting, fish.egg.ghost) {
                    pondSwimFor(fish.titleId).forState(resting = fish.resting, ghost = fish.egg.ghost)
                }
                LivingFish(
                    fish = fish,
                    colorsOf = colorsOf,
                    newlyOut = newlyOut,
                    index = index,
                    width = spot.width,
                    home = { homes[fish.titleId] ?: defaultHome(index) },
                    swim = swim,
                    fishWidthPx = spot.widthPx,
                    fishHeightPx = spot.heightPx,
                    roomX = spot.roomX,
                    roomY = spot.roomY,
                    sideMarginPx = sideMarginPx,
                    topPx = topPx,
                    drift = when (swim.tempo) {
                        PondTempo.SLOW -> slowDrift
                        PondTempo.STEADY -> drift
                        PondTempo.QUICK -> quickDrift
                    },
                    sparkle = sparkle,
                    glow = glow,
                    chase = chases[fish.titleId],
                    bornAt = bornAt,
                    upsideDown = upsideDown,
                    face = faces?.get(fish.titleId.mod(faces.size)),
                    glowTheme = appTheme == AppTheme.GLOW,
                    quirkProgress = { quirks.progressOf(fish.titleId) },
                    onOpen = { onOpen(fish.titleId) },
                    onNibble = { at ->
                        hearts.add(Heart(Random.nextLong(), at.x, at.y))
                        val now = System.currentTimeMillis()
                        if (now - lastTickMillis >= TICK_GAP_MILLIS) {
                            lastTickMillis = now
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDragStart = { pull ->
                        // The fish stays under the finger: the chase so far becomes part of where it lives
                        chases.remove(fish.titleId)
                        homes[fish.titleId] = movedHome(fish, index, pull, spot)
                    },
                    onDrag = { amount ->
                        homes[fish.titleId] = movedHome(fish, index, amount, spot)
                    },
                    onDragEnd = ::saveHomes,
                )
            }
        }
        leaving.forEachIndexed { index, gone ->
            key(gone.fish.titleId) {
                val spot = spotOf(gone.fish)
                val home = homes[gone.fish.titleId] ?: Offset(FAREWELL_HOME, FAREWELL_HOME)
                FarewellFish(
                    gone = gone,
                    index = index,
                    width = spot.width,
                    left = sideMarginPx + home.x * spot.roomX,
                    top = topPx + home.y * spot.roomY,
                    fishWidthPx = spot.widthPx,
                    pondWidthPx = widthPx,
                    bobPx = with(density) { DRIFT_DISTANCE.toPx() },
                    leavesRight = home.x >= FAREWELL_HOME,
                    sparkle = sparkle,
                    upsideDown = upsideDown,
                    face = faces?.get(gone.fish.titleId.mod(faces.size)),
                    onDone = { onLeft(gone.fish.titleId) },
                )
            }
        }
        hearts.forEach { heart ->
            key(heart.id) {
                NibbleHeart(heart, color = colors.tertiary, onDone = { hearts.remove(heart) })
            }
        }
        PelletCount(pellets, modifier = Modifier.align(Alignment.TopStart))
        if (school.overflow > 0) {
            Text(
                text = stringResource(MR.strings.pond_more_fish, school.overflow),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onPrimaryContainer,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = EdgeRoom)
                    .background(colors.primaryContainer, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
        PondEdge(appTheme, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/** The shell and spots of a title's egg, from its cover, or a koi's colors when the cover has too little color. */
@Composable
private fun eggColors(
    title: PondFish,
    colorsOf: @Composable (PondFish) -> State<Pair<Color, Color>?>,
): Pair<Color, Color> {
    val coverColors by colorsOf(title)
    val palette = koiFor(AppTheme.DEFAULT)
    val koi = palette[title.titleId.mod(palette.size)]
    return coverColors ?: (koi.body to koi.stripes)
}

/** A spread of starting spots, so new fish don't pile up on each other. */
private fun defaultHome(index: Int): Offset {
    val x = (index * GOLDEN_STEP + HOME_START) % 1f
    val y = (index % HOME_ROWS) / (HOME_ROWS - 1f)
    return Offset(x, y)
}

@Composable
private fun LivingFish(
    fish: PondFish,
    colorsOf: @Composable (PondFish) -> State<Pair<Color, Color>?>,
    newlyOut: StringResource,
    index: Int,
    width: Dp,
    home: () -> Offset,
    swim: PondSwim,
    fishWidthPx: Float,
    fishHeightPx: Float,
    roomX: Float,
    roomY: Float,
    sideMarginPx: Float,
    topPx: Float,
    drift: State<Float>,
    sparkle: State<Float>,
    glow: State<Float>,
    chase: Chase?,
    bornAt: Offset?,
    upsideDown: Boolean,
    face: String?,
    glowTheme: Boolean,
    quirkProgress: () -> Float?,
    onOpen: () -> Unit,
    onNibble: (Offset) -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val driftPx = with(density) { DRIFT_DISTANCE.toPx() }
    // The gestures outlive a recomposition, so they call whatever the latest callbacks are
    val currentOnOpen by rememberUpdatedState(onOpen)
    val currentOnNibble by rememberUpdatedState(onNibble)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val newlyOutDescription = stringResource(newlyOut)
    val coverColors by colorsOf(fish)
    val palette = koiFor(AppTheme.DEFAULT)
    val body = coverColors?.first ?: palette[index % palette.size].body
    val stripes = coverColors?.second ?: palette[index % palette.size].stripes
    // Each fish keeps its own rhythm so the school doesn't move as one
    val phase = (index * PHASE_STEP + swim.phase) % 1f

    // How far a fish has swum off its place towards food. It is an offset on top of the sway and is never saved
    val fromEgg = remember {
        val spot = home()
        bornAt?.let {
            val restingX = sideMarginPx + spot.x * roomX + fishWidthPx / 2f
            val restingY = topPx + spot.y * roomY + fishHeightPx / 2f
            Offset(it.x - restingX, it.y - restingY)
        }
    }
    val pullX = remember { Animatable(fromEgg?.x ?: 0f) }
    val pullY = remember { Animatable(fromEgg?.y ?: 0f) }
    val swell = remember { Animatable(if (fromEgg == null) 1f else HATCHLING_SIZE) }
    var facingFood by remember { mutableStateOf<Boolean?>(null) }
    val scope = rememberCoroutineScope()
    var leavingEgg by remember { mutableStateOf(fromEgg != null) }
    LaunchedEffect(Unit) {
        if (fromEgg != null) swell.animateTo(1f, tween(HATCHLING_MILLIS))
    }
    LaunchedEffect(chase) {
        if (chase == null) {
            if (leavingEgg) {
                leavingEgg = false
                swimPull(pullX, pullY, Offset.Zero, HATCHLING_MILLIS)
                return@LaunchedEffect
            }
            pullX.snapTo(0f)
            pullY.snapTo(0f)
            return@LaunchedEffect
        }

        val turn = (drift.value + phase) * 2f * PI.toFloat()
        val spot = home()
        val here = Offset(
            sideMarginPx + spot.x * roomX + fishWidthPx / 2f + sin(turn) * driftPx * swim.reachX,
            topPx + spot.y * roomY + fishHeightPx / 2f + cos(turn * swim.bobs) * driftPx * swim.reachY,
        )
        val toRight = chase.target.x >= here.x
        facingFood = toRight
        // The mouth, not the middle of the fish, is what reaches the pellet
        val mouth = fishWidthPx * MOUTH_REACH * if (toRight) 1f else -1f
        val goal = Offset(chase.target.x - mouth, chase.target.y) - here
        try {
            swimPull(pullX, pullY, goal, CHASE_MILLIS)
            currentOnNibble(chase.target)
            swell.animateTo(SWELL_SIZE, tween(SWELL_MILLIS))
            swell.animateTo(1f, spring())
            delay(NIBBLE_HOLD_MILLIS)
            swimPull(pullX, pullY, Offset.Zero, RETURN_MILLIS)
        } finally {
            facingFood = null
        }
    }

    PondFishWithTitle(
        fish = fish,
        width = width,
        body = body,
        stripes = stripes,
        face = face,
        sparkle = sparkle,
        movingRight = { facingFood ?: (cos((drift.value + phase) * 2f * PI.toFloat()) > 0f) },
        upsideDown = upsideDown,
        glow = when {
            fish.hasNewChapters -> Modifier.pulsingGlow(colors.tertiary) { glow.value }
            glowTheme -> Modifier.glowBehind(colors.primary)
            else -> Modifier
        },
        quirkProgress = quirkProgress,
        modifier = Modifier
            .offset {
                val spot = home()
                IntOffset((sideMarginPx + spot.x * roomX).roundToInt(), (topPx + spot.y * roomY).roundToInt())
            }
            .graphicsLayer {
                val turn = (drift.value + phase) * 2f * PI.toFloat()
                translationX = sin(turn) * driftPx * swim.reachX + pullX.value
                translationY = cos(turn * swim.bobs) * driftPx * swim.reachY + pullY.value
                scaleX = swell.value
                scaleY = swell.value
            }
            // The title is read out by its label, and a screen reader can open it without the tap
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (fish.hasNewChapters) stateDescription = newlyOutDescription
                onClick {
                    currentOnOpen()
                    true
                }
            }
            .pointerInput(fish.titleId) { detectTapGestures { currentOnOpen() } }
            .pointerInput(fish.titleId) {
                val stop: () -> Unit = { currentOnDragEnd() }
                detectDragGestures(
                    onDragStart = {
                        val pulled = Offset(pullX.value, pullY.value)
                        // Straight away, so the fish does not show the old pull and the new place together
                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            pullX.snapTo(0f)
                            pullY.snapTo(0f)
                        }
                        currentOnDragStart(pulled)
                    },
                    onDragEnd = stop,
                    onDragCancel = stop,
                ) { change, amount ->
                    change.consume()
                    currentOnDrag(amount)
                }
            },
    )
}

/** A neglected fish drifts less, and a ghost floats a little higher and lower than the others. */
private fun PondSwim.forState(resting: Boolean, ghost: Boolean): PondSwim = when {
    resting -> copy(reachX = reachX * REST_REACH, reachY = reachY * REST_REACH)
    ghost -> copy(reachY = reachY * GHOST_FLOAT)
    else -> this
}

/** A soft light behind a fish, as strong as [strength] says, which is only read while drawing. */
private fun Modifier.pulsingGlow(color: Color, strength: () -> Float): Modifier = drawBehind {
    val radius = size.maxDimension
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(alpha = (PULSE_ALPHA * strength()).coerceIn(0f, 1f)), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
    )
}

/** The room a fish has in the pond and its size, in pixels. */
private data class FishSpot(val width: Dp, val widthPx: Float, val heightPx: Float, val roomX: Float, val roomY: Float)

/** [eaten] is set when a fish is on its way, so the pellet is gone when the fish gets there. */
private data class Food(val id: Long, val x: Float, val y: Float, val eaten: Boolean)

/** A fish going for the pellet [pellet], to meet it at [target] in the pond. */
private data class Chase(val pellet: Long, val target: Offset)

private data class Heart(val id: Long, val x: Float, val y: Float)

private suspend fun swimPull(
    pullX: Animatable<Float, AnimationVector1D>,
    pullY: Animatable<Float, AnimationVector1D>,
    to: Offset,
    millis: Int,
) = coroutineScope {
    val spec = tween<Float>(millis, easing = FastOutSlowInEasing)
    launch { pullX.animateTo(to.x, spec) }
    launch { pullY.animateTo(to.y, spec) }
}

/** A pellet of food sinking from where the pond was tapped, gone when a fish eats it or it reaches the bottom. */
@Composable
private fun FoodPellet(food: Food, floor: Float, color: Color, onEaten: () -> Unit) {
    val y = remember { Animatable(food.y) }
    LaunchedEffect(Unit) {
        if (food.eaten) {
            val meeting = foodHeightAt(food.y, floor, CHASE_MILLIS, FOOD_SINK_MILLIS)
            y.animateTo(meeting, tween(durationMillis = CHASE_MILLIS, easing = LinearEasing))
        } else {
            y.animateTo(floor, tween(durationMillis = FOOD_SINK_MILLIS, easing = LinearEasing))
        }
        onEaten()
    }
    Box(
        modifier = Modifier
            .size(FoodSize)
            .graphicsLayer {
                translationX = food.x
                translationY = y.value
            }
            .background(color, CircleShape),
    )
}

/** How much food is in the bank, which is spent one pellet at a time by tapping the water. */
@Composable
private fun PelletCount(pellets: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(MR.strings.pond_pellets, pellets)
    Row(
        modifier = modifier
            .padding(8.dp)
            .alpha(if (pellets > 0) 1f else EMPTY_BANK_ALPHA)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(FoodSize).background(colors.primary, CircleShape))
        Text(text = pellets.toString(), style = MaterialTheme.typography.labelSmall, color = colors.onPrimaryContainer)
    }
}

/** A small heart that rises from where a fish ate and fades. */
@Composable
private fun NibbleHeart(heart: Heart, color: Color, onDone: () -> Unit) {
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, tween(durationMillis = HEART_MILLIS, easing = LinearEasing))
        onDone()
    }
    val risePx = with(LocalDensity.current) { HEART_RISE.toPx() }
    Icon(
        imageVector = MaterialSymbols.Rounded.Favorite,
        contentDescription = null,
        tint = color,
        modifier = Modifier
            .size(HeartSize)
            .graphicsLayer {
                translationX = heart.x - size.width / 2f
                translationY = heart.y - size.height - rise.value * risePx
                alpha = 1f - rise.value
            },
    )
}

private val CollapsedHeight = 32.dp
private val CollapseButtonSize = 32.dp
internal val HAT_ROOM = 16.dp
internal val EdgeRoom = 12.dp
private val DRIFT_DISTANCE = 6.dp
private val FoodSize = 6.dp
private val HeartSize = 12.dp
private val HEART_RISE = 20.dp
private const val DIM_WATER = 0.12f
private const val MAX_SAVED_HOMES = 300
private const val DRIFT_MILLIS = 14_000
private const val SLOW_DRIFT_MILLIS = 22_000
private const val QUICK_DRIFT_MILLIS = 9_000
internal const val AURA_MILLIS = 3_000
private const val GLOW_PULSE_MILLIS = 1_400
private const val GLOW_LOW = 0.6f
private const val GLOW_HIGH = 1.6f
private const val PULSE_ALPHA = 0.4f
private const val MAX_FOOD = 12
private const val FOOD_SINK_MILLIS = 2_200
private const val SWELL_SIZE = 1.2f
private const val SWELL_MILLIS = 160
private const val EMPTY_BANK_ALPHA = 0.5f
private const val CHASE_MILLIS = 700
private const val RETURN_MILLIS = 1_200
private const val NIBBLE_HOLD_MILLIS = 250L
private const val MOUTH_REACH = 0.4f
private const val HEART_MILLIS = 900
private const val TICK_GAP_MILLIS = 250L
private const val PHASE_STEP = 0.37f
private const val HATCHLING_SIZE = 0.3f
private const val HATCHLING_MILLIS = 1_800
private const val FAREWELL_HOME = 0.5f
private const val REST_REACH = 0.4f
private const val GHOST_FLOAT = 1.8f
private const val GOLDEN_STEP = 0.618f
private const val HOME_START = 0.05f
private const val HOME_ROWS = 3
