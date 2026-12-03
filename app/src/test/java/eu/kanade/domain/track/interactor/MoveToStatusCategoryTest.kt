package eu.kanade.domain.track.interactor

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class MoveToStatusCategoryTest {

    private val statusCategories = setOf(1L, 2L, 3L)

    @Test
    fun `swaps the old status category for the new one`() {
        MoveToStatusCategory.categoriesWithStatus(listOf(1L), statusCategories, target = 3L) shouldBe listOf(3L)
    }

    @Test
    fun `keeps the user's own categories`() {
        MoveToStatusCategory.categoriesWithStatus(listOf(10L, 1L, 11L), statusCategories, target = 2L) shouldBe
            listOf(10L, 11L, 2L)
    }

    @Test
    fun `adds the status category to a title that had none`() {
        MoveToStatusCategory.categoriesWithStatus(emptyList(), statusCategories, target = 1L) shouldBe listOf(1L)
    }

    @Test
    fun `drops the default category marker`() {
        MoveToStatusCategory.categoriesWithStatus(listOf(0L), statusCategories, target = 1L) shouldBe listOf(1L)
    }
}
