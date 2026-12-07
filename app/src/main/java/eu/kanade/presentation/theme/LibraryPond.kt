package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondMoment
import eu.kanade.domain.nemo.PondSwim
import eu.kanade.domain.nemo.PondTempo
import eu.kanade.domain.nemo.isLivingPondCategory
import eu.kanade.domain.nemo.isUpsideDownDay
import eu.kanade.domain.nemo.parseCustomEggs
import eu.kanade.domain.nemo.pondSwimFor
import eu.kanade.domain.nemo.toPondSchool
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.more.stats.data.ReadingActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowDown
import mihon.icons.materialsymbols.rounded.KeyboardArrowUp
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
    if (!enabled || category == null) return

    // Outside the fish themes the pond still shows, in the theme's own colors
    val appTheme = LocalDecoratedTheme.current ?: AppTheme.DEFAULT
    val labelPicks = remember { mutableMapOf<Long, List<Long>>() }

    // The streak comes from the whole history, so it is read once while the library is open and again when the app
    // comes back, and not each time the pond is shown
    var streak by remember { mutableIntStateOf(0) }
    var resumes by remember { mutableIntStateOf(0) }
    var loadedAt by remember { mutableIntStateOf(-1) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumes++ }
    val living = isLivingPondCategory(category.name)
    LaunchedEffect(living, resumes) {
        if (!living || loadedAt == resumes) return@LaunchedEffect
        streak = loadStreak(context)
        loadedAt = resumes
    }

    Box(modifier = modifier.fillMaxWidth()) {
        when {
            collapsed -> CollapsedPond(onExpand = { preferences.livingPondCollapsed.set(false) })
            living -> LivingPond(appTheme, manga, streak, resumes, onOpenManga)
            else -> Aquarium(appTheme, category, manga, labelPicks, onOpenManga)
        }
        if (!collapsed) {
            IconButton(
                onClick = { preferences.livingPondCollapsed.set(true) },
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

/**
 * The plain pond for the categories that aren't being read, with a few of their titles carried by the koi. A koi that
 * swims off the edge comes back carrying another title, and tapping one opens its title.
 */
@Composable
private fun Aquarium(
    appTheme: AppTheme,
    category: Category,
    manga: List<LibraryManga>,
    labelPicks: MutableMap<Long, List<Long>>,
    onOpenManga: (Long) -> Unit,
) {
    val labelled = LabelledCategories.any { it.equals(category.name.trim(), ignoreCase = true) }
    val byId = manga.associateBy { it.id }
    val picks = remember(category.id, manga) {
        val picked = if (labelled) {
            val kept = labelPicks[category.id]?.filter { it in byId }
            if (kept.isNullOrEmpty()) manga.shuffled().take(AQUARIUM_LABELS).map { it.id } else kept
        } else {
            emptyList()
        }
        picked.toMutableStateList()
    }
    // Each category keeps the titles it labels while the library is open, so swiping back finds the same ones
    if (labelled) labelPicks[category.id] = picks.toList()

    val labels = picks.mapNotNull { id -> byId[id]?.manga }.map { title ->
        key(title.id) {
            val coverColors by rememberCoverColors(title)
            PondLabel(
                mangaId = title.id,
                title = title.title,
                body = coverColors?.first,
                stripes = coverColors?.second,
                onOpen = { onOpenManga(title.id) },
            )
        }
    }
    KoiPond(
        labels = labels,
        onLapped = { slot ->
            val nextTitle = manga.filter { it.id !in picks }.randomOrNull()
            if (nextTitle != null && slot in picks.indices) {
                picks[slot] = nextTitle.id
                labelPicks[category.id] = picks.toList()
            }
        },
        waterTint = waterTintFor(category.name),
        appTheme = appTheme,
    )
}

private fun waterTintFor(categoryName: String): Color? {
    return when (categoryName.trim().lowercase()) {
        AnilistListStatus.PAUSED.categoryName.lowercase(),
        AnilistListStatus.DROPPED.categoryName.lowercase(),
        -> Color.Black.copy(alpha = DIM_WATER)
        AnilistListStatus.COMPLETED.categoryName.lowercase() -> KoiGold.copy(alpha = GOLD_WATER)
        else -> null
    }
}

private val LabelledCategories = listOf(
    AnilistListStatus.PLANNING,
    AnilistListStatus.PAUSED,
    AnilistListStatus.COMPLETED,
    AnilistListStatus.DROPPED,
).map { it.categoryName }

/**
 * Each title being read as a fish: bigger the further through it, glowing when new chapters are out and dressed up
 * by its easter eggs. Fish drift around a spot that can be dragged, tapping one opens its title and tapping the
 * water feeds them.
 */
@Composable
private fun LivingPond(
    appTheme: AppTheme,
    manga: List<LibraryManga>,
    streak: Int,
    resumes: Int,
    onOpenManga: (Long) -> Unit,
) {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val colors = MaterialTheme.colorScheme
    val eggsText by preferences.pondEggs.collectAsState()
    val customEggs = remember(eggsText) { parseCustomEggs(eggsText) }

    // The day and the hour are read again when the app comes back, so night and holiday looks don't go stale
    val moment = remember(streak, resumes) {
        val now = LocalDateTime.now()
        PondMoment(today = now.toLocalDate(), hour = now.hour, streak = streak)
    }
    val byId = remember(manga) { manga.associateBy { it.id } }
    val school = remember(manga, moment, customEggs) {
        manga.toPondSchool(moment, ZoneId.systemDefault(), customEggs)
    }

    val homes = remember {
        mutableStateMapOf<Long, Offset>().apply {
            preferences.pondPositions.get().forEach { line ->
                val parts = line.split('|')
                val id = parts.getOrNull(0)?.toLongOrNull() ?: return@forEach
                val x = parts.getOrNull(1)?.toFloatOrNull() ?: return@forEach
                val y = parts.getOrNull(2)?.toFloatOrNull() ?: return@forEach
                put(id, Offset(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f)))
            }
        }
    }
    fun saveHomes() {
        preferences.pondPositions.set(
            homes.entries.take(MAX_SAVED_HOMES).map { (id, home) -> "$id|${home.x}|${home.y}" }.toSet(),
        )
    }

    // Titles that left the library would keep a place, and the saved places would fill up with them
    LaunchedEffect(byId) {
        val absent = homes.keys.filter { it !in byId }
        if (absent.isEmpty()) return@LaunchedEffect

        // A title that is only in another category still keeps its place
        val inLibrary = runCatching { context.appGraph.getFavorites.await().mapTo(HashSet<Long>()) { it.id } }
            .getOrNull()
            ?: return@LaunchedEffect
        val gone = absent.filter { it !in inLibrary }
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

    val food = remember { mutableStateListOf<Food>() }
    var feedings by remember { mutableIntStateOf(0) }
    val upsideDown = moment.isUpsideDownDay
    val faces = swimmerFaces(appTheme)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(LivingPondHeight)
            .clip(RoundedCornerShape(bottomStart = PondCorner, bottomEnd = PondCorner))
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.surface)))
            .pointerInput(Unit) {
                detectTapGestures { tap ->
                    if (food.size < MAX_FOOD) food.add(Food(Random.nextLong(), tap.x, tap.y))
                    feedings++
                }
            },
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        // The widest a fish sways, kept clear of the sides so a fish at the edge isn't swept out of the pond
        val sideMarginPx = with(density) { DRIFT_DISTANCE.toPx() } * PondSwim.REACH_X.endInclusive

        BubbleField(modifier = Modifier.fillMaxSize())
        food.forEach { pellet ->
            key(pellet.id) {
                FoodPellet(pellet, floor = heightPx, color = colors.primary, onEaten = { food.remove(pellet) })
            }
        }
        school.fish.forEachIndexed { index, fish ->
            key(fish.titleId) {
                val width = lerp(MIN_FISH, MAX_FISH, fish.progress)
                val (fishWidthPx, fishHeightPx) = with(density) {
                    width.toPx() to (width * FISH_ASPECT + LABEL_HEIGHT).toPx()
                }
                val topPx = with(density) { HAT_ROOM.toPx() }
                val roomX = (widthPx - fishWidthPx - 2f * sideMarginPx).coerceAtLeast(1f)
                val swim = remember(fish.titleId) { pondSwimFor(fish.titleId) }
                val roomY = (heightPx - fishHeightPx - topPx - with(density) { EdgeRoom.toPx() }).coerceAtLeast(1f)
                LivingFish(
                    fish = fish,
                    manga = byId.getValue(fish.titleId),
                    index = index,
                    width = width,
                    home = { homes[fish.titleId] ?: defaultHome(index) },
                    swim = swim,
                    roomX = roomX,
                    roomY = roomY,
                    sideMarginPx = sideMarginPx,
                    topPx = topPx,
                    drift = when (swim.tempo) {
                        PondTempo.SLOW -> slowDrift
                        PondTempo.STEADY -> drift
                        PondTempo.QUICK -> quickDrift
                    },
                    sparkle = sparkle,
                    glow = glow,
                    feedings = feedings,
                    upsideDown = upsideDown,
                    face = faces?.get(fish.titleId.mod(faces.size)),
                    glowTheme = appTheme == AppTheme.GLOW,
                    onOpen = { onOpenManga(fish.titleId) },
                    onDrag = { amount ->
                        val start = homes[fish.titleId] ?: defaultHome(index)
                        homes[fish.titleId] = Offset(
                            (start.x + amount.x / roomX).coerceIn(0f, 1f),
                            (start.y + amount.y / roomY).coerceIn(0f, 1f),
                        )
                    },
                    onDragEnd = ::saveHomes,
                )
            }
        }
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

/** A spread of starting spots, so new fish don't pile up on each other. */
private fun defaultHome(index: Int): Offset {
    val x = (index * GOLDEN_STEP + HOME_START) % 1f
    val y = (index % HOME_ROWS) / (HOME_ROWS - 1f)
    return Offset(x, y)
}

@Composable
private fun LivingFish(
    fish: PondFish,
    manga: LibraryManga,
    index: Int,
    width: Dp,
    home: () -> Offset,
    swim: PondSwim,
    roomX: Float,
    roomY: Float,
    sideMarginPx: Float,
    topPx: Float,
    drift: State<Float>,
    sparkle: State<Float>,
    glow: State<Float>,
    feedings: Int,
    upsideDown: Boolean,
    face: String?,
    glowTheme: Boolean,
    onOpen: () -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val driftPx = with(density) { DRIFT_DISTANCE.toPx() }
    // The gestures outlive a recomposition, so they call whatever the latest callbacks are
    val currentOnOpen by rememberUpdatedState(onOpen)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val newChaptersDescription = stringResource(MR.strings.pond_fish_new_chapters)
    val coverColors by rememberCoverColors(manga.manga)
    val layout = remember(fish.spec, fish.stage) { PondFishLayout(fish.spec, fish.stage) }
    val palette = koiFor(AppTheme.DEFAULT)
    val body = coverColors?.first ?: palette[index % palette.size].body
    val stripes = coverColors?.second ?: palette[index % palette.size].stripes
    // Each fish keeps its own rhythm so the school doesn't move as one
    val phase = (index * PHASE_STEP + swim.phase) % 1f

    // A fed fish swells for a moment, one after the other so they don't all jump together
    val swell = remember { Animatable(1f) }
    LaunchedEffect(feedings) {
        if (feedings == 0) return@LaunchedEffect
        delay(index * SWELL_STAGGER_MILLIS)
        swell.animateTo(SWELL_SIZE, tween(SWELL_MILLIS))
        swell.animateTo(1f, spring())
    }

    Column(
        modifier = Modifier
            .offset {
                val spot = home()
                IntOffset((sideMarginPx + spot.x * roomX).roundToInt(), (topPx + spot.y * roomY).roundToInt())
            }
            .graphicsLayer {
                val turn = (drift.value + phase) * 2f * PI.toFloat()
                translationX = sin(turn) * driftPx * swim.reachX
                translationY = cos(turn * swim.bobs) * driftPx * swim.reachY
                scaleX = swell.value
                scaleY = swell.value
            }
            // The title is read out by its label, and a screen reader can open it without the tap
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (fish.hasNewChapters) stateDescription = newChaptersDescription
                onClick {
                    currentOnOpen()
                    true
                }
            }
            .pointerInput(fish.titleId) { detectTapGestures { currentOnOpen() } }
            .pointerInput(fish.titleId) {
                val stop: () -> Unit = { currentOnDragEnd() }
                detectDragGestures(onDragEnd = stop, onDragCancel = stop) { change, amount ->
                    change.consume()
                    currentOnDrag(amount)
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .width(width)
                // A face is only as tall as its text, so it gets the room a fish would
                .then(if (face == null) Modifier else Modifier.height(width * FISH_ASPECT))
                .then(
                    when {
                        fish.hasNewChapters -> Modifier.pulsingGlow(colors.tertiary) { glow.value }
                        glowTheme -> Modifier.glowBehind(colors.primary)
                        else -> Modifier
                    },
                )
                .graphicsLayer {
                    // The fish is drawn facing left, so it turns round while drifting right. Faces look the same
                    // both ways and stay upright, so they can still be read.
                    if (face == null) {
                        val turn = (drift.value + phase) * 2f * PI.toFloat()
                        scaleX = if (cos(turn) > 0f) -1f else 1f
                        if (upsideDown) scaleY = -1f
                    }
                    if (fish.egg.ghost) alpha = GHOST_ALPHA
                },
            contentAlignment = Alignment.Center,
        ) {
            if (face == null) {
                PondFishBody(
                    layout = layout,
                    bodyColor = body,
                    eyeColor = KoiInk,
                    stripeColor = stripes,
                    caughtUp = fish.caughtUp,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                SwimmerFace(
                    face = face,
                    width = width,
                    color = body,
                    modifier = Modifier.wrapContentSize(unbounded = true),
                    sizeRatio = LIVING_FACE_RATIO,
                )
            }
            PondEggCanvas(
                fish = fish,
                layout = layout,
                bodyColor = body,
                time = sparkle,
                modifier = Modifier.matchParentSize(),
            )
        }
        Text(
            text = fish.title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = LabelWidth),
        )
    }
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

private data class Food(val id: Long, val x: Float, val y: Float)

/** A pellet of food sinking from where the pond was tapped, gone when it reaches the bottom. */
@Composable
private fun FoodPellet(food: Food, floor: Float, color: Color, onEaten: () -> Unit) {
    val y = remember { Animatable(food.y) }
    LaunchedEffect(Unit) {
        y.animateTo(floor, tween(durationMillis = FOOD_SINK_MILLIS, easing = LinearEasing))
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

private val LivingPondHeight = 168.dp
private val CollapsedHeight = 32.dp
private val CollapseButtonSize = 32.dp
private val HAT_ROOM = 16.dp
private val EdgeRoom = 12.dp
private val LABEL_HEIGHT = 14.dp
private val MIN_FISH = 28.dp
private val MAX_FISH = 56.dp
private val DRIFT_DISTANCE = 6.dp
private val FoodSize = 6.dp
private const val FISH_ASPECT = 80f / 120f
private const val LIVING_FACE_RATIO = 0.4f
private const val AQUARIUM_LABELS = 3
private const val DIM_WATER = 0.12f
private const val GOLD_WATER = 0.18f
private const val MAX_SAVED_HOMES = 300
private const val DRIFT_MILLIS = 14_000
private const val SLOW_DRIFT_MILLIS = 22_000
private const val QUICK_DRIFT_MILLIS = 9_000
private const val AURA_MILLIS = 3_000
private const val GLOW_PULSE_MILLIS = 1_400
private const val GLOW_LOW = 0.6f
private const val GLOW_HIGH = 1.6f
private const val PULSE_ALPHA = 0.4f
private const val GHOST_ALPHA = 0.45f
private const val MAX_FOOD = 12
private const val FOOD_SINK_MILLIS = 2_200
private const val SWELL_SIZE = 1.2f
private const val SWELL_MILLIS = 160
private const val SWELL_STAGGER_MILLIS = 60L
private const val PHASE_STEP = 0.37f
private const val GOLDEN_STEP = 0.618f
private const val HOME_START = 0.05f
private const val HOME_ROWS = 3
