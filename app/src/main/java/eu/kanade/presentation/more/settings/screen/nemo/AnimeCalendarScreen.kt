package eu.kanade.presentation.more.settings.screen.nemo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.AiringDay
import eu.kanade.domain.nemo.AiringShow
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.manga.components.MangaCover
import kotlinx.datetime.toJavaLocalDate
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import java.text.DateFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Date

/** The coming week of the shows being watched, one day after the other, each with when its next episode airs. */
@Composable
fun AnimeCalendarScreen(
    days: List<AiringDay>,
    onOpen: (libraryId: Long) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val timeFormat = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
    val dayFormat = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL) }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.anime_calendar),
                navigateUp = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            days.forEach { day ->
                item(key = day.date.toString()) {
                    Text(
                        text = dayFormat.format(day.date.toJavaLocalDate()),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
                if (day.shows.isEmpty()) {
                    item(key = "${day.date}-empty") {
                        Text(
                            text = stringResource(MR.strings.anime_calendar_nothing),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
                items(day.shows, key = { "${day.date}-${it.entry.libraryId}" }) { show ->
                    val time = timeFormat.format(Date(show.airsAt.toEpochMilliseconds()))
                    ShowRow(show = show, time = time, onOpen = onOpen)
                }
            }
        }
    }
}

@Composable
private fun ShowRow(show: AiringShow, time: String, onOpen: (Long) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(show.entry.libraryId) }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MangaCover.Book(data = show.entry.coverUrl, modifier = Modifier.width(44.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = show.entry.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
            Text(
                text = stringResource(MR.strings.anime_calendar_episode, show.episode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(text = time, style = MaterialTheme.typography.labelLarge)
    }
}
