package eu.kanade.presentation.theme

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import eu.kanade.domain.nemo.PondAura
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondSchool
import eu.kanade.domain.nemo.farewellsFor
import eu.kanade.domain.nemo.hasMovedBetween
import eu.kanade.domain.ui.model.AppTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.Manga
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** A fish as the pond last showed it, with the title its colors come from. */
internal data class ShownFish(val fish: PondFish, val manga: Manga)

/** A fish that is swimming off because its title was finished. */
internal data class LeavingFish(val fish: PondFish, val manga: Manga)

/** What the ponds showed earlier in this run of the app, which is lost when the app closes. */
internal object PondSession {
    /** The fish of each category's living pond the last time it was shown. */
    val shown = mutableMapOf<Long, List<ShownFish>>()

    /** The titles that have already said goodbye, so none does twice. */
    val farewelled = HashSet<Long>()
}

/**
 * Compares the living pond of the category [categoryId] with what it showed last, and adds a [LeavingFish] to [leaving]
 * for each title that left it for the category called [finishedName]. This only reads categories and changes nothing
 * about the library, the reader, a title's status or a sync.
 */
internal suspend fun sendOffFinished(
    context: Context,
    categoryId: Long,
    finishedName: String,
    school: PondSchool,
    byId: Map<Long, LibraryManga>,
    leaving: MutableList<LeavingFish>,
) {
    val before = PondSession.shown[categoryId].orEmpty()
    val shownNow = school.fish.mapNotNull { fish -> byId[fish.titleId]?.let { ShownFish(fish, it.manga) } }
    val stillShown = shownNow.mapTo(HashSet()) { it.fish.titleId }
    val absent = before.filter { it.fish.titleId !in stillShown }

    if (absent.isNotEmpty()) {
        // A fish that is gone because of a filter, a search or no room left is still in this category
        val moved = try {
            withContext(Dispatchers.IO) {
                val getCategories = context.appGraph.getCategories
                absent.map { it.fish.titleId }
                    .filter { id -> hasMovedBetween(getCategories.await(id), categoryId, finishedName) }
                    .toSet()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            context.logcat(LogPriority.ERROR, e) { "Could not tell which fish finished their title" }
            emptySet()
        }

        val saying = farewellsFor(before.map { it.fish.titleId }, moved, PondSession.farewelled)
        PondSession.farewelled += saying
        saying.forEach { id ->
            before.first { it.fish.titleId == id }.let { leaving += LeavingFish(it.fish, it.manga) }
        }
    }

    // Last, so a send-off that is interrupted is worked out again from the same picture
    PondSession.shown[categoryId] = shownNow
}

/**
 * A fish swimming off the edge of the pond, once, from the place it lived to the nearest side. It is gold and
 * sparkling because the title is finished, and it is not a button, as the title can be opened from Completed.
 */
@Composable
internal fun FarewellFish(
    gone: LeavingFish,
    index: Int,
    width: Dp,
    left: Float,
    top: Float,
    fishWidthPx: Float,
    pondWidthPx: Float,
    bobPx: Float,
    leavesRight: Boolean,
    sparkle: State<Float>,
    upsideDown: Boolean,
    face: String?,
    onDone: () -> Unit,
) {
    val currentOnDone by rememberUpdatedState(onDone)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(gone.fish.titleId) {
        progress.animateTo(1f, tween(FAREWELL_MILLIS, easing = LinearEasing))
        currentOnDone()
    }

    val coverColors by rememberCoverColors(gone.manga)
    val palette = koiFor(AppTheme.DEFAULT)
    val fish = remember(gone) {
        gone.fish.copy(
            hasNewChapters = false,
            caughtUp = true,
            resting = false,
            egg = gone.fish.egg.copy(aura = gone.fish.egg.aura ?: PondAura.SPARKLES),
        )
    }
    val target = if (leavesRight) pondWidthPx + fishWidthPx else -fishWidthPx * FAREWELL_OVERSHOOT

    PondFishWithTitle(
        fish = fish,
        width = width,
        body = coverColors?.first ?: palette[index % palette.size].body,
        stripes = coverColors?.second ?: palette[index % palette.size].stripes,
        face = face,
        sparkle = sparkle,
        movingRight = { leavesRight },
        upsideDown = upsideDown,
        glow = Modifier,
        modifier = Modifier
            .offset {
                val along = progress.value
                val x = left + (target - left) * along
                val y = top + sin(along * FAREWELL_BOBS * 2f * PI.toFloat()) * bobPx
                IntOffset(x.roundToInt(), y.roundToInt())
            }
            .clearAndSetSemantics {},
    )
}

private const val FAREWELL_MILLIS = 3_200
private const val FAREWELL_OVERSHOOT = 1.5f
private const val FAREWELL_BOBS = 2f
