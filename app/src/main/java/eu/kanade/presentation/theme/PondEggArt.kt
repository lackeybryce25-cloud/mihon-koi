package eu.kanade.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import eu.kanade.domain.nemo.PondAccessory
import eu.kanade.domain.nemo.PondAura
import eu.kanade.domain.nemo.PondEgg
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The [egg] of a fish drawn over it: what it wears and what floats around it. Drawing happens in the fish's own
 * 120 by 80 units, facing left like the fish, and may spill outside its bounds. Each egg is attached to a spot on the
 * fish's [layout], so every species gets the same eggs without changing them. [time] runs from 0 to 1 over and over
 * and is only read while drawing.
 */
@Composable
internal fun PondEggCanvas(
    egg: PondEgg,
    layout: PondFishLayout,
    bodyColor: Color,
    time: State<Float>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        scale(size.width / POND_FISH_WIDTH, size.width / POND_FISH_WIDTH, pivot = Offset.Zero) {
            egg.aura?.let { floating -> attached(layout, floating.anchorPoint()) { aura(floating, time.value) } }
            egg.accessory?.let { worn -> attached(layout, worn.anchorPoint()) { accessory(worn, bodyColor) } }
        }
    }
}

/**
 * Draws an egg, which was drawn around the spot it is made for, at [point] on the fish and shrunk as much as the fish
 * was to fit its box. A null [point] leaves it where it was drawn.
 */
private inline fun DrawScope.attached(layout: PondFishLayout, point: PondAnchorPoint?, draw: DrawScope.() -> Unit) {
    if (point == null) {
        draw()
    } else {
        val target = layout.geometry.place(layout.art.anchor(point))
        val authored = authoredAnchor(point)
        translate(target.x, target.y) {
            scale(layout.geometry.fit, pivot = Offset.Zero) {
                translate(-authored.x, -authored.y) { draw() }
            }
        }
    }
}

/** The spots the eggs below were drawn around, which were the first koi's head, eye and back. */
private fun authoredAnchor(point: PondAnchorPoint): Offset = when (point) {
    PondAnchorPoint.HEAD_TOP -> Offset(30f, 19f)
    PondAnchorPoint.EYE -> Eye
    PondAnchorPoint.BACK -> Offset(60f, 12f)
    PondAnchorPoint.SPINE -> Offset(62f, 15f)
}

private fun PondAccessory.anchorPoint(): PondAnchorPoint = when (this) {
    PondAccessory.EYEPATCH,
    PondAccessory.MAGNIFIER,
    PondAccessory.SUNGLASSES,
    PondAccessory.GAS_MASK,
    -> PondAnchorPoint.EYE
    PondAccessory.BLOOD_WINGS -> PondAnchorPoint.SPINE
    else -> PondAnchorPoint.HEAD_TOP
}

private fun PondAura.anchorPoint(): PondAnchorPoint? = when (this) {
    PondAura.BALL -> PondAnchorPoint.HEAD_TOP
    PondAura.BLAZE -> PondAnchorPoint.SPINE
    PondAura.PORTAL -> null
    else -> PondAnchorPoint.BACK
}

private fun DrawScope.accessory(accessory: PondAccessory, bodyColor: Color) {
    when (accessory) {
        PondAccessory.STRAW_HAT -> {
            drawOval(Straw, topLeft = Offset(12f, 13f), size = Size(36f, 8f))
            drawPath(StrawDome, StrawLight)
            drawRect(Red, topLeft = Offset(20f, 12f), size = Size(20f, 3.5f))
        }
        PondAccessory.EYEPATCH -> {
            drawLine(Ink, Offset(10f, 31f), Offset(44f, 21f), strokeWidth = 1.6f)
            drawCircle(Ink, radius = 5.5f, center = Eye)
        }
        PondAccessory.HEADBAND -> {
            drawLine(Navy, Offset(14f, 29f), Offset(44f, 18f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(Navy, Offset(44f, 18f), Offset(55f, 10f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawLine(Navy, Offset(44f, 18f), Offset(56f, 17f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawCircle(Silver, radius = 3f, center = Offset(26f, 25f))
        }
        PondAccessory.SWORD -> {
            drawLine(Silver, Offset(44f, 18f), Offset(66f, -6f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Gold, Offset(38f, 15f), Offset(47f, 24f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Brown, Offset(37f, 27f), Offset(42f, 21f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
        PondAccessory.CAT_EARS -> {
            drawPath(CatEarLeft, bodyColor)
            drawPath(CatEarRight, bodyColor)
            drawPath(CatEarInnerLeft, Pink)
            drawPath(CatEarInnerRight, Pink)
        }
        PondAccessory.BUNNY_EARS -> {
            drawOval(Color.White, topLeft = Offset(20f, -8f), size = Size(7f, 24f))
            drawOval(Color.White, topLeft = Offset(31f, -10f), size = Size(7f, 24f))
            drawOval(Pink, topLeft = Offset(22f, -4f), size = Size(3f, 16f))
            drawOval(Pink, topLeft = Offset(33f, -6f), size = Size(3f, 16f))
        }
        PondAccessory.CROWN -> {
            drawPath(CrownShape, Gold)
            drawCircle(Red, radius = 1.8f, center = Offset(28f, 12f))
        }
        PondAccessory.MAGNIFIER -> {
            drawCircle(Glass, radius = 7f, center = Offset(13f, 33f))
            drawCircle(Ink, radius = 7f, center = Offset(13f, 33f), style = Stroke(width = 2f))
            drawLine(Brown, Offset(18f, 38f), Offset(25f, 47f), strokeWidth = 3f, cap = StrokeCap.Round)
        }
        PondAccessory.CHEF_HAT -> {
            drawCircle(Color.White, radius = 6f, center = Offset(23f, 9f))
            drawCircle(Color.White, radius = 7f, center = Offset(30f, 5f))
            drawCircle(Color.White, radius = 6f, center = Offset(37f, 9f))
            drawRect(Color.White, topLeft = Offset(20f, 9f), size = Size(20f, 9f))
            drawLine(Cloud, Offset(20f, 14f), Offset(40f, 14f), strokeWidth = 1f)
        }
        PondAccessory.GRAD_CAP -> {
            drawRect(Ink, topLeft = Offset(22f, 10f), size = Size(16f, 8f))
            drawPath(CapDiamond, Ink)
            drawLine(Gold, Offset(46f, 9f), Offset(48f, 20f), strokeWidth = 1.2f)
            drawCircle(Gold, radius = 1.8f, center = Offset(48f, 20f))
        }
        PondAccessory.WITCH_HAT -> {
            drawOval(Purple, topLeft = Offset(13f, 14f), size = Size(34f, 6f))
            drawPath(WitchCone, Purple)
            drawRect(Gold, topLeft = Offset(22f, 12f), size = Size(16f, 3f))
        }
        PondAccessory.HORNS -> {
            drawPath(HornLeft, Red)
            drawPath(HornRight, Red)
        }
        PondAccessory.HALO -> {
            drawOval(Gold, topLeft = Offset(17f, 0f), size = Size(26f, 6f), style = Stroke(width = 2.2f))
        }
        PondAccessory.SUNGLASSES -> {
            drawRoundLens(Offset(17f, 31f))
            drawLine(Ink, Offset(30f, 34f), Offset(44f, 30f), strokeWidth = 1.5f)
        }
        PondAccessory.ANTENNA -> {
            drawLine(Silver, Offset(30f, 18f), Offset(33f, 2f), strokeWidth = 1.6f)
            drawCircle(Red, radius = 3f, center = Offset(33f, 2f))
        }
        PondAccessory.BOW -> {
            drawPath(BowLeft, HotPink)
            drawPath(BowRight, HotPink)
            drawCircle(Pink, radius = 2.6f, center = Offset(36f, 14f))
        }
        PondAccessory.PARTY_HAT -> {
            drawPath(PartyCone, Sky)
            drawLine(Color.White, Offset(24f, 11f), Offset(36f, 11f), strokeWidth = 1.5f)
            drawLine(Color.White, Offset(27f, 3f), Offset(33f, 3f), strokeWidth = 1.5f)
            drawCircle(Gold, radius = 3f, center = Offset(30f, -6f))
        }
        PondAccessory.SANTA_HAT -> {
            drawPath(SantaHatShape, Red)
            drawRect(Color.White, topLeft = Offset(16f, 14f), size = Size(27f, 5f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(48f, 7f))
        }
        PondAccessory.SLEEP_CAP -> {
            drawPath(SleepCapShape, Sky)
            drawCircle(Color.White, radius = 3f, center = Offset(53f, 11f))
            translate(56f, -8f) { drawPath(SleepZLarge, Navy, style = Stroke(width = 1.2f)) }
            translate(64f, -16f) { drawPath(SleepZSmall, Navy, style = Stroke(width = 1.2f)) }
        }
        PondAccessory.RAIN_CLOUD -> {
            drawCircle(StormCloud, radius = 5f, center = Offset(23f, 8f))
            drawCircle(StormCloud, radius = 6.5f, center = Offset(31f, 5f))
            drawCircle(StormCloud, radius = 5f, center = Offset(38f, 9f))
            drawRect(StormCloud, topLeft = Offset(23f, 8f), size = Size(15f, 6f))
            drawLine(Sky, Offset(25f, 17f), Offset(24f, 22f), strokeWidth = 1.2f, cap = StrokeCap.Round)
            drawLine(Sky, Offset(31f, 18f), Offset(30f, 23f), strokeWidth = 1.2f, cap = StrokeCap.Round)
            drawLine(Sky, Offset(37f, 17f), Offset(36f, 22f), strokeWidth = 1.2f, cap = StrokeCap.Round)
        }
        PondAccessory.CROSSED_SWORDS -> {
            drawLine(Silver, Offset(21f, -4f), Offset(39f, 14f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(Silver, Offset(39f, -4f), Offset(21f, 14f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            drawLine(Brown, Offset(21f, 14f), Offset(18f, 17f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Brown, Offset(39f, 14f), Offset(42f, 17f), strokeWidth = 3f, cap = StrokeCap.Round)
        }
        PondAccessory.SHACKLE -> {
            drawOval(Steel, topLeft = Offset(17f, 20f), size = Size(10f, 7f), style = Stroke(width = 1.8f))
            drawOval(Steel, topLeft = Offset(33f, 20f), size = Size(10f, 7f), style = Stroke(width = 1.8f))
            drawLine(Steel, Offset(27f, 23.5f), Offset(33f, 23.5f), strokeWidth = 1.8f)
        }
        PondAccessory.LAUREL -> repeat(LAUREL_LEAVES) { index ->
            val angle = PI.toFloat() + index * PI.toFloat() / (LAUREL_LEAVES - 1)
            drawCircle(Leaf, radius = 2.2f, center = Offset(30f + 13f * cos(angle), 19f + 5f * sin(angle)))
        }
        PondAccessory.SKULL_HELM -> {
            drawPath(SkullDome, Bone)
            drawRect(Bone, topLeft = Offset(25f, 19f), size = Size(10f, 5f))
            drawCircle(Ink, radius = 2.4f, center = Offset(26f, 14f))
            drawCircle(Ink, radius = 2.4f, center = Offset(34f, 14f))
            drawLine(Ink, Offset(27.5f, 20f), Offset(27.5f, 24f), strokeWidth = 0.8f)
            drawLine(Ink, Offset(30f, 20f), Offset(30f, 24f), strokeWidth = 0.8f)
            drawLine(Ink, Offset(32.5f, 20f), Offset(32.5f, 24f), strokeWidth = 0.8f)
        }
        PondAccessory.HARD_HAT -> {
            drawPath(HardHatDome, Nugget)
            drawRect(Nugget, topLeft = Offset(16f, 17f), size = Size(28f, 3f))
            drawRect(NuggetDark, topLeft = Offset(28.5f, 5.5f), size = Size(3f, 7f))
        }
        PondAccessory.GAS_MASK -> {
            drawOval(GasGreen, topLeft = Offset(12f, 27f), size = Size(24f, 18f))
            drawCircle(Lens, radius = 3.8f, center = Eye)
            drawCircle(Ink, radius = 3.8f, center = Eye, style = Stroke(width = 0.8f))
            drawCircle(Steel, radius = 3f, center = Offset(36f, 39f))
        }
        PondAccessory.MUSHROOM -> {
            drawRect(Cream, topLeft = Offset(28.4f, 12f), size = Size(3.2f, 7f))
            drawPath(MushroomCap, MushroomRed)
            drawCircle(Color.White, radius = 1.2f, center = Offset(26f, 6f))
            drawCircle(Color.White, radius = 1.2f, center = Offset(32f, 4f))
            drawCircle(Color.White, radius = 1.2f, center = Offset(35f, 8f))
        }
        PondAccessory.BLACK_ORB -> {
            drawCircle(Black, radius = 8f, center = Offset(30f, 5f))
            drawOval(Color.White.copy(alpha = 0.45f), topLeft = Offset(25f, 1f), size = Size(5f, 3f))
            drawCircle(SignalRed, radius = 1.2f, center = Offset(34f, 8f))
        }
        PondAccessory.GOLD_NUGGET -> {
            drawPath(NuggetShape, Nugget)
            drawLine(NuggetLight, Offset(26f, 12f), Offset(33f, 10f), strokeWidth = 1f, cap = StrokeCap.Round)
        }
        PondAccessory.CRYSTALS -> {
            drawPath(CrystalSmall, Teal)
            drawPath(CrystalLarge, Mint)
            drawPath(CrystalMedium, Teal)
        }
        PondAccessory.BLADE_RING -> {
            repeat(BLADE_TEETH) { index ->
                rotate(index * 360f / BLADE_TEETH, pivot = Offset(32f, 10f)) {
                    drawRect(Color.White, topLeft = Offset(31f, -0.5f), size = Size(2f, 3.2f))
                }
            }
            drawCircle(BladeOrange, radius = 7f, center = Offset(32f, 10f))
            drawCircle(BladeDark, radius = 2.2f, center = Offset(32f, 10f))
        }
        PondAccessory.NOTEBOOK -> rotate(-14f, pivot = Offset(38f, 4f)) {
            drawRoundRect(Black, topLeft = Offset(33f, -3f), size = Size(10f, 14f), cornerRadius = CornerRadius(1f, 1f))
            drawRect(Color.White, topLeft = Offset(34f, -1f), size = Size(8f, 1f))
            drawRect(Color.White, topLeft = Offset(34f, 2f), size = Size(6f, 1f))
            drawRect(Color.White, topLeft = Offset(34f, 5f), size = Size(7f, 1f))
        }
        PondAccessory.FOOTBALL_HELMET -> {
            drawPath(HelmetDome, HelmetBlue)
            drawRect(Black.copy(alpha = 0.75f), topLeft = Offset(20f, 15f), size = Size(22f, 5f))
        }
        PondAccessory.OPEN_BOOK -> drawParts(OpenBookArt)
        PondAccessory.BLOOD_WINGS -> drawParts(BloodWingsArt)
        PondAccessory.HARPOON -> drawParts(HarpoonArt)
        PondAccessory.SURGEON_CAP -> drawParts(SurgeonCapArt)
        PondAccessory.BUGLE -> drawParts(BugleArt)
        PondAccessory.SHINOBI_SCARF -> drawParts(ShinobiScarfArt)
        PondAccessory.PHONE -> drawParts(PhoneArt)
        PondAccessory.PENCIL -> drawParts(PencilArt)
    }
}

/** One shape of an accessory: a line [line] thick, or filled in when that is null. */
private class EggPart(path: String, val color: Color, line: Float? = null) {
    val shape = parsePath(path)
    val style = line?.let { Stroke(width = it, cap = StrokeCap.Round) } ?: Fill
}

private fun DrawScope.drawParts(parts: List<EggPart>) {
    parts.forEach { part -> drawPath(part.shape, part.color, style = part.style) }
}

private fun DrawScope.aura(aura: PondAura, time: Float) {
    when (aura) {
        PondAura.BALL -> {
            val bob = abs(sin(time * 2f * PI.toFloat())) * 8f
            drawCircle(Color.White, radius = 6f, center = Offset(30f, -6f - bob))
            drawCircle(Ink, radius = 6f, center = Offset(30f, -6f - bob), style = Stroke(width = 1.2f))
        }
        PondAura.MOON -> {
            val glow = 0.75f + 0.25f * sin(time * 2f * PI.toFloat())
            clipPath(MoonCut, clipOp = ClipOp.Difference) {
                drawCircle(MoonLight.copy(alpha = glow), radius = 7f, center = Offset(63f, -12f))
            }
        }
        PondAura.PORTAL -> {
            val pulse = 1f + 0.06f * sin(time * 2f * PI.toFloat())
            val width = 140f * pulse
            val height = 90f * pulse
            drawOval(
                color = Violet.copy(alpha = 0.6f),
                topLeft = Offset(60f - width / 2f, 40f - height / 2f),
                size = Size(width, height),
                style = Stroke(width = 2.5f),
            )
        }
        PondAura.PUMPKIN -> {
            val bob = sin(time * 2f * PI.toFloat()) * 3f
            drawCircle(Pumpkin, radius = 6f, center = Offset(66f, -6f + bob))
            drawLine(Leaf, Offset(66f, -12f + bob), Offset(67f, -16f + bob), strokeWidth = 2f)
        }
        PondAura.BLAZE -> repeat(BLAZE_FLAMES) { index ->
            // Whole turns, so the fire doesn't jump when the time starts over
            val flicker = sin((time * (2 + index % 2) + index * 0.37f) * 2f * PI.toFloat())
            val middle = 1f - abs(index - BLAZE_FLAMES / 2) / BLAZE_FLAMES.toFloat()
            translate(28f + index * 14f, 17f) {
                scale(1.5f + middle, (1.6f + 1.6f * middle) * (1f + 0.18f * flicker), pivot = FlameFoot) {
                    drawPath(FlameShape, Flame.copy(alpha = 0.9f))
                    scale(0.5f, 0.55f, pivot = FlameFoot) { drawPath(FlameShape, StarYellow) }
                }
            }
        }
        else -> repeat(PARTICLES) { index ->
            // Each particle rises and fades, a third of a cycle behind the one before
            val rise = (time + index / PARTICLES.toFloat()) % 1f
            val x = 24f + index * 30f + sin((rise + index) * 2f * PI.toFloat()) * 4f
            val y = 14f - rise * 36f
            particle(aura, Offset(x, y), alpha = 1f - rise)
        }
    }
}

private fun DrawScope.particle(aura: PondAura, at: Offset, alpha: Float) {
    when (aura) {
        PondAura.FLAMES -> translate(at.x, at.y) { drawPath(FlameShape, Flame.copy(alpha = alpha)) }
        PondAura.NOTES -> {
            drawCircle(Navy.copy(alpha = alpha), radius = 2.6f, center = at)
            drawLine(Navy.copy(alpha = alpha), at + Offset(2.4f, 0f), at + Offset(2.4f, -9f), strokeWidth = 1.4f)
        }
        PondAura.STARS -> translate(at.x, at.y) { drawPath(StarShape, StarYellow.copy(alpha = alpha)) }
        PondAura.SPARKLES -> translate(at.x, at.y) { drawPath(SparkleShape, Color.White.copy(alpha = alpha)) }
        PondAura.HEARTS -> translate(at.x, at.y) { drawPath(HeartShape, HotPink.copy(alpha = alpha)) }
        PondAura.SNOW -> drawCircle(Color.White.copy(alpha = alpha), radius = 2.2f, center = at)
        PondAura.COINS -> {
            drawCircle(Gold.copy(alpha = alpha), radius = 3f, center = at)
            drawCircle(Brown.copy(alpha = alpha * 0.6f), radius = 3f, center = at, style = Stroke(width = 0.8f))
        }
        PondAura.BUBBLES -> drawCircle(
            Color.White.copy(alpha = alpha),
            radius = 3f,
            center = at,
            style = Stroke(width = 1f),
        )
        PondAura.SIGNAL -> drawCircle(
            SignalRed.copy(alpha = alpha),
            radius = 3.4f,
            center = at,
            style = Stroke(width = 1f),
        )
        PondAura.ASH -> drawCircle(Ash.copy(alpha = alpha), radius = 1.8f, center = at)
        PondAura.SPORES -> drawCircle(Spore.copy(alpha = alpha), radius = 1.8f, center = at)
        PondAura.CLOUDS -> translate(at.x, at.y) { drawPath(CloudShape, Color.White.copy(alpha = alpha)) }
        PondAura.PETALS -> rotate(alpha * 200f, pivot = at) {
            drawOval(Pink.copy(alpha = alpha), topLeft = at - Offset(3.2f, 1.7f), size = Size(6.4f, 3.4f))
        }
        PondAura.PANELS -> translate(at.x, at.y) {
            drawPath(PanelStrip, Color.White.copy(alpha = alpha))
            drawPath(PanelLines, Ink.copy(alpha = alpha), style = Stroke(width = 0.9f))
        }
        PondAura.BALL, PondAura.MOON, PondAura.PORTAL, PondAura.PUMPKIN, PondAura.BLAZE -> Unit
    }
}

private fun DrawScope.drawRoundLens(topLeft: Offset) {
    drawRoundRect(
        color = Ink,
        topLeft = topLeft,
        size = Size(13f, 8f),
        cornerRadius = CornerRadius(3f, 3f),
    )
}

private fun sleepyZ(height: Float) = Path().apply {
    moveTo(0f, 0f)
    lineTo(height, 0f)
    lineTo(0f, height)
    lineTo(height, height)
}

private fun triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) = Path().apply {
    moveTo(x1, y1)
    lineTo(x2, y2)
    lineTo(x3, y3)
    close()
}

private fun dome(left: Float, bottom: Float, right: Float, top: Float) = Path().apply {
    moveTo(left, bottom)
    cubicTo(left, top, right, top, right, bottom)
    close()
}

private fun diamond(centerX: Float, centerY: Float, halfWidth: Float, halfHeight: Float) = Path().apply {
    moveTo(centerX - halfWidth, centerY)
    lineTo(centerX, centerY - halfHeight)
    lineTo(centerX + halfWidth, centerY)
    lineTo(centerX, centerY + halfHeight)
    close()
}

private fun flame(at: Offset) = Path().apply {
    moveTo(at.x, at.y - 6f)
    cubicTo(at.x + 4f, at.y - 1f, at.x + 3f, at.y + 3f, at.x, at.y + 3f)
    cubicTo(at.x - 3f, at.y + 3f, at.x - 4f, at.y - 1f, at.x, at.y - 6f)
    close()
}

private fun star(at: Offset, radius: Float) = Path().apply {
    val inner = radius * 0.35f
    moveTo(at.x, at.y - radius)
    lineTo(at.x + inner, at.y - inner)
    lineTo(at.x + radius, at.y)
    lineTo(at.x + inner, at.y + inner)
    lineTo(at.x, at.y + radius)
    lineTo(at.x - inner, at.y + inner)
    lineTo(at.x - radius, at.y)
    lineTo(at.x - inner, at.y - inner)
    close()
}

private fun heart(at: Offset, radius: Float) = Path().apply {
    moveTo(at.x, at.y + radius)
    val wide = radius * 1.6f
    val narrow = radius * 0.6f
    cubicTo(at.x - wide, at.y - radius * 0.2f, at.x - narrow, at.y - radius * 1.4f, at.x, at.y - radius * 0.4f)
    cubicTo(at.x + narrow, at.y - radius * 1.4f, at.x + wide, at.y - radius * 0.2f, at.x, at.y + radius)
    close()
}

private const val PARTICLES = 3
private const val BLAZE_FLAMES = 5
private const val LAUREL_LEAVES = 7
private const val BLADE_TEETH = 10

private val Eye = Offset(24f, 36f)

// The shapes that never change are built once, on first use, and only moved while drawing
private val StrawDome by lazy { dome(20f, 17f, 40f, 4f) }
private val CatEarLeft by lazy { triangle(18f, 22f, 22f, 6f, 30f, 19f) }
private val CatEarRight by lazy { triangle(32f, 17f, 38f, 3f, 43f, 17f) }
private val CatEarInnerLeft by lazy { triangle(21f, 19f, 23f, 11f, 27f, 18f) }
private val CatEarInnerRight by lazy { triangle(35f, 16f, 38f, 8f, 40f, 16f) }
private val CrownShape by lazy {
    Path().apply {
        moveTo(18f, 18f)
        lineTo(18f, 7f)
        lineTo(23f, 12f)
        lineTo(28f, 3f)
        lineTo(33f, 12f)
        lineTo(38f, 7f)
        lineTo(38f, 18f)
        close()
    }
}
private val CapDiamond by lazy { diamond(30f, 9f, 17f, 5f) }
private val WitchCone by lazy { triangle(21f, 17f, 35f, -10f, 39f, 17f) }
private val HornLeft by lazy { triangle(20f, 21f, 15f, 5f, 27f, 18f) }
private val HornRight by lazy { triangle(33f, 16f, 35f, 0f, 42f, 15f) }
private val BowLeft by lazy { triangle(36f, 14f, 27f, 7f, 27f, 21f) }
private val BowRight by lazy { triangle(36f, 14f, 45f, 7f, 45f, 21f) }
private val PartyCone by lazy { triangle(21f, 18f, 30f, -6f, 39f, 18f) }
private val SantaHatShape by lazy {
    Path().apply {
        moveTo(18f, 17f)
        quadraticTo(28f, -4f, 47f, 6f)
        lineTo(41f, 17f)
        close()
    }
}
private val SleepCapShape by lazy {
    Path().apply {
        moveTo(20f, 18f)
        quadraticTo(34f, -2f, 52f, 10f)
        lineTo(40f, 18f)
        close()
    }
}
private val SleepZLarge by lazy { sleepyZ(6f) }
private val SleepZSmall by lazy { sleepyZ(4f) }
private val SkullDome by lazy { dome(21f, 20f, 39f, 4f) }
private val HardHatDome by lazy { dome(20f, 18f, 40f, 5f) }
private val HelmetDome by lazy { dome(17f, 22f, 43f, 4f) }
private val MushroomCap by lazy { dome(21f, 12f, 39f, -2f) }
private val NuggetShape by lazy {
    Path().apply {
        moveTo(23f, 16f)
        cubicTo(22f, 9f, 28f, 6f, 33f, 8f)
        cubicTo(38f, 8f, 39f, 14f, 36f, 17f)
        close()
    }
}
private val CrystalSmall by lazy {
    Path().apply {
        moveTo(26f, 10f)
        lineTo(29.6f, 14.8f)
        lineTo(28.4f, 20.8f)
        lineTo(23.6f, 20.8f)
        lineTo(22.4f, 14.8f)
        close()
    }
}
private val CrystalLarge by lazy {
    Path().apply {
        moveTo(35f, 5f)
        lineTo(39.8f, 11.4f)
        lineTo(38.2f, 19.4f)
        lineTo(31.8f, 19.4f)
        lineTo(30.2f, 11.4f)
        close()
    }
}
private val CrystalMedium by lazy {
    Path().apply {
        moveTo(43f, 11f)
        lineTo(46.0f, 15.0f)
        lineTo(45.0f, 20.0f)
        lineTo(41.0f, 20.0f)
        lineTo(40.0f, 15.0f)
        close()
    }
}
private val OpenBookArt by lazy {
    listOf(
        EggPart("M30,12 L13,10 L13,-6 L30,-3 L47,-6 L47,10 Z", Brown),
        EggPart("M30,10 C25,6 19,6 15,7.5 L15,-6 C19,-8 25,-7 30,-3 Z", Cream),
        EggPart("M30,10 C35,6 41,6 45,7.5 L45,-6 C41,-8 35,-7 30,-3 Z", Cream),
        EggPart("M18,-2 L27,0", Brown, line = 1f),
        EggPart("M18,2 L27,4", Brown, line = 1f),
        EggPart("M33,0 L42,-2", Brown, line = 1f),
        EggPart("M33,4 L42,2", Brown, line = 1f),
    )
}
private val BloodWingsArt by lazy {
    listOf(
        EggPart("M66,15 C64,-2 76,-16 96,-18 C92,-12 93,-8 97,-5 C91,-4 90,0 92,4 C85,4 82,10 78,16 Z", WingDark),
        EggPart(
            "M54,15 C48,-6 58,-22 80,-26 C76,-19 77,-14 82,-12 C75,-10 74,-5 77,-1 C70,-1 69,5 71,9 " +
                "C65,8 64,12 64,16 Z",
            WingRed,
        ),
        EggPart("M58,11 C56,-3 62,-13 72,-18", WingDark, line = 1.2f),
    )
}
private val HarpoonArt by lazy {
    listOf(
        EggPart("M20,22 L62,-10", Brown, line = 2.6f),
        EggPart("M60,-8 L76,-20", Silver, line = 2.4f),
        EggPart("M78,-22 L67,-19 L72,-15 L74,-11 Z", Silver),
        EggPart("M34,11 C40,18 50,10 46,2", Rope, line = 1.5f),
        EggPart("M36,10 L39,14 M40,7 L43,11", Rope, line = 1.6f),
    )
}
private val SurgeonCapArt by lazy {
    listOf(
        EggPart("M16,19 C13,2 43,-3 45,16 Z", Surgical),
        EggPart("M15,20 L45,16", SurgicalDark, line = 3.6f),
        EggPart("M45,16 L53,12", SurgicalDark, line = 1.8f),
        EggPart("M45,16 L53,19", SurgicalDark, line = 1.8f),
        EggPart("M30,3 L30,11", Color.White, line = 2f),
        EggPart("M26,7 L34,7", Color.White, line = 2f),
    )
}
private val BugleArt by lazy {
    listOf(
        EggPart("M50,2 C58,-6 58,14 40,11 L24,9", NuggetDark, line = 2.4f),
        EggPart("M50,2 L20,4", Gold, line = 3f),
        EggPart("M22,1 C14,0 9,-4 5,-9 L5,17 C9,12 14,8 22,7 Z", Gold),
        EggPart("M5,-9 L5,17", NuggetDark, line = 2f),
        EggPart("M32,3 L32,-3", NuggetDark, line = 2f),
        EggPart("M38,3 L38,-3", NuggetDark, line = 2f),
    )
}
private val PhoneArt by lazy {
    listOf(
        EggPart("M8,-6 L46,-12 L49,7 L11,13 Z", Ink, line = 2.4f),
        EggPart("M8,-6 L46,-12 L49,7 L11,13 Z", Ink),
        EggPart("M12,-5 L45.5,-10.3 L48,5.6 L14.5,10.9 Z", Color.White),
        // The corners of a viewfinder and the light that says it is filming
        EggPart("M16.5,1 L15.9,-2.6 L19.5,-3.2", Ink, line = 1.3f),
        EggPart("M38,-6.1 L41.6,-6.7 L42.2,-3.1", Ink, line = 1.3f),
        EggPart("M43.2,0.4 L43.8,4 L40.2,4.6", Ink, line = 1.3f),
        EggPart("M21.7,7.5 L18.1,8.1 L17.5,4.5", Ink, line = 1.3f),
        EggPart("M29.8,0.3 L30,0.3", Red, line = 6f),
    )
}
private val PencilArt by lazy {
    listOf(
        EggPart("M35,17 L65,-7", Gold, line = 5f),
        EggPart("M37,18 L67,-6", NuggetDark, line = 1.4f),
        EggPart("M63,-5.4 L66,-7.8", Silver, line = 5.4f),
        EggPart("M67,-8.6 L69,-10.2", Pink, line = 5.4f),
        EggPart("M25,25 L31.8,14.6 L37.2,21.2 Z", Cream),
        EggPart("M25,25 L27.4,21.3 L29.3,23.7 Z", Ink),
    )
}
private val PanelStrip by lazy { parsePath("M-4,-9 L4,-9 L4,9 L-4,9 Z") }
private val PanelLines by lazy {
    parsePath("M-4,-9 L4,-9 L4,9 L-4,9 Z M-4,-4.5 L4,-4.5 M-4,0 L4,0 M-4,4.5 L4,4.5")
}
private val ShinobiScarfArt by lazy {
    listOf(
        EggPart("M34,24 L70,-8", Ink, line = 3f),
        EggPart("M34,24 L42,17", ScarfDark, line = 3.6f),
        EggPart("M43,20 L38,14", Gold, line = 2.2f),
        EggPart("M42,19 C54,12 60,22 74,12 C72,20 62,28 48,25 Z", ScarfDark),
        EggPart("M43,21 C54,20 62,32 78,24 C74,33 58,36 44,28 Z", ScarfOrange),
        EggPart("M38,15 C46,18 48,25 46,32 C42,32 38,28 36,22 Z", ScarfOrange),
    )
}
private val MoonCut by lazy { Path().apply { addOval(Rect(Offset(67f, -14f), 7f)) } }

// The particles of an aura are drawn at the origin and moved to where each one is
private val FlameShape by lazy { flame(Offset.Zero) }
private val StarShape by lazy { star(Offset.Zero, 5f) }
private val SparkleShape by lazy { star(Offset.Zero, 3.5f) }
private val HeartShape by lazy { heart(Offset.Zero, 4f) }
private val CloudShape by lazy {
    // One outline, as puffs drawn over each other would show through where they overlap
    parsePath("M-8,3 C-12,3 -12,-2 -7,-2 C-7,-7 0,-8 2,-4 C6,-7 10,-3 8,-1 C12,0 11,3 8,3 Z")
}
private val FlameFoot = Offset(0f, 3f)

private val Gold = Color(0xFFF4C430)
private val Straw = Color(0xFFE8C26A)
private val StrawLight = Color(0xFFF2D88A)
private val Red = Color(0xFFC0392B)
private val Ink = Color(0xFF222222)
private val Navy = Color(0xFF2E4A9E)
private val Silver = Color(0xFFC9CED6)
private val Brown = Color(0xFF7A4B2A)
private val Pink = Color(0xFFF7B6C8)
private val HotPink = Color(0xFFFF5C8A)
private val Glass = Color(0x6698D8F0)
private val Cloud = Color(0xFFDADADA)
private val Purple = Color(0xFF4B2C6F)
private val Violet = Color(0xFF8E44FF)
private val Sky = Color(0xFF3FA7F5)
private val StormCloud = Color(0xFF7C8594)
private val Flame = Color(0xFFFF7A1A)
private val StarYellow = Color(0xFFFFE066)
private val MoonLight = Color(0xFFFFE9A8)
private val Pumpkin = Color(0xFFF28C28)
private val Leaf = Color(0xFF3B7D2C)
private val Steel = Color(0xFF8A8F99)
private val Bone = Color(0xFFECE7D8)
private val GasGreen = Color(0xFF4A5A4A)
private val Lens = Color(0xFFB8D8E8)
private val MushroomRed = Color(0xFFD94A3A)
private val Cream = Color(0xFFEFE3C8)
private val Black = Color(0xFF141414)
private val SignalRed = Color(0xFFE2312B)
private val Nugget = Color(0xFFF2C230)
private val NuggetDark = Color(0xFFE4A91A)
private val NuggetLight = Color(0xFFFFF3B0)
private val Mint = Color(0xFF7FE0D0)
private val Teal = Color(0xFF6BD0C2)
private val BladeOrange = Color(0xFFE5532D)
private val BladeDark = Color(0xFF8A2610)
private val HelmetBlue = Color(0xFF2B5FC9)
private val Ash = Color(0xFF8A8480)
private val Spore = Color(0xFF9ACD5F)
private val WingRed = Color(0xFFB3202A)
private val WingDark = Color(0xFF6E1018)
private val Rope = Color(0xFFB99A6B)
private val Surgical = Color(0xFF4FA8A0)
private val SurgicalDark = Color(0xFF347C76)
private val ScarfOrange = Color(0xFFC4572B)
private val ScarfDark = Color(0xFF8E3A1B)
