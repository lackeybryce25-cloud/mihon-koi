package eu.kanade.tachiyomi.glance

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import eu.kanade.domain.nemo.AIRING_SOON_LIMIT
import eu.kanade.domain.nemo.decodeAiringSoon
import eu.kanade.domain.nemo.encode
import eu.kanade.domain.nemo.offlineCandidates
import eu.kanade.domain.nemo.toAiringSoon
import eu.kanade.domain.nemo.upcoming
import eu.kanade.presentation.more.stats.data.ReadingActivity
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import eu.kanade.tachiyomi.ui.main.MainActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.app.di.appGraph
import tachiyomi.core.common.Constants
import tachiyomi.core.common.i18n.pluralStringResource
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.i18n.MR
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Clock

/** Shows what airs soon, what to keep reading and the reading streak on the home screen. */
class KoiWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val graph = context.appGraph
        val now = Clock.System.now()
        val zone = TimeZone.currentSystemDefault()

        val airing = if (graph.nemoPreferences.showAnime.get()) {
            decodeAiringSoon(graph.json, graph.nemoPreferences.airingSoon.get()).upcoming(now)
        } else {
            emptyList()
        }
        val reading = graph.getLibraryManga.await().offlineCandidates(READING_ROWS)
        val streak = ReadingActivity.from(
            history = graph.getHistory.subscribe("").first(),
            today = now.toLocalDateTime(zone).date,
            zone = zone,
        ).currentStreak

        val airsFormat = DateTimeFormatter.ofPattern("EEE HH:mm").withZone(ZoneId.systemDefault())
        val labels = Labels(
            airing = context.stringResource(MR.strings.widget_airing_soon),
            nothingAiring = context.stringResource(MR.strings.widget_nothing_airing),
            reading = context.stringResource(MR.strings.widget_continue_reading),
            nothingReading = context.stringResource(MR.strings.widget_nothing_reading),
            streak = context.pluralStringResource(MR.plurals.widget_streak, streak, streak),
        )
        val airingRows = airing.map { show ->
            val airs = airsFormat.format(Instant.ofEpochSecond(show.airsAtSeconds))
            Row(
                text = context.stringResource(MR.strings.widget_airing_row, show.title, show.episode, airs),
                open = openIntent(context, Constants.SHORTCUT_ANIME, "anime"),
            )
        }
        val readingRows = reading.map { title ->
            Row(
                text = context.pluralStringResource(
                    MR.plurals.widget_reading_row,
                    title.unreadCount.toInt(),
                    title.manga.title,
                    title.unreadCount,
                ),
                open = openIntent(context, Constants.SHORTCUT_MANGA, "manga/${title.id}", title),
            )
        }

        provideContent { WidgetContent(labels, airingRows, readingRows) }
    }

    private fun openIntent(context: Context, action: String, path: String, title: LibraryManga? = null): Intent {
        return Intent(context, MainActivity::class.java).apply {
            this.action = action
            // Rows differ only by their extras, which a pending intent ignores, so the data keeps each one apart
            data = "koi://$path".toUri()
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            title?.let { putExtra(Constants.MANGA_EXTRA, it.id) }
        }
    }

    private class Labels(
        val airing: String,
        val nothingAiring: String,
        val reading: String,
        val nothingReading: String,
        val streak: String,
    )

    private class Row(val text: String, val open: Intent)

    @Composable
    private fun WidgetContent(labels: Labels, airing: List<Row>, reading: List<Row>) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(day = Color(0xFFF2F7F2), night = Color(0xFF1B241E)))
                .cornerRadius(20.dp)
                .padding(12.dp),
        ) {
            Heading(labels.airing)
            Rows(airing, labels.nothingAiring)
            Heading(labels.reading)
            Rows(reading, labels.nothingReading)
            Heading(labels.streak)
        }
    }

    @Composable
    private fun Heading(text: String) {
        Text(
            text = text,
            modifier = GlanceModifier.padding(top = 6.dp, bottom = 2.dp),
            style = TextStyle(
                color = ColorProvider(day = Color(0xFF2E6B45), night = Color(0xFF9FD8B3)),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }

    @Composable
    private fun Rows(rows: List<Row>, empty: String) {
        val textColor = ColorProvider(day = Color(0xFF1B241E), night = Color(0xFFE4EEE6))
        if (rows.isEmpty()) {
            Text(text = empty, style = TextStyle(color = textColor, fontSize = 13.sp))
            return
        }
        rows.forEach { row ->
            Text(
                text = row.text,
                modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity(row.open)),
                style = TextStyle(color = textColor, fontSize = 13.sp),
                maxLines = 1,
            )
        }
    }

    companion object {
        private const val READING_ROWS = 3

        /** Saves what airs soonest for the widget and redraws it. A failed redraw doesn't stop the caller. */
        suspend fun refreshAiring(context: Context, entries: List<AnilistAnimeEntry>) {
            val graph = context.appGraph
            graph.nemoPreferences.airingSoon.set(entries.toAiringSoon(AIRING_SOON_LIMIT).encode(graph.json))
            try {
                KoiWidget().updateAll(context)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.WARN, e) { "Could not redraw the home screen widget" }
            }
        }
    }
}

class KoiWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KoiWidget()
}
