package eu.kanade.presentation.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import eu.kanade.domain.nemo.PondVisitor
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondVisitorTouchTest {

    private val pond = Size(width = 360f, height = 200f)

    @Test
    fun `a visitor halfway across is found in the middle of the pond`() {
        PondVisitor.entries.forEach { visitor ->
            val halfway = visitor.crossingShare / 2f

            (0..200 step 5).any { y -> visitorAt(Offset(180f, y.toFloat()), visitor, halfway, pond) } shouldBe true
            visitorAt(Offset(20f, 100f), visitor, halfway, pond) shouldBe false
        }
    }

    @Test
    fun `a visitor that is away is not found anywhere`() {
        PondVisitor.entries.forEach { visitor ->
            (0..360 step 10).none { x -> visitorAt(Offset(x.toFloat(), 100f), visitor, 0.95f, pond) } shouldBe true
        }
    }
}
