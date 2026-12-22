package eu.kanade.presentation.theme

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import eu.kanade.domain.nemo.DecorationSpot
import eu.kanade.domain.nemo.decorationPlace
import eu.kanade.domain.nemo.encodeDecorationPlaces
import eu.kanade.domain.nemo.parseDecorationPlaces
import mihon.app.di.appGraph
import tachiyomi.core.common.preference.Preference

/** The decoration [key] shown at [x] across the pond, [lifted] while a finger still holds it. */
internal data class HeldDecoration(val key: String, val x: Float, val lifted: Boolean = true)

/** Follows the decoration that is being moved in one pond, and saves where it is put down. */
@Stable
internal class DecorationMover(private val saved: Preference<Set<String>>) {

    var held by mutableStateOf<HeldDecoration?>(null)
        private set

    private var moved = false

    fun pickUp(spot: DecorationSpot) {
        moved = false
        held = HeldDecoration(spot.key, spot.x)
    }

    fun moveTo(x: Float) {
        moved = true
        held = held?.copy(x = decorationPlace(x))
    }

    fun putDown() {
        val dropped = held ?: return
        if (!moved) {
            held = null
            return
        }

        // Kept until the saved place comes back, or it would show at its old place for a moment
        held = dropped.copy(lifted = false)
        val places = parseDecorationPlaces(saved.get()) + (dropped.key to dropped.x)
        saved.set(encodeDecorationPlaces(places))
    }

    fun onPlacesChanged() {
        if (held?.lifted == false) held = null
    }
}

@Composable
internal fun rememberDecorationMover(shown: ShownDecorations): DecorationMover {
    val context = LocalContext.current
    val mover = remember { DecorationMover(context.appGraph.nemoPreferences.pondDecorationPlaces) }
    LaunchedEffect(shown.places) { mover.onPlacesChanged() }
    return mover
}

/**
 * Lets a long press on one of the decorations pick it up and carry it sideways. Every other touch is left alone, so
 * it can go on the water that feeds the fish.
 */
@Composable
internal fun Modifier.movableDecorations(
    shown: ShownDecorations,
    heightShare: Float,
    mover: DecorationMover,
): Modifier {
    val currentShown by rememberUpdatedState(shown)
    val haptic = LocalHapticFeedback.current
    return pointerInput(heightShare, mover) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val grabbed = placeDecorations(currentShown, heightShare, size.toSize(), density, mover.held)
                .decorationAt(down.position, reach = GrabReach.toPx())
                ?: return@awaitEachGesture
            val press = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture

            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            // Held where it was touched, or it would jump to put its middle under the finger
            val fromFinger = grabbed.anchor.x - press.position.x
            mover.pickUp(grabbed.spot)
            try {
                val putDown = drag(press.id) { change ->
                    mover.moveTo((change.position.x + fromFinger) / size.width)
                    change.consume()
                }
                // Or letting go would feed the fish
                if (putDown) currentEvent.changes.forEach { if (it.changedToUp()) it.consume() }
            } finally {
                mover.putDown()
            }
        }
    }
}

private val GrabReach = 8.dp
