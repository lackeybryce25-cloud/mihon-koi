package eu.kanade.domain.nemo

/** The pellets in the bank and how many of today's chapters have already been paid for. */
data class PelletClaim(val balance: Int, val claimed: Int)

/**
 * Pays one pellet for each chapter read today that has not been paid yet.
 *
 * [claimedToday] is what was already paid today, so reading the same chapters again pays nothing. The bank stops at
 * [cap], and clearing the history never takes pellets away.
 */
fun claimPellets(readToday: Int, claimedToday: Int, balance: Int, cap: Int): PelletClaim {
    val unpaid = (readToday - claimedToday).coerceAtLeast(0)
    return PelletClaim(
        balance = (balance + unpaid).coerceIn(0, cap.coerceAtLeast(balance)),
        claimed = maxOf(readToday, claimedToday),
    )
}

const val POND_PELLET_CAP = 10
