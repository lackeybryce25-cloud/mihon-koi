package eu.kanade.presentation.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import eu.kanade.domain.nemo.PondAura
import eu.kanade.domain.nemo.PondEgg
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * The [egg] of a fish drawn over it: what floats around it and what it wears. Drawing happens in the fish's own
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
    egg.aura?.let { floating ->
        val bareHead = egg.accessory == null
        Canvas(modifier = modifier) {
            inFishUnits { attached(layout, floating.anchorPoint()) { aura(floating, time.value, bareHead) } }
        }
    }
    egg.accessory?.let { worn ->
        val item = remember(worn) { worn.art() }
        // In a layer of its own, so the moving parts don't have it drawn anew each frame
        Canvas(modifier = modifier.graphicsLayer()) {
            inFishUnits { attached(layout, item.anchor) { drawParts(item.parts, bodyColor) } }
        }
    }
}

/** Draws in the fish's own 120 by 80 units. */
internal inline fun DrawScope.inFishUnits(draw: DrawScope.() -> Unit) {
    scale(size.width / POND_FISH_WIDTH, size.width / POND_FISH_WIDTH, pivot = Offset.Zero) { draw() }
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

private fun PondAura.anchorPoint(): PondAnchorPoint? = when (this) {
    PondAura.BALL, PondAura.BASKETBALL, PondAura.TENNIS_BALL -> PondAnchorPoint.HEAD_TOP
    PondAura.BLAZE -> PondAnchorPoint.SPINE
    PondAura.PORTAL -> null
    else -> PondAnchorPoint.BACK
}

private fun DrawScope.aura(aura: PondAura, time: Float, bareHead: Boolean) {
    val wave = sin(time * 2f * PI.toFloat())
    when (aura) {
        PondAura.BALL, PondAura.BASKETBALL -> {
            // It bounces on the head itself, or above whatever is worn there
            val rest = if (bareHead) 11f else -14f
            floating(aura, Offset(30f, rest - abs(wave) * 20f), turn = 360f * time)
        }
        PondAura.TENNIS_BALL -> floating(aura, Offset(6f, 8f - abs(wave) * 24f), turn = 360f * time)
        PondAura.APPLE -> floating(aura, Offset(76f, -7f + wave * 2f), turn = 8f * wave)
        PondAura.PUMPKIN -> floating(aura, Offset(70f, -8f + wave * 3f))
        PondAura.MOON -> {
            drawCircle(EggColors.GoldLight.copy(alpha = 0.16f + 0.08f * wave), radius = 17f, center = MoonSpot)
            floating(aura, MoonSpot)
        }
        PondAura.RED_MOON -> {
            drawCircle(EggColors.Red.copy(alpha = 0.26f + 0.1f * wave), radius = 17f, center = MoonSpot)
            floating(aura, MoonSpot)
        }
        PondAura.SAUCER -> translate(5f * wave, 0f) {
            drawPath(SaucerBeam, EggColors.Lime.copy(alpha = 0.26f + 0.12f * sin(time * 6f * PI.toFloat())))
            floating(aura, Offset(72f, -18f), turn = 5f * wave)
        }
        PondAura.PORTAL -> listOf(1f to EggColors.Purple, 0.9f to PortalLight).forEach { (reach, color) ->
            val width = 144f * reach * (1f + 0.05f * wave)
            val height = 96f * reach * (1f - 0.05f * wave)
            drawOval(
                color = color.copy(alpha = 0.8f),
                topLeft = Offset(60f - width / 2f, 40f - height / 2f),
                size = Size(width, height),
                style = Stroke(width = 3f),
            )
        }
        PondAura.BLAZE -> repeat(BLAZE_FLAMES) { index ->
            // Whole turns, so the fire doesn't jump when the time starts over
            val flicker = sin((time * (2 + index % 2) + index * 0.37f) * 2f * PI.toFloat())
            val middle = 1f - abs(index - BLAZE_FLAMES / 2) / BLAZE_FLAMES.toFloat()
            translate(28f + index * 14f, 18f) {
                scale(1.5f + middle, (1.4f + 1.4f * middle) * (1f + 0.18f * flicker), pivot = Offset.Zero) {
                    translate(0f, -4f) { drawParts(ParticleArt.getValue(PondAura.FLAMES)) }
                }
            }
        }
        else -> repeat(PARTICLES) { index ->
            // Each piece is a third of a cycle behind the one before
            val age = (time + index / PARTICLES.toFloat()) % 1f
            val x = 24f + index * 30f + sin((age + index) * 2f * PI.toFloat()) * 4f
            val y = if (aura in FallingAuras) age * 38f - 26f else 12f - age * 38f
            particle(aura, index, Offset(x, y), age)
        }
    }
}

private fun DrawScope.floating(aura: PondAura, at: Offset, turn: Float = 0f) {
    translate(at.x, at.y) {
        rotate(turn, pivot = Offset.Zero) { drawParts(FloatingArt.getValue(aura)) }
    }
}

/** One piece of [aura] at [at], [age] of the way from where it appears to where it is gone. */
private fun DrawScope.particle(aura: PondAura, index: Int, at: Offset, age: Float) {
    val alpha = 1f - age
    when (aura) {
        PondAura.BUBBLES -> {
            drawCircle(EggColors.Glass.copy(alpha = alpha * 0.35f), radius = 4.4f, center = at)
            drawCircle(EggColors.White.copy(alpha = alpha), radius = 4.4f, center = at, style = Stroke(width = 1.3f))
            drawCircle(EggColors.White.copy(alpha = alpha), radius = 1f, center = at + Offset(-1.6f, -1.6f))
        }
        PondAura.SIGNAL -> listOf(2.4f, 5.4f, 8.4f).forEach { radius ->
            drawArc(
                color = EggColors.Red.copy(alpha = alpha),
                startAngle = 225f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = at - Offset(radius, radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 1.9f, cap = StrokeCap.Round),
            )
        }
        PondAura.SPORES -> {
            drawCircle(EggColors.Lime.copy(alpha = alpha * 0.35f), radius = 4.6f, center = at)
            drawCircle(EggColors.Lime.copy(alpha = alpha), radius = 2.2f, center = at)
        }
        PondAura.SMOKE -> {
            drawCircle(EggColors.Black.copy(alpha = alpha * 0.8f), radius = 5f + 8f * age, center = at)
            drawCircle(EggColors.GreyDark.copy(alpha = alpha * 0.8f), 2.4f + 4f * age, at + Offset(-1.6f, -2f))
        }
        PondAura.MUSHI -> translate(at.x, at.y) {
            val strength = sin(age * PI.toFloat())
            rotate(40f * sin((age + index) * 2f * PI.toFloat()), pivot = Offset.Zero) {
                drawPath(MushiStrand, EggColors.Mint.copy(alpha = strength * 0.35f), style = MushiGlow)
                drawPath(MushiStrand, EggColors.White.copy(alpha = strength), style = MushiLine)
            }
        }
        else -> translate(at.x, at.y) {
            // They grow and shrink away, as fading would show their outlines through them
            val growth = minOf(1f, 0.3f + age * 5f, alpha * 3f)
            val turn = if (aura in TumblingAuras) 360f * age + index * 70f else 0f
            val flap = if (aura == PondAura.BUTTERFLIES) 0.3f + 0.7f * abs(sin(age * 8f * PI.toFloat())) else 1f
            rotate(turn, pivot = Offset.Zero) {
                scale(growth * flap, growth, pivot = Offset.Zero) {
                    val parts = if (aura == PondAura.CONFETTI) ConfettiArt[index] else ParticleArt.getValue(aura)
                    drawParts(parts)
                }
            }
        }
    }
}

private const val PARTICLES = 3
private const val BLAZE_FLAMES = 5

private val FallingAuras = setOf(
    PondAura.SNOW,
    PondAura.ASH,
    PondAura.PETALS,
    PondAura.LEAVES,
    PondAura.CONFETTI,
)
private val TumblingAuras = setOf(PondAura.PETALS, PondAura.LEAVES, PondAura.CONFETTI, PondAura.ASH)

private val MoonSpot = Offset(68f, -15f)
private val SaucerBeam by lazy { parsePath("M66,-15 L78,-15 L88,14 L56,14 Z") }
private val MushiStrand by lazy { parsePath("M-8,1 C-5,-5 -1,5 2,0 C4,-3 7,-3 9,1") }
private val MushiGlow = Stroke(width = 5f, cap = StrokeCap.Round)
private val MushiLine = Stroke(width = 1.6f, cap = StrokeCap.Round)
private val PortalLight = Color(0xFFB07CFF)

/** What rises from the fish, drawn around the middle of one piece. */
private val ParticleArt: Map<PondAura, List<EggPart>> = mapOf(
    PondAura.FLAMES to listOf(
        EggPart(
            "M0,-8 C5,-2 5,2 3,4 C1,6 -1,6 -3,4 C-5,2 -4,-1 -2.6,-2.4 C-2,-1 -1.4,-1 -1,-2 C-0.4,-4 -0.6,-6 0,-8 Z",
            EggColors.Orange,
        ),
        EggPart("M0.4,-2.4 C2.4,0 2,3.6 0,3.8 C-2,3.6 -2,1 -0.6,0 C0,-0.4 0.4,-1.4 0.4,-2.4 Z", EggColors.GoldLight),
    ),
    PondAura.WISPS to listOf(
        EggPart(
            "M0,-8 C5,-2 5,2 3,4 C1,6 -1,6 -3,4 C-5,2 -4,-1 -2.6,-2.4 C-2,-1 -1.4,-1 -1,-2 C-0.4,-4 -0.6,-6 0,-8 Z",
            EggColors.Sky,
        ),
        EggPart("M0.4,-2.4 C2.4,0 2,3.6 0,3.8 C-2,3.6 -2,1 -0.6,0 C0,-0.4 0.4,-1.4 0.4,-2.4 Z", EggColors.White),
    ),
    PondAura.NOTES to listOf(
        EggPart("M2,3 L2,-7", EggColors.White, line = 1.6f),
        EggPart("M2,-7 Q6,-5.6 6,-2", EggColors.White, line = 1.8f),
        EggPart("M2.8,3.4 C2.6,6.4 -3.4,7 -3.4,4 C-3.4,1.2 2.6,0.4 2.8,3.4 Z", EggColors.White),
    ),
    PondAura.STARS to listOf(
        EggPart(
            "M0.0,-6.0 L1.6,-2.2 L5.7,-1.9 L2.6,0.8 L3.5,4.9 L0.0,2.7 L-3.5,4.9 L-2.6,0.8 L-5.7,-1.9 L-1.6,-2.2 Z",
            EggColors.Gold,
        ),
        EggPart("M-1,-1.4 L-0.9,-1.4", EggColors.GoldLight, line = 1.8f),
    ),
    PondAura.SPARKLES to listOf(
        EggPart("M0,-6 Q0.9,-0.9 6,0 Q0.9,0.9 0,6 Q-0.9,0.9 -6,0 Q-0.9,-0.9 0,-6 Z", EggColors.White),
    ),
    PondAura.HEARTS to listOf(
        EggPart("M0,5 C-9,-1 -4,-8 0,-3 C4,-8 9,-1 0,5 Z", EggColors.HotPink),
        EggPart("M-3.2,-2.4 Q-2.8,-3.6 -1.8,-3.4", EggColors.White, line = 1.1f),
    ),
    PondAura.SNOW to listOf(
        EggPart("M0,-4.6 L0,4.6 M-4,-2.3 L4,2.3 M-4,2.3 L4,-2.3", EggColors.White, line = 1.5f),
    ),
    PondAura.COINS to listOf(
        EggPart("M0,0 L0.1,0", EggColors.Gold, line = 9.2f),
        EggPart("M0,0 L0.1,0", EggColors.GoldDark, line = 6f),
        EggPart("M0,-1.4 L0,1.4", EggColors.GoldLight, line = 1.5f),
    ),
    PondAura.ASH to listOf(
        EggPart("M-2.6,-1 L0.4,-2.6 L2.8,-0.4 L1.4,2.2 L-1.8,1.8 Z", EggColors.Grey),
    ),
    PondAura.CLOUDS to listOf(
        EggPart(
            "M-8,4 C-13,4 -12,-3 -7,-2.6 C-7,-8 1,-9 3,-4.6 C7,-7 11,-3 9,-0.6 C12.6,0 12,4 8,4 Z",
            EggColors.White,
        ),
        EggPart("M-7,2.6 L7,2.6", EggColors.CreamDark, line = 1.2f),
    ),
    PondAura.PETALS to listOf(
        EggPart("M-5,0 C-3,-4.4 2,-3.6 5,-1.6 L3.6,0 L5,1.6 C2,3.6 -3,4.4 -5,0 Z", EggColors.Pink),
    ),
    PondAura.LEAVES to listOf(
        EggPart("M-6,0 C-3,-5 3,-5 7,0 C3,5 -3,5 -6,0 Z", EggColors.Orange),
        EggPart("M-8.4,0.6 L4,0", EggColors.OrangeDark, line = 1f),
    ),
    PondAura.PANELS to listOf(
        EggPart("M-4,-9 L4,-9 L4,9 L-4,9 Z", EggColors.White),
        EggPart("M-4,-4.5 L4,-4.5 M-4,0 L4,0 M-4,4.5 L4,4.5", EggColors.Ink, line = 1f),
        EggPart("M-2,-6.8 L1,-6.8 M0,-2.2 L2,-2.2 M-2,2.2 L1.6,2.2 M-1,6.8 L2,6.8", EggColors.Steel, line = 1.3f),
    ),
    PondAura.BUTTERFLIES to listOf(
        EggPart("M0,0 C-3,-8 -9,-6 -7,-1 C-6,1 -3,1 0,0.6 C3,1 6,1 7,-1 C9,-6 3,-8 0,0 Z", EggColors.Sky),
        EggPart("M0,0.6 C-4,1 -6,4 -4,6 C-2,7 -0.6,4 0,1 C0.6,4 2,7 4,6 C6,4 4,1 0,0.6 Z", EggColors.SkyDark),
        EggPart("M0,-2 L0,4", EggColors.Ink, line = 1.3f),
    ),
    PondAura.CHAT to listOf(
        EggPart("M-7,-5 L7,-5 L7,3 L-1,3 L-4.6,6.6 L-4,3 L-7,3 Z", EggColors.White),
        EggPart("M-4,-2.4 L4,-2.4", EggColors.HotPink, line = 1.4f),
        EggPart("M-4,0.6 L1.6,0.6", EggColors.Sky, line = 1.4f),
    ),
    PondAura.FLOWERS to listOf(
        EggPart("M0,-3 L0.1,-3", EggColors.White, line = 4.6f),
        EggPart("M2.9,-0.9 L3,-0.9", EggColors.White, line = 4.6f),
        EggPart("M1.8,2.4 L1.9,2.4", EggColors.White, line = 4.6f),
        EggPart("M-1.8,2.4 L-1.7,2.4", EggColors.White, line = 4.6f),
        EggPart("M-2.9,-0.9 L-2.8,-0.9", EggColors.White, line = 4.6f),
        EggPart("M0,0 L0.1,0", EggColors.Gold, line = 3.4f),
    ),
)

/** A piece of confetti for each place in the row, all in colors of their own. */
private val ConfettiArt = listOf(EggColors.HotPink, EggColors.Gold, EggColors.Sky).map { color ->
    listOf(EggPart("M-3.4,-1.6 L3.4,-1.6 L3.4,1.6 L-3.4,1.6 Z", color))
}

/** What hangs near the fish, drawn around its own middle. */
private val FloatingArt: Map<PondAura, List<EggPart>> = mapOf(
    PondAura.BALL to listOf(
        EggPart("M0,0 L0.1,0", EggColors.White, line = 14f),
        EggPart(
            "M0.0,-3.0 L1.4,-2.0 L2.9,-0.9 L2.3,0.8 L1.8,2.4 L0.0,2.4 L-1.8,2.4 L-2.3,0.8 L-2.9,-0.9 L-1.4,-2.0 Z",
            EggColors.Ink,
        ),
        EggPart(
            "M0,-3 L0,-6 M2.9,-0.9 L5.8,-1.9 M1.8,2.4 L3.6,4.9 M-1.8,2.4 L-3.6,4.9 M-2.9,-0.9 L-5.8,-1.9",
            EggColors.Ink,
            line = 1.1f,
        ),
    ),
    PondAura.BASKETBALL to listOf(
        EggPart("M0,0 L0.1,0", EggColors.Orange, line = 15.2f),
        EggPart(
            "M-7.4,0 L7.4,0 M0,-7.4 L0,7.4 M-5.2,-5.2 Q-1,0 -5.2,5.2 M5.2,-5.2 Q1,0 5.2,5.2",
            EggColors.BrownDark,
            line = 1.1f,
        ),
        EggPart("M-3.4,-5 Q-1.8,-6 -1.2,-6", EggColors.White, line = 1.1f),
    ),
    PondAura.TENNIS_BALL to listOf(
        EggPart("M0,0 L0.1,0", EggColors.Lime, line = 10.8f),
        EggPart("M-3.4,-4 Q0.4,0 -3.4,4 M3.4,-4 Q-0.4,0 3.4,4", EggColors.White, line = 1.2f),
    ),
    PondAura.APPLE to listOf(
        EggPart("M0,-4 C-4,-7.4 -9,-4 -8,2 C-7,8 -3,9.4 0,7.6 C3,9.4 7,8 8,2 C9,-4 4,-7.4 0,-4 Z", EggColors.Red),
        EggPart("M0,-4 Q0,-7 1.6,-9", EggColors.BrownDark, line = 1.6f),
        EggPart("M1,-6.4 C2,-10 6,-10.6 8,-9.4 C7,-6.4 4,-5.4 1,-6.4 Z", EggColors.Green),
        EggPart("M-5.4,-1 Q-5,-3 -3.4,-3.4", EggColors.White, line = 1.5f),
    ),
    PondAura.SAUCER to listOf(
        EggPart("M-7,-3 C-6,-10 6,-10 7,-3 Z", EggColors.Glass),
        EggPart("M-15,0 C-12,-5 12,-5 15,0 C12,5 -12,5 -15,0 Z", EggColors.Silver),
        EggPart("M-15,0 C-10,2 10,2 15,0 C12,5 -12,5 -15,0 Z", EggColors.Steel),
        EggPart("M-8,1.4 L-7.9,1.4", EggColors.Lime, line = 2.8f),
        EggPart("M0,2.4 L0.1,2.4", EggColors.Lime, line = 2.8f),
        EggPart("M8,1.4 L8.1,1.4", EggColors.Lime, line = 2.8f),
        EggPart("M-3.4,-5.6 Q-2.6,-7.2 -0.6,-7.4", EggColors.White, line = 1.2f),
    ),
    PondAura.PUMPKIN to listOf(
        EggPart("M0,-5 C-4,-8 -10,-5 -10,1 C-10,7 -5,8.4 0,7 C5,8.4 10,7 10,1 C10,-5 4,-8 0,-5 Z", EggColors.Orange),
        EggPart("M-4,-5.4 Q-7,1 -4,7 M4,-5.4 Q7,1 4,7", EggColors.OrangeDark, line = 1.2f),
        EggPart("M0,-5.6 Q0,-8.6 2.4,-9.6", EggColors.Green, line = 2.4f),
        EggPart(
            "M-5,-1.6 L-1.6,-1 L-4,1.4 Z M5,-1.6 L1.6,-1 L4,1.4 Z M-5,3 L5,3 L2.6,5.4 L0.8,4.2 L-0.8,5.4 L-2.6,4.2 Z",
            EggColors.Ink,
        ),
    ),
    PondAura.MOON to listOf(
        EggPart("M3,-9 C-8,-10 -12,2 -5,7 C0,11 8,8 9,2 C4,5 -2,2 -2,-3 C-2,-6 0,-8 3,-9 Z", EggColors.GoldLight),
        EggPart("M-6,-1 Q-6,3 -3,5.4", EggColors.White, line = 1.4f),
    ),
    PondAura.RED_MOON to listOf(
        EggPart("M0,0 L0.1,0", EggColors.Red, line = 20f),
        EggPart("M-3,-3 L-2.9,-3", EggColors.RedDark, line = 3.8f),
        EggPart("M3.6,1.6 L3.7,1.6", EggColors.RedDark, line = 5.2f),
        EggPart("M-2.6,4.4 L-2.5,4.4", EggColors.RedDark, line = 2.6f),
        EggPart("M-6.6,-3.4 Q-5,-6.4 -2,-7.2", EggColors.Pink, line = 1.3f),
    ),
)
