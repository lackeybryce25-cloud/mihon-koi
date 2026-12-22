package eu.kanade.presentation.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondSize
import eu.kanade.domain.nemo.pondSwimFor
import eu.kanade.domain.ui.model.AppTheme
import kotlin.math.PI
import kotlin.math.sin

/** How many fish can swim through the aquarium at once, one in each of its lanes. */
internal const val AQUARIUM_MAX_FISH = 8

/** Where one swimmer crosses the aquarium: how deep, how many crossings a lap, where it starts and which way. */
private data class AquariumLane(val depth: Float, val crossings: Int, val phase: Float, val rightward: Boolean)

// The pace belongs to the lane and not to the title, so a new title takes over a lane at the edge without a jump. The
// crossings are whole numbers so every swimmer is back where it started when the lap restarts.
private val AquariumLanes = listOf(
    AquariumLane(depth = 0.00f, crossings = 1, phase = 0.00f, rightward = true),
    AquariumLane(depth = 1.00f, crossings = 2, phase = 0.50f, rightward = false),
    AquariumLane(depth = 0.50f, crossings = 1, phase = 0.70f, rightward = false),
    AquariumLane(depth = 0.75f, crossings = 1, phase = 0.25f, rightward = true),
    AquariumLane(depth = 0.25f, crossings = 2, phase = 0.85f, rightward = false),
    AquariumLane(depth = 0.90f, crossings = 1, phase = 0.40f, rightward = true),
    AquariumLane(depth = 0.10f, crossings = 3, phase = 0.15f, rightward = false),
    AquariumLane(depth = 0.60f, crossings = 1, phase = 0.60f, rightward = true),
)

/**
 * The pond for a list of titles that aren't being read: some of them swim through as the fish they would be in the
 * living pond. A fish that swims off the edge comes back as another title of [candidates], and tapping one opens its
 * title. [memory] keeps the swimmers of each [memoryKey] while the screen is open, so swiping back finds the same ones.
 * With [recentFirst], [candidates] are in the order to show them, which replaces the shuffle and the memory.
 * With no titles the plain koi swim instead.
 */
@Composable
internal fun PondAquarium(
    appTheme: AppTheme,
    candidates: List<Long>,
    recentFirst: Boolean = false,
    memory: MutableMap<Long, List<Long>>,
    memoryKey: Long,
    swimmers: Int,
    fishOf: (Long) -> PondFish,
    colorsOf: @Composable (PondFish) -> State<Pair<Color, Color>?>,
    upsideDown: Boolean,
    waterTint: Color?,
    decorations: ShownDecorations,
    onOpen: (Long) -> Unit,
    height: Dp = PondSize.HALF.aquariumHeightDp.dp,
) {
    val count = swimmers.coerceIn(1, AquariumLanes.size)
    val picks = remember(memoryKey, candidates, count, recentFirst) {
        if (recentFirst) return@remember candidates.take(count).toMutableStateList()

        val inCategory = candidates.toHashSet()
        val kept = memory[memoryKey].orEmpty().filter { it in inCategory }.distinct().take(count)
        val added = candidates.filter { it !in kept }.shuffled().take(count - kept.size)
        (kept + added).toMutableStateList()
    }
    memory[memoryKey] = picks.toList()

    val transition = rememberInfiniteTransition(label = "aquarium")
    val lap = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = POND_LAP_MILLIS, easing = LinearEasing)),
        label = "lap",
    )
    val sparkle = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(AURA_MILLIS, easing = LinearEasing)),
        label = "aura",
    )
    val faces = swimmerFaces(appTheme)

    if (picks.isEmpty()) {
        KoiPond(waterTint = waterTint, appTheme = appTheme, height = height)
        return
    }
    KoiPond(
        waterTint = waterTint,
        appTheme = appTheme,
        height = height,
        swimmers = {
            val mover = rememberDecorationMover(decorations)
            PondDecorations(
                shown = decorations,
                heightShare = AQUARIUM_DECORATION_SHARE,
                mover = mover,
                modifier = Modifier
                    .fillMaxSize()
                    .movableDecorations(decorations, AQUARIUM_DECORATION_SHARE, mover),
            )
            val shown = picks.map { id -> key(id) { remember(id, fishOf) { fishOf(id) } } }
            val quirks = rememberQuirkTurns(shown)
            shown.forEachIndexed { slot, fish ->
                key(slot) {
                    AquariumSwimmer(
                        fish = fish,
                        lane = AquariumLanes[slot],
                        slot = slot,
                        colorsOf = colorsOf,
                        lap = lap,
                        sparkle = sparkle,
                        upsideDown = upsideDown,
                        face = faces?.get(fish.titleId.mod(faces.size)),
                        glowTheme = appTheme == AppTheme.GLOW,
                        quirkProgress = { quirks.progressOf(fish.titleId) },
                        onLapped = {
                            val unused = candidates.filter { it !in picks }
                            val next = if (recentFirst) unused.firstOrNull() else unused.randomOrNull()
                            if (next != null && slot in picks.indices) {
                                picks[slot] = next
                                memory[memoryKey] = picks.toList()
                            }
                        },
                        onOpen = { onOpen(fish.titleId) },
                    )
                }
            }
        },
    )
}

@Composable
private fun BoxWithConstraintsScope.AquariumSwimmer(
    fish: PondFish,
    lane: AquariumLane,
    slot: Int,
    colorsOf: @Composable (PondFish) -> State<Pair<Color, Color>?>,
    lap: State<Float>,
    sparkle: State<Float>,
    upsideDown: Boolean,
    face: String?,
    glowTheme: Boolean,
    quirkProgress: () -> Float?,
    onLapped: () -> Unit,
    onOpen: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val widthPx = with(density) { maxWidth.toPx() }
    val heightPx = with(density) { maxHeight.toPx() }
    val hatPx = with(density) { HAT_ROOM.toPx() }
    val edgePx = with(density) { EdgeRoom.toPx() }
    val waveReachPx = with(density) { AQUARIUM_WAVE.toPx() }
    // The gestures and the lap watcher outlive a recomposition, so they call whatever the latest callbacks are
    val currentOnLapped by rememberUpdatedState(onLapped)
    val currentOnOpen by rememberUpdatedState(onOpen)
    val swim = remember(fish.titleId) { pondSwimFor(fish.titleId) }
    val coverColors by colorsOf(fish)
    val palette = koiFor(AppTheme.DEFAULT)
    val body = coverColors?.first ?: palette[slot % palette.size].body
    val stripes = coverColors?.second ?: palette[slot % palette.size].stripes

    LaunchedEffect(slot) {
        var previous = 0f
        snapshotFlow { (lap.value * lane.crossings + lane.phase) % 1f }.collect { progress ->
            // The progress starts over once the fish is off the edge, so the swap is never seen
            if (progress < previous) currentOnLapped()
            previous = progress
        }
    }

    PondFishWithTitle(
        fish = fish,
        width = pondFishWidth(fish.progress),
        body = body,
        stripes = stripes,
        face = face,
        sparkle = sparkle,
        movingRight = { lane.rightward },
        upsideDown = upsideDown,
        glow = if (glowTheme) Modifier.glowBehind(colors.primary) else Modifier,
        quirkProgress = quirkProgress,
        modifier = Modifier
            .graphicsLayer {
                val progress = (lap.value * lane.crossings + lane.phase) % 1f
                val along = if (lane.rightward) progress else 1f - progress
                val room = (heightPx - size.height - hatPx - edgePx).coerceAtLeast(0f)
                // The wave is zero where the lap restarts, so a new title never starts off the line
                val wave = sin(progress * 2f * PI.toFloat() * swim.bobs) * waveReachPx * swim.reachY
                translationX = along * (widthPx + size.width) - size.width
                translationY = hatPx + lane.depth * room + wave
            }
            // The title is read out by its label, and a screen reader can open it without the tap
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick {
                    currentOnOpen()
                    true
                }
            }
            .pointerInput(fish.titleId) { detectTapGestures { currentOnOpen() } },
    )
}

private val AQUARIUM_WAVE = 6.dp
