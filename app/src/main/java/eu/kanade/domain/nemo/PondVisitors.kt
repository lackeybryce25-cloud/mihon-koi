package eu.kanade.domain.nemo

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Something that passes through the pond now and then. [cycleMillis] is how long a visit and the wait for the next one
 * take together, and [crossingShare] is how much of that the visitor spends crossing.
 */
enum class PondVisitor(val cycleMillis: Int, val crossingShare: Float) {
    TURTLE(cycleMillis = 90_000, crossingShare = 0.45f),
    JELLYFISH(cycleMillis = 70_000, crossingShare = 0.5f),
    GOLDEN_KOI(cycleMillis = 45_000, crossingShare = 0.4f),
}

/** The day of [month] the golden koi comes on, from 1 to 28 so every month has it. It is fixed for the month. */
fun goldenKoiDay(year: Int, month: Int): Int {
    val mixed = (year * MONTHS_IN_YEAR + month) * MIX
    return Math.floorMod(mixed xor (mixed ushr 16), LAST_GOLDEN_DAY) + 1
}

/**
 * The one visitor for [today] at [hour], or none. The golden koi has its day, the jellyfish come at night and the
 * turtle on weekends, in that order, so there is never more than one.
 */
fun visitorFor(today: LocalDate, hour: Int): PondVisitor? = when {
    today.dayOfMonth == goldenKoiDay(today.year, today.monthValue) -> PondVisitor.GOLDEN_KOI
    hour >= NIGHT_FROM || hour < NIGHT_UNTIL -> PondVisitor.JELLYFISH
    today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY -> PondVisitor.TURTLE
    else -> null
}

/**
 * How far across the pond the visitor is at [phase] of its cycle, from 0 to 1, as a number that is below 0 or above 1
 * while it is still out of sight at a side. It is null while the visitor is away.
 */
fun PondVisitor.positionAt(phase: Float): Float? {
    val crossing = phase.coerceIn(0f, 1f) / crossingShare
    if (crossing >= 1f) return null

    return -OFFSCREEN + crossing * (1f + 2f * OFFSCREEN)
}

private const val NIGHT_FROM = 22
private const val NIGHT_UNTIL = 5
private const val MONTHS_IN_YEAR = 12
private const val LAST_GOLDEN_DAY = 28
private const val MIX = -1_640_531_535
private const val OFFSCREEN = 0.12f
