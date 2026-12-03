package eu.kanade.domain.nemo

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import kotlin.time.Instant

class AiringSoonTest {

    private val json = Json

    @Test
    fun `reads back what was saved`() {
        val shows = listOf(AiringSoon("Show", 4, 1_000), AiringSoon("Other \"quoted\" | show", 2, 2_000))

        decodeAiringSoon(json, shows.encode(json)) shouldBe shows
    }

    @Test
    fun `gives an empty list for nothing or for a value that does not read`() {
        decodeAiringSoon(json, "") shouldBe emptyList()
        decodeAiringSoon(json, "not json") shouldBe emptyList()
    }

    @Test
    fun `leaves out what has already aired`() {
        val shows = listOf(AiringSoon("Aired", 1, 100), AiringSoon("Coming", 2, 300))

        shows.upcoming(Instant.fromEpochSeconds(200)) shouldBe listOf(AiringSoon("Coming", 2, 300))
    }
}
