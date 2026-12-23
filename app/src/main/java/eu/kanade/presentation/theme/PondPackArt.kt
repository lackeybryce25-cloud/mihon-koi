package eu.kanade.presentation.theme

import androidx.compose.ui.graphics.Color
import eu.kanade.domain.nemo.PackAnchor
import eu.kanade.domain.nemo.PackFish
import eu.kanade.domain.nemo.PackItem
import eu.kanade.domain.nemo.PackPoint
import eu.kanade.domain.nemo.PackShape
import eu.kanade.domain.nemo.PondAccessory
import eu.kanade.domain.nemo.PondItem

/** The drawing of an item, whether the app or a pack has it. */
internal fun PondItem.art(): EggItemArt = when (this) {
    is PondAccessory -> PondItemArt.getValue(this)
    is PackItem -> EggItemArt(
        anchor = when (anchor) {
            PackAnchor.HEAD_TOP -> PondAnchorPoint.HEAD_TOP
            PackAnchor.EYE -> PondAnchorPoint.EYE
            PackAnchor.BACK -> PondAnchorPoint.BACK
            PackAnchor.SPINE -> PondAnchorPoint.SPINE
            PackAnchor.MOUTH -> PondAnchorPoint.MOUTH
        },
        parts = parts.map { EggPart(it.path, hexColor(it.color), it.line) },
    )
}

/** A pack's fish in the form the app draws its own in. */
internal fun PackFish.toArt() = PondSpeciesArt(
    body = body,
    fins = fins.map { PondFinArt(it.path, it.pivot.toAnchor(), it.front) },
    eye = eye.toAnchor(),
    eyeRadius = eyeRadius,
    stripes = emptyList(),
    headTop = headTop.toAnchor(),
    back = back.toAnchor(),
    spine = spine.toAnchor(),
    tailRoot = tailRoot.toAnchor(),
    mouth = mouth.toAnchor(),
    tailScale = tailScale,
    details = details.map(PackShape::toDetail),
)

private fun PackShape.toDetail(): PondDetailArt {
    val tone = when (color) {
        "light" -> PondDetailTone.LIGHT
        "glint" -> PondDetailTone.GLINT
        else -> PondDetailTone.SHADE
    }
    return PondDetailArt(path, tone, line, color = hexColor(color))
}

private fun PackPoint.toAnchor() = PondAnchor(x, y)

/** The color [text] names as `#RRGGBB` or `#AARRGGBB`, or null for a color taken from the fish. */
private fun hexColor(text: String): Color? {
    if (!text.startsWith('#')) return null
    val value = text.drop(1).toLong(radix = 16)
    return Color(if (text.length == OPAQUE_LENGTH) value or 0xFF000000 else value)
}

private const val OPAQUE_LENGTH = 7
