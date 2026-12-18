package eu.kanade.domain.nemo

import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import java.time.LocalDate

class PondVisitorsTest {

    /** A day of the month that is never the golden koi's, so the other rules can be seen alone. */
    private fun ordinaryDay(year: Int, month: Int, weekend: Boolean): LocalDate {
        val koiDay = goldenKoiDay(year, month)
        return (1..28).map { LocalDate.of(year, month, it) }
            .first { it.dayOfMonth != koiDay && (it.dayOfWeek.value >= 6) == weekend }
    }

    @Test
    fun `the golden koi day is a valid day in every month`() {
        (2020..2035).forEach { year ->
            (1..12).forEach { month -> (goldenKoiDay(year, month) in 1..28) shouldBe true }
        }
    }

    @Test
    fun `the golden koi day is the same every time and is not the same day every month`() {
        goldenKoiDay(2026, 12) shouldBe goldenKoiDay(2026, 12)
        ((1..12).map { goldenKoiDay(2026, it) }.distinct().size > 6) shouldBe true
    }

    @Test
    fun `the golden koi comes on its day at any hour`() {
        val day = LocalDate.of(2026, 12, goldenKoiDay(2026, 12))

        listOf(0, 4, 9, 14, 21, 23).forEach { hour -> visitorFor(day, hour) shouldBe PondVisitor.GOLDEN_KOI }
    }

    @Test
    fun `the jellyfish come from ten at night until five in the morning`() {
        val day = ordinaryDay(2026, 3, weekend = false)

        visitorFor(day, 21) shouldBe null
        visitorFor(day, 22) shouldBe PondVisitor.JELLYFISH
        visitorFor(day, 23) shouldBe PondVisitor.JELLYFISH
        visitorFor(day, 0) shouldBe PondVisitor.JELLYFISH
        visitorFor(day, 4) shouldBe PondVisitor.JELLYFISH
        visitorFor(day, 5) shouldBe null
    }

    @Test
    fun `the turtle comes on weekend days and not on weekdays`() {
        val saturday = ordinaryDay(2026, 3, weekend = true)
        val weekday = ordinaryDay(2026, 3, weekend = false)

        visitorFor(saturday, 14) shouldBe PondVisitor.TURTLE
        visitorFor(weekday, 14) shouldBe null
    }

    @Test
    fun `an ordinary weekday afternoon has no visitor`() {
        val weekday = ordinaryDay(2026, 5, weekend = false)

        visitorFor(weekday, 15) shouldBe null
    }

    @Test
    fun `the jellyfish win over the turtle at night so only one visitor comes`() {
        visitorFor(ordinaryDay(2026, 3, weekend = true), 23) shouldBe PondVisitor.JELLYFISH
    }

    @Test
    fun `a visitor starts out of sight on the left and leaves on the right`() {
        PondVisitor.entries.forEach { visitor ->
            val start = visitor.positionAt(0f)!!
            val end = visitor.positionAt(visitor.crossingShare - 0.0001f)!!

            (start < 0f) shouldBe true
            (end > 1f) shouldBe true
        }
    }

    @Test
    fun `a visitor moves steadily across and then is away until the next visit`() {
        val visitor = PondVisitor.TURTLE
        val quarter = visitor.positionAt(visitor.crossingShare * 0.25f)!!
        val half = visitor.positionAt(visitor.crossingShare * 0.5f)!!

        half shouldBe (0.5f plusOrMinus 0.0001f)
        (quarter < half) shouldBe true
        visitor.positionAt(visitor.crossingShare) shouldBe null
        visitor.positionAt(0.99f) shouldBe null
    }
}
