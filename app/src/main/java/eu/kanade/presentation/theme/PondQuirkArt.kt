package eu.kanade.presentation.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import eu.kanade.domain.nemo.PondQuirk
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** How a quirk moves the whole fish, in the fish's own units and degrees, around its middle. */
internal data class QuirkMotion(
    val dx: Float = 0f,
    val dy: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f,
)

/** Where [quirk] has the fish at [time], from 0 to 1. The fish is back in its place at both ends. */
internal fun quirkMotion(quirk: PondQuirk, time: Float): QuirkMotion {
    val swell = fadeInAndOut(time)
    return when (quirk) {
        PondQuirk.STRETCH -> QuirkMotion(scaleX = 1f + 0.5f * swell, scaleY = 1f - 0.2f * swell)
        PondQuirk.HEADBUTT -> QuirkMotion(dx = through(time, 0f to 0f, 0.38f to 14f, 0.5f to -20f, 1f to 0f))
        PondQuirk.PUNCH -> QuirkMotion(dx = -8f * abs(sin(time * 2f * PI.toFloat())))
        PondQuirk.LOOK_BACK -> QuirkMotion(scaleX = turnedRound(time))
        PondQuirk.HANG -> QuirkMotion(scaleY = turnedRound(time))
        PondQuirk.THROW -> QuirkMotion(dy = -16f * swell, rotation = -360f * smooth(time))
        PondQuirk.DANCE -> {
            val step = sin(time * 6f * PI.toFloat())
            QuirkMotion(dy = -7f * abs(step), rotation = 13f * step)
        }
        PondQuirk.REWIND -> QuirkMotion(dx = 26f * swell)
        PondQuirk.DASH -> QuirkMotion(dx = -26f * swell)
        PondQuirk.JET -> QuirkMotion(dx = -16f * swell, dy = -6f * swell)
        PondQuirk.REV -> QuirkMotion(
            dx = 1.6f * swell * sin(time * 60f * PI.toFloat()),
            dy = 1.1f * swell * sin(time * 44f * PI.toFloat()),
        )
        PondQuirk.STOMP -> QuirkMotion(
            dy = through(time, 0f to 0f, 0.36f to -30f, 0.5f to 0f, 0.62f to -6f, 0.74f to 0f, 1f to 0f),
            scaleY = through(time, 0f to 1f, 0.45f to 1f, 0.53f to 0.82f, 0.66f to 1f, 1f to 1f),
        )
        PondQuirk.MUTATE, PondQuirk.ERUPT -> QuirkMotion(dx = 1.4f * swell * sin(time * 50f * PI.toFloat()))
        PondQuirk.SNEEZE -> QuirkMotion(
            dx = through(time, 0f to 0f, 0.42f to 9f, 0.5f to -13f, 1f to 0f),
            rotation = through(time, 0f to 0f, 0.42f to 12f, 0.5f to -10f, 1f to 0f),
        )
        PondQuirk.RAIL -> QuirkMotion(dx = through(time, 0f to 0f, RAIL_FIRES to 0f, 0.45f to 12f, 1f to 0f))
        else -> QuirkMotion()
    }
}

/** What [quirk] draws behind the fish. */
internal fun DrawScope.quirkBehind(quirk: PondQuirk, layout: PondFishLayout, time: Float) {
    when (quirk) {
        PondQuirk.LOOM -> loom(layout, time)
        PondQuirk.PULSE -> pulse(time)
        PondQuirk.EXPLOSION -> explosion(time)
        PondQuirk.REWIND -> echoes(layout, EggColors.Sky, away = -1f, time = time)
        PondQuirk.DASH -> {
            echoes(layout, EggColors.White, away = 1f, time = time)
            speedLines(time)
        }
        PondQuirk.CLOCK -> clock(time)
        PondQuirk.JET -> jet(layout, time)
        PondQuirk.EYES -> eyes(time)
        PondQuirk.FOCUS_LINES -> focusLines(time)
        PondQuirk.SPIRAL -> spiral(time)
        PondQuirk.TRANSMUTE -> transmute(time)
        PondQuirk.STEAM -> steam(time)
        PondQuirk.STOMP -> dust(time)
        PondQuirk.SOULS -> souls(layout, time)
        PondQuirk.MUTATE -> lightning(time)
        PondQuirk.RIVALS -> rivals(layout, time)
        else -> Unit
    }
}

/** What [quirk] draws over the fish. */
internal fun DrawScope.quirkInFront(quirk: PondQuirk, layout: PondFishLayout, time: Float) {
    val snout = layout.geometry.place(layout.art.mouth)
    when (quirk) {
        PondQuirk.FANFARE -> fanfare(layout, time)
        PondQuirk.DEFLECT -> sparks(snout, time, bursts = 3)
        PondQuirk.REV -> sparks(snout, time, bursts = 6)
        PondQuirk.PUNCH -> listOf(0.12f, 0.6f).forEachIndexed { hit, start ->
            ageOf(time, start, length = 0.34f)?.let { age ->
                impact(snout + Offset(-14f, -14f + hit * 24f), age, reach = 20f)
            }
        }
        PondQuirk.SHINE -> shine(layout, time)
        PondQuirk.PAGES -> pages(time)
        PondQuirk.SLASH -> slash(time)
        PondQuirk.ON_AIR -> onAir(time)
        PondQuirk.FRAME -> pictureFrame(time)
        PondQuirk.BLOOM -> bloom(time)
        PondQuirk.SPLAT -> splat(time)
        PondQuirk.HOLLOW -> hollow(snout, time)
        PondQuirk.RAIL -> rail(snout, time)
        PondQuirk.SNEEZE -> droplets(snout, time)
        PondQuirk.MUTATE -> mutation(layout, time)
        PondQuirk.ERUPT -> eruption(layout.geometry.place(layout.art.spine), time)
        else -> Unit
    }
}

private fun DrawScope.loom(layout: PondFishLayout, time: Float) {
    val strength = fadeInAndOut(time)
    val growth = 1f + 0.6f * strength
    translate(0f, -10f * strength) {
        scale(growth, pivot = Middle) {
            // Faded as one, or the tail would show through the body where they overlap
            drawIntoCanvas { canvas ->
                canvas.saveLayer(FishBox, Paint().apply { alpha = 0.7f * strength })
                silhouette(layout, LoomShade)
                canvas.restore()
            }
            val eye = layout.geometry.place(layout.art.eye)
            drawCircle(EggColors.White.copy(alpha = strength), radius = 3f, center = eye)
        }
    }
}

private fun DrawScope.pulse(time: Float) {
    listOf(0f, 0.18f).forEach { start ->
        val age = ageOf(time, start, length = 0.6f) ?: return@forEach
        drawCircle(
            color = PulseBlue.copy(alpha = (1f - age) * 0.9f),
            radius = 34f + 44f * age,
            center = Middle,
            style = Stroke(width = 3f - 2f * age),
        )
    }
}

private fun DrawScope.explosion(time: Float) {
    val growth = easeOut(time)
    BlastLayers.forEach { (reach, color) ->
        burst(Middle, reach * growth, color.copy(alpha = (1f - time) * 0.9f))
    }
}

/** Where the fish was or will be: outlines of it in a row, [away] from the way it swims or towards it. */
private fun DrawScope.echoes(layout: PondFishLayout, color: Color, away: Float, time: Float) {
    val strength = fadeInAndOut(time)
    repeat(ECHOES) { index ->
        val distance = (index + 1) * 13f * strength * away
        translate(distance, 0f) { silhouette(layout, color.copy(alpha = strength * (0.34f - index * 0.09f))) }
    }
}

private fun DrawScope.speedLines(time: Float) {
    val strength = fadeInAndOut(time)
    listOf(18f, 34f, 50f, 64f).forEachIndexed { index, y ->
        val start = 96f + (index % 2) * 12f
        drawLine(
            color = EggColors.White.copy(alpha = strength * 0.8f),
            start = Offset(start, y),
            end = Offset(start + 34f * strength, y),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

/** A clock face around the fish that runs up to its last second. */
private fun DrawScope.clock(time: Float) {
    val strength = (fadeInAndOut(time) * 1.6f).coerceAtMost(1f)
    val face = 47f
    drawCircle(EggColors.Cream.copy(alpha = strength * 0.35f), radius = face, center = Middle)
    drawCircle(EggColors.GoldLight.copy(alpha = strength), radius = face, center = Middle, style = Stroke(width = 2.6f))
    repeat(12) { hour ->
        rotate(hour * 30f, pivot = Middle) {
            drawLine(
                color = EggColors.GoldLight.copy(alpha = strength),
                start = Offset(Middle.x, Middle.y - face + 3f),
                end = Offset(Middle.x, Middle.y - face + 8f),
                strokeWidth = if (hour == 0) 3f else 1.6f,
            )
        }
    }
    // The hand ticks from second to second and stops just before the hour
    val ticks = (time * CLOCK_TICKS).toInt().coerceAtMost(CLOCK_TICKS - 1)
    rotate((ticks - CLOCK_TICKS) * 6f, pivot = Middle) {
        drawLine(
            color = EggColors.Red.copy(alpha = strength),
            start = Middle,
            end = Offset(Middle.x, Middle.y - face + 5f),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.jet(layout: PondFishLayout, time: Float) {
    val strength = fadeInAndOut(time)
    val flicker = 1f + 0.2f * sin(time * 40f * PI.toFloat())
    val tail = layout.geometry.place(layout.art.tailRoot)
    listOf(-9f, 9f).forEach { side ->
        translate(tail.x + 4f, tail.y + side) {
            scale(strength * flicker, strength, pivot = Offset.Zero) {
                drawPath(JetFlame, EggColors.Orange)
                scale(0.6f, 0.55f, pivot = Offset.Zero) { drawPath(JetFlame, EggColors.GoldLight) }
            }
        }
    }
}

/** Eyes that open one after another in the dark around the fish. */
private fun DrawScope.eyes(time: Float) {
    drawOval(LoomShade.copy(alpha = 0.55f * fadeInAndOut(time)), topLeft = Offset(-14f, -20f), size = Size(148f, 116f))
    EyeSpots.forEachIndexed { index, (x, y, size) ->
        val age = ageOf(time, start = index * 0.05f, length = 0.65f) ?: return@forEachIndexed
        translate(x, y) {
            scale(size, size * fadeInAndOut(age), pivot = Offset.Zero) {
                drawPath(EyeOpening, EggColors.GoldLight)
                drawCircle(EggColors.Red, radius = 3.6f, center = Offset.Zero)
                drawOval(EggColors.Black, topLeft = Offset(-1.1f, -3.4f), size = Size(2.2f, 6.8f))
            }
        }
    }
}

/** The lines a manga panel draws towards what matters. */
private fun DrawScope.focusLines(time: Float) {
    val strength = (fadeInAndOut(time) * 1.5f).coerceAtMost(1f)
    // The lines are drawn anew a few times, as they would be from frame to frame
    val frame = (time * 8f).toInt()
    repeat(FOCUS_LINES) { index ->
        val nudge = ((index * 7 + frame * 5) % 11) / 11f
        rotate(index * 360f / FOCUS_LINES + nudge * 5f, pivot = Middle) {
            val inner = 50f + 12f * nudge
            translate(Middle.x + inner, Middle.y) {
                scale((86f - inner) / 36f, 1f, pivot = Offset.Zero) {
                    drawPath(FocusLine, EggColors.White.copy(alpha = strength * 0.9f))
                }
            }
        }
    }
}

private fun DrawScope.spiral(time: Float) {
    val strength = fadeInAndOut(time)
    rotate(-300f * time, pivot = Middle) {
        translate(Middle.x, Middle.y) {
            scale(0.5f + 0.7f * smooth(time), pivot = Offset.Zero) {
                drawPath(
                    path = SpiralLine,
                    color = EggColors.Cream.copy(alpha = strength),
                    style = Stroke(width = 4f, cap = StrokeCap.Round),
                )
            }
        }
    }
}

private fun DrawScope.transmute(time: Float) {
    val glow = TransmuteBlue.copy(alpha = fadeInAndOut(time))
    val line = Stroke(width = 1.8f)
    drawCircle(glow.copy(alpha = glow.alpha * 0.2f), radius = 48f, center = Middle)
    drawCircle(glow, radius = 48f, center = Middle, style = line)
    drawCircle(glow, radius = 42f, center = Middle, style = Stroke(width = 1f))
    listOf(1f, -1f).forEach { way ->
        rotate(way * 90f * time + 45f, pivot = Middle) {
            drawRect(glow, topLeft = Middle - Offset(29.7f, 29.7f), size = Size(59.4f, 59.4f), style = line)
        }
    }
    repeat(4) { index ->
        rotate(index * 90f + 90f * time, pivot = Middle) {
            drawCircle(glow, radius = 5f, center = Offset(Middle.x, Middle.y - 48f))
        }
    }
}

private fun DrawScope.steam(time: Float) {
    repeat(9) { index ->
        val age = ageOf(time, start = (index % 3) * 0.1f, length = 0.7f) ?: return@repeat
        val angle = index * 2f * PI.toFloat() / 9f
        val reach = 24f + 38f * easeOut(age)
        val at = Middle + Offset(cos(angle) * reach * 1.2f, sin(angle) * reach * 0.9f)
        drawCircle(EggColors.White.copy(alpha = 0.75f * (1f - age)), radius = 9f + 11f * age, center = at)
    }
}

private fun DrawScope.fanfare(layout: PondFishLayout, time: Float) {
    val head = layout.geometry.place(layout.art.headTop)
    // The mouth of the bugle, which sits in front of and above the head
    val bell = head + Offset(-28f, -15f) * layout.geometry.fit
    FanfareColors.forEachIndexed { ring, color ->
        val age = ageOf(time, start = ring * 0.125f, length = 0.625f) ?: return@forEachIndexed
        val radius = 6f + 28f * age
        drawArc(
            color = color.copy(alpha = 1f - age),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = bell - Offset(radius, radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = 3f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.sparks(at: Offset, time: Float, bursts: Int) {
    repeat(bursts) { index ->
        val age = ageOf(time, start = index.toFloat() / bursts, length = 1f / bursts) ?: return@repeat
        drawCircle(EggColors.GoldLight.copy(alpha = (1f - age) * 0.8f), radius = 7f * (1f - age), center = at)
        repeat(SPARKS) { spark ->
            val angle = (spark + index * 0.5f) * 2f * PI.toFloat() / SPARKS
            val way = Offset(cos(angle), sin(angle))
            drawLine(
                color = (if (spark % 2 == 0) EggColors.Orange else EggColors.GoldLight).copy(alpha = 1f - age),
                start = at + way * (5f + 14f * age),
                end = at + way * (10f + 18f * age),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.impact(at: Offset, age: Float, reach: Float) {
    val growth = 0.45f + 0.55f * easeOut(age)
    burst(at, reach * growth, EggColors.Orange.copy(alpha = 1f - age))
    burst(at, reach * growth * 0.68f, EggColors.GoldLight.copy(alpha = 1f - age))
    burst(at, reach * growth * 0.34f, EggColors.White.copy(alpha = 1f - age))
}

private fun DrawScope.shine(layout: PondFishLayout, time: Float) {
    val geometry = layout.geometry
    val spots = listOf(geometry.place(layout.art.headTop), Offset(66f, 34f), geometry.place(layout.art.tailRoot))
    spots.forEachIndexed { index, spot ->
        val age = ageOf(time, start = index * 0.22f, length = 0.5f) ?: return@forEachIndexed
        translate(spot.x, spot.y) {
            rotate(45f * age, pivot = Offset.Zero) {
                scale((2.6f - index * 0.4f) * fadeInAndOut(age), pivot = Offset.Zero) {
                    drawPath(Glint, EggColors.White)
                }
            }
        }
    }
}

/** Pages that come loose and blow away. */
private fun DrawScope.pages(time: Float) {
    repeat(7) { index ->
        val age = ageOf(time, start = index * 0.06f, length = 0.6f) ?: return@repeat
        val angle = -0.35f * PI.toFloat() * (0.4f + index * 0.33f)
        val at = Offset(46f, 22f) + Offset(cos(angle), sin(angle)) * (62f * easeOut(age))
        rotate(index * 50f + 200f * age, pivot = at) {
            drawRect(EggColors.Cream.copy(alpha = 1f - age), topLeft = at - Offset(5f, 6.5f), size = Size(10f, 13f))
            listOf(-3f, 0f, 3f).forEach { line ->
                drawLine(
                    color = EggColors.Brown.copy(alpha = 1f - age),
                    start = at + Offset(-3f, line),
                    end = at + Offset(3f, line),
                    strokeWidth = 0.9f,
                )
            }
        }
    }
}

/** One stroke of a brush from corner to corner. */
private fun DrawScope.slash(time: Float) {
    listOf(0.05f to 1f, 0.42f to -1f).forEach { (start, way) ->
        val age = ageOf(time, start, length = 0.55f) ?: return@forEach
        val drawn = (age / 0.35f).coerceAtMost(1f)
        scale(1f, way, pivot = Middle) {
            translate(-8f, 78f) {
                scale(drawn, pivot = Offset.Zero) {
                    drawPath(BrushStroke, EggColors.Ink.copy(alpha = 1f - age))
                    translate(1.5f, -3f) {
                        scale(0.97f, 0.96f, pivot = Offset.Zero) {
                            drawPath(BrushStroke, EggColors.White.copy(alpha = 1f - age))
                        }
                    }
                }
            }
        }
    }
}

/** A viewfinder with the light on, and hearts coming in. */
private fun DrawScope.onAir(time: Float) {
    val strength = (fadeInAndOut(time) * 2f).coerceAtMost(1f)
    drawPath(
        path = ViewfinderCorners,
        color = EggColors.White.copy(alpha = strength),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round),
    )
    if ((time * 6f).toInt() % 2 == 0) {
        drawCircle(EggColors.Red.copy(alpha = strength), radius = 4.5f, center = Offset(8f, -8f))
    }
    repeat(5) { index ->
        val age = ageOf(time, start = index * 0.1f, length = 0.55f) ?: return@repeat
        translate(104f + sin(age * 6f + index) * 7f, 70f - 74f * age) {
            scale(1.4f, pivot = Offset.Zero) { drawPath(HeartShape, EggColors.HotPink.copy(alpha = 1f - age)) }
        }
    }
}

private fun DrawScope.pictureFrame(time: Float) {
    val strength = (fadeInAndOut(time) * 1.8f).coerceAtMost(1f)
    scale(1.25f - 0.25f * smooth((time * 3f).coerceAtMost(1f)), pivot = Middle) {
        fun border(inset: Float, width: Float, color: Color) = drawRect(
            color = color.copy(alpha = strength),
            topLeft = Offset(-8f + inset, -14f + inset),
            size = Size(136f - inset * 2f, 108f - inset * 2f),
            style = Stroke(width = width),
        )
        border(inset = 0f, width = 9f, color = EggColors.GoldDark)
        border(inset = -1f, width = 4f, color = EggColors.Gold)
        border(inset = 5f, width = 1.6f, color = EggColors.GoldLight)
        listOf(Offset(-8f, -14f), Offset(128f, -14f), Offset(-8f, 94f), Offset(128f, 94f)).forEach { corner ->
            drawCircle(EggColors.Gold.copy(alpha = strength), radius = 7f, center = corner)
            drawCircle(EggColors.GoldLight.copy(alpha = strength), radius = 3f, center = corner)
        }
    }
}

private fun DrawScope.bloom(time: Float) {
    FlowerSpots.forEachIndexed { index, spot ->
        val age = ageOf(time, start = index * 0.06f, length = 0.64f) ?: return@forEachIndexed
        val opened = (age * 2.5f).coerceAtMost(1f)
        val alpha = ((1f - age) * 2.5f).coerceAtMost(1f)
        translate(spot.x, spot.y) {
            scale((1.1f + (index % 3) * 0.3f) * easeOut(opened), pivot = Offset.Zero) {
                repeat(5) { petal ->
                    rotate(petal * 72f + index * 20f, pivot = Offset.Zero) {
                        drawOval(
                            color = FlowerColors[index % FlowerColors.size].copy(alpha = alpha),
                            topLeft = Offset(-2.4f, -7f),
                            size = Size(4.8f, 6.6f),
                        )
                    }
                }
                drawCircle(EggColors.Gold.copy(alpha = alpha), radius = 2.2f, center = Offset.Zero)
            }
        }
    }
}

/** Paint thrown at the fish. */
private fun DrawScope.splat(time: Float) {
    SplatSpots.forEachIndexed { index, (spot, color) ->
        val age = ageOf(time, start = index * 0.09f, length = 0.6f) ?: return@forEachIndexed
        translate(spot.x, spot.y) {
            rotate(index * 70f, pivot = Offset.Zero) {
                scale((1.2f - index * 0.08f) * easeOut((age * 4f).coerceAtMost(1f)), pivot = Offset.Zero) {
                    drawPath(SplatShape, color.copy(alpha = ((1f - age) * 2f).coerceAtMost(0.92f)))
                }
            }
        }
    }
}

/** A red and a blue light that meet in front of the fish and turn purple. */
private fun DrawScope.hollow(snout: Offset, time: Float) {
    val meet = snout + Offset(-16f, 0f)
    val apart = 34f * (1f - smooth((time / 0.5f).coerceAtMost(1f)))
    if (time < 0.5f) {
        val strength = (time * 5f).coerceAtMost(1f)
        glowingBall(meet + Offset(0f, -apart), EggColors.Red, radius = 7f, strength = strength)
        glowingBall(meet + Offset(0f, apart), EggColors.Sky, radius = 7f, strength = strength)
    } else {
        val age = (time - 0.5f) / 0.5f
        glowingBall(meet, HollowPurple, radius = 9f + 15f * easeOut(age), strength = 1f - age * age)
    }
}

private fun DrawScope.glowingBall(at: Offset, color: Color, radius: Float, strength: Float) {
    drawCircle(color.copy(alpha = 0.35f * strength), radius = radius * 1.7f, center = at)
    drawCircle(color.copy(alpha = strength), radius = radius, center = at)
    drawCircle(EggColors.White.copy(alpha = strength), radius = radius * 0.45f, center = at)
}

/** A shot that charges at the snout and goes off in one long beam. */
private fun DrawScope.rail(snout: Offset, time: Float) {
    val muzzle = snout + Offset(-4f, 0f)
    if (time < RAIL_FIRES) {
        val charge = time / RAIL_FIRES
        glowingBall(muzzle, EggColors.Glass, radius = 6f * charge, strength = charge)
        return
    }
    val age = ageOf(time, start = RAIL_FIRES, length = 0.5f) ?: return
    val beam = listOf(13f to EggColors.Sky.copy(alpha = 0.4f), 7f to EggColors.Glass, 3f to EggColors.White)
    beam.forEach { (width, color) ->
        drawLine(
            color = color.copy(alpha = color.alpha * (1f - age)),
            start = muzzle,
            end = muzzle - Offset(130f, 0f),
            strokeWidth = width * (1f - 0.6f * age),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.droplets(snout: Offset, time: Float) {
    val age = ageOf(time, start = 0.46f, length = 0.5f) ?: return
    repeat(9) { index ->
        val angle = PI.toFloat() + (index - 4) * 0.17f
        val reach = (16f + (index * 5 % 4) * 8f) * (0.4f + easeOut(age))
        drawCircle(
            color = EggColors.Glass.copy(alpha = 1f - age),
            radius = 2.6f - (index % 3) * 0.5f,
            center = snout + Offset(cos(angle), sin(angle)) * reach + Offset(-10f, 10f * age * age),
        )
    }
}

/** Dust that rolls out to both sides from where the fish lands. */
private fun DrawScope.dust(time: Float) {
    val age = ageOf(time, start = 0.5f, length = 0.5f) ?: return
    repeat(8) { index ->
        val side = if (index % 2 == 0) -1f else 1f
        val place = index / 2
        val reach = 18f + place * 9f + (16f + place * 7f) * easeOut(age)
        drawCircle(
            color = (if (place % 2 == 0) EggColors.Cream else EggColors.CreamDark).copy(alpha = 0.85f * (1f - age)),
            radius = (9f - place) * (0.6f + 0.6f * age),
            center = Offset(Middle.x + side * reach, 78f - (place % 2) * 5f - 6f * age),
        )
    }
}

/** Three rows of pale fish that swim along with it. */
private fun DrawScope.souls(layout: PondFishLayout, time: Float) {
    repeat(SOUL_ROWS * SOULS_IN_ROW) { index ->
        val row = index / SOULS_IN_ROW
        val place = index % SOULS_IN_ROW
        val age = ageOf(time, start = place * 0.05f + row * 0.03f, length = 0.8f) ?: return@repeat
        // The middle row is set back, so the rows don't line up
        val x = -22f + place * 46f + (row % 2) * 14f - 14f * age
        translate(x, -22f + row * 56f - 8f * age) {
            scale(0.36f, pivot = Offset.Zero) {
                silhouette(layout, EggColors.Glass.copy(alpha = 0.7f * fadeInAndOut(age)))
            }
        }
    }
}

private fun DrawScope.lightning(time: Float) {
    val strength = (fadeInAndOut(time) * 1.5f).coerceAtMost(1f)
    val flash = (time * FLASHES).toInt()
    LightningSpots.forEachIndexed { index, (x, y, angle) ->
        if ((flash + index) % 3 == 0) return@forEachIndexed
        translate(x, y) {
            rotate(angle, pivot = Offset.Zero) {
                scale(1.3f, pivot = Offset.Zero) { drawPath(LightningBolt, MutantViolet.copy(alpha = strength)) }
                scale(0.8f, pivot = Offset.Zero) { drawPath(LightningBolt, EggColors.White.copy(alpha = strength)) }
            }
        }
    }
}

/** The dark thing the fish turns into, with its eye glowing. */
private fun DrawScope.mutation(layout: PondFishLayout, time: Float) {
    val strength = fadeInAndOut(time)
    val flicker = if ((time * FLASHES).toInt() % 4 == 1) 0.55f else 0.92f
    drawIntoCanvas { canvas ->
        canvas.saveLayer(FishBox, Paint().apply { alpha = (strength * 1.3f).coerceAtMost(1f) * flicker })
        silhouette(layout, MutantShade)
        canvas.restore()
    }
    val eye = layout.geometry.place(layout.art.eye)
    drawCircle(MutantViolet.copy(alpha = 0.5f * strength), radius = 7f, center = eye)
    drawCircle(EggColors.White.copy(alpha = strength), radius = 3.4f, center = eye)
}

/** Blobs of lava thrown up from [crater], which fall back to both sides. */
private fun DrawScope.eruption(crater: Offset, time: Float) {
    repeat(12) { index ->
        val age = ageOf(time, start = 0.1f + (index % 4) * 0.1f, length = 0.55f) ?: return@repeat
        val sideways = ((index * 7) % 12 - 5.5f) * 8f
        val upwards = 69f + (index * 5 % 4) * 18f
        val at = crater + Offset(sideways * age, 95f * age * age - upwards * age)
        val alpha = ((1f - age) * 3f).coerceAtMost(1f)
        val radius = 4.6f - (index % 3) * 0.9f
        drawCircle(EggColors.Orange.copy(alpha = alpha), radius = radius, center = at)
        drawCircle(EggColors.GoldLight.copy(alpha = alpha), radius = radius * 0.5f, center = at)
    }
}

/** A red and a blue giant that ram each other behind the fish and are thrown apart. */
private fun DrawScope.rivals(layout: PondFishLayout, time: Float) {
    val strength = (fadeInAndOut(time) * 1.6f).coerceAtMost(1f) * 0.8f
    val apart = through(time, 0f to 94f, 0.4f to 48f, 1f to 74f)
    listOf(-1f to EggColors.Red, 1f to EggColors.Sky).forEach { (side, color) ->
        drawIntoCanvas { canvas ->
            canvas.saveLayer(RivalBox, Paint().apply { alpha = strength })
            // The fish is drawn facing left, so the one on the left is turned round
            translate(side * apart, -26f) {
                scale(side * 0.85f, 0.85f, pivot = Middle) { silhouette(layout, color) }
            }
            canvas.restore()
        }
    }
    ageOf(time, start = 0.38f, length = 0.5f)?.let { age -> impact(Offset(Middle.x, 2f), age, reach = 34f) }
}

private fun DrawScope.burst(at: Offset, reach: Float, color: Color) {
    translate(at.x, at.y) { scale(reach, pivot = Offset.Zero) { drawPath(BlastShape, color) } }
}

/** How far through a part of the quirk [time] is, from 0 to 1, or null outside of it. */
private fun ageOf(time: Float, start: Float, length: Float): Float? {
    return ((time - start) / length).takeIf { it > 0f && it < 1f }
}

/** 0 at both ends of [time] and 1 in the middle. */
internal fun fadeInAndOut(time: Float): Float = sin(time.coerceIn(0f, 1f) * PI.toFloat())

private fun smooth(time: Float): Float = time * time * (3f - 2f * time)

private fun easeOut(time: Float): Float = 1f - (1f - time) * (1f - time) * (1f - time)

/** How wide or tall the fish is drawn: 1 as it swims, and -1 while it is turned round. */
private fun turnedRound(time: Float): Float = when {
    time < TURN_SHARE -> cos(time / TURN_SHARE * PI.toFloat())
    time > 1f - TURN_SHARE -> cos((1f - time) / TURN_SHARE * PI.toFloat())
    else -> -1f
}

/** The value at [time] on the way through [stops], each a time and its value. */
private fun through(time: Float, vararg stops: Pair<Float, Float>): Float {
    val next = stops.indexOfFirst { (at, _) -> at >= time }
    if (next <= 0) return if (next == 0) stops.first().second else stops.last().second
    val (fromTime, from) = stops[next - 1]
    val (toTime, to) = stops[next]
    return from + (to - from) * smooth((time - fromTime) / (toTime - fromTime))
}

private const val TURN_SHARE = 0.18f
private const val RAIL_FIRES = 0.4f
private const val ECHOES = 3
private const val CLOCK_TICKS = 8
private const val FOCUS_LINES = 30
private const val SPARKS = 8
private const val SOUL_ROWS = 3
private const val SOULS_IN_ROW = 4
private const val FLASHES = 14
private const val BLAST_POINTS = 11

private val Middle = Offset(POND_FISH_WIDTH / 2f, POND_FISH_HEIGHT / 2f)
private val FishBox = Rect(0f, 0f, POND_FISH_WIDTH, POND_FISH_HEIGHT)
private val RivalBox = Rect(-120f, -40f, 240f, 80f)

/** A jagged ring of points, one unit in reach. */
private val BlastShape by lazy {
    Path().apply {
        repeat(BLAST_POINTS * 2) { index ->
            val angle = index * PI.toFloat() / BLAST_POINTS
            val reach = if (index % 2 == 0) 1f else 0.66f
            if (index == 0) moveTo(reach, 0f) else lineTo(cos(angle) * reach, sin(angle) * reach)
        }
        close()
    }
}
private val SpiralLine by lazy {
    Path().apply {
        repeat(90) { step ->
            val angle = step * 0.2f
            val reach = step * 0.62f
            val x = cos(angle) * reach
            val y = sin(angle) * reach
            if (step == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
}
private val JetFlame by lazy { parsePath("M0,-6 C10,-8 22,-5 34,0 C22,5 10,8 0,6 Z") }
private val EyeOpening by lazy { parsePath("M-9,0 C-5,-7 5,-7 9,0 C5,7 -5,7 -9,0 Z") }
private val FocusLine by lazy { parsePath("M0,0 L36,-1.5 L36,1.5 Z") }
private val Glint by lazy { parsePath("M0,-8 Q0.8,-0.8 8,0 Q0.8,0.8 0,8 Q-0.8,0.8 -8,0 Q-0.8,-0.8 0,-8 Z") }
private val HeartShape by lazy { parsePath("M0,4 C-6.4,-0.8 -2.4,-5.6 0,-1.6 C2.4,-5.6 6.4,-0.8 0,4 Z") }
private val BrushStroke by lazy {
    parsePath("M0,0 C30,-10 84,-46 140,-86 C104,-44 58,-6 14,6 C8,7 2,5 0,0 Z")
}
private val ViewfinderCorners by lazy {
    parsePath(
        "M-4,4 L-4,-16 L16,-16 M104,-16 L124,-16 L124,4 " +
            "M124,76 L124,96 L104,96 M16,96 L-4,96 L-4,76",
    )
}
private val SplatShape by lazy {
    parsePath(
        "M-10,-4 C-14,-12 -4,-16 0,-10 C2,-20 12,-18 9,-8 C18,-10 20,0 11,2 C18,8 10,16 4,9 " +
            "C2,18 -8,18 -6,8 C-16,12 -20,0 -10,-4 Z",
    )
}
private val LightningBolt by lazy { parsePath("M0,0 L10,-9 L9,-16 L22,-26 L15,-13 L17,-6 Z") }
private val LightningSpots = listOf(
    Triple(24f, 16f, -70f),
    Triple(70f, 8f, -20f),
    Triple(104f, 30f, 30f),
    Triple(88f, 66f, 100f),
    Triple(40f, 68f, 165f),
)
private val EyeSpots = listOf(
    Triple(6f, -8f, 1f),
    Triple(44f, -14f, 0.75f),
    Triple(86f, -9f, 1.15f),
    Triple(124f, 14f, 0.8f),
    Triple(122f, 60f, 1f),
    Triple(80f, 84f, 0.8f),
    Triple(32f, 82f, 1.1f),
    Triple(-4f, 62f, 0.7f),
)
private val FlowerSpots = listOf(
    Offset(38f, 24f),
    Offset(62f, 17f),
    Offset(52f, 40f),
    Offset(82f, 30f),
    Offset(70f, 52f),
    Offset(92f, 44f),
    Offset(40f, 54f),
)
private val FlowerColors = listOf(EggColors.Pink, EggColors.White, Color(0xFF9FB8FF))
private val SplatSpots = listOf(
    Offset(30f, 24f) to Color(0xFF39D98A),
    Offset(86f, 20f) to EggColors.HotPink,
    Offset(60f, 54f) to Color(0xFFFFD23F),
    Offset(104f, 52f) to EggColors.Sky,
    Offset(14f, 58f) to Color(0xFFB07CFF),
)
private val BlastLayers = listOf(
    76f to Color(0xFFE2512B),
    58f to Color(0xFFFF9A2E),
    38f to Color(0xFFFFE9A8),
)
private val FanfareColors = listOf(EggColors.Gold, EggColors.Orange, Color(0xFFB07CFF))
private val MutantShade = Color(0xFF1C1030)
private val MutantViolet = Color(0xFFB07CFF)
private val LoomShade = Color(0xFF0B0914)
private val PulseBlue = Color(0xFF7FB6FF)
private val TransmuteBlue = Color(0xFF8FE3FF)
private val HollowPurple = Color(0xFF9B4DFF)
