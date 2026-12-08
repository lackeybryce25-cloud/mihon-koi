package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class PondPelletsTest {

    @Test
    fun `pays one pellet for each chapter read today`() {
        claimPellets(readToday = 3, claimedToday = 0, balance = 2, cap = 10) shouldBe PelletClaim(5, 3)
    }

    @Test
    fun `pays nothing again for chapters already paid`() {
        claimPellets(readToday = 3, claimedToday = 3, balance = 5, cap = 10) shouldBe PelletClaim(5, 3)
    }

    @Test
    fun `pays only the chapters read since the last claim`() {
        claimPellets(readToday = 5, claimedToday = 3, balance = 1, cap = 10) shouldBe PelletClaim(3, 5)
    }

    @Test
    fun `stops at the cap and still counts the chapters as paid`() {
        claimPellets(readToday = 20, claimedToday = 0, balance = 4, cap = 10) shouldBe PelletClaim(10, 20)
    }

    @Test
    fun `clearing the history takes nothing away`() {
        claimPellets(readToday = 0, claimedToday = 4, balance = 6, cap = 10) shouldBe PelletClaim(6, 4)
    }

    @Test
    fun `a new day starts from nothing claimed`() {
        claimPellets(readToday = 2, claimedToday = 0, balance = 0, cap = 10) shouldBe PelletClaim(2, 2)
    }

    @Test
    fun `never goes below zero and never trims a bank that is already over the cap`() {
        claimPellets(readToday = 0, claimedToday = 0, balance = 0, cap = 10) shouldBe PelletClaim(0, 0)
        claimPellets(readToday = 1, claimedToday = 0, balance = 12, cap = 10) shouldBe PelletClaim(12, 1)
    }
}
