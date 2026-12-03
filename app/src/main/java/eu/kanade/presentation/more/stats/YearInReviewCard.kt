package eu.kanade.presentation.more.stats

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.stats.components.StatsItem
import eu.kanade.presentation.more.stats.data.YearInReview
import eu.kanade.presentation.util.toDurationString
import eu.kanade.tachiyomi.util.storage.cacheImageDir
import eu.kanade.tachiyomi.util.storage.getUriCompat
import eu.kanade.tachiyomi.util.system.startActivityOrToast
import eu.kanade.tachiyomi.util.system.toShareIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SectionCard
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import java.io.File
import java.util.Locale
import kotlin.time.DurationUnit
import kotlin.time.toDuration

/** The year so far as a card that can also be shared as a picture of just its numbers. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LazyItemScope.YearInReviewCard(data: YearInReview) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val none = stringResource(MR.strings.none)

    val timeWatching = remember(data.minutesWatched) {
        data.minutesWatched.toLong()
            .toDuration(DurationUnit.MINUTES)
            .toDurationString(context, fallback = none)
    }
    val timeReading = remember(data.readDuration) {
        data.readDuration
            .toDuration(DurationUnit.MILLISECONDS)
            .toDurationString(context, fallback = none)
    }
    val meanScore = data.meanScore?.let { String.format(Locale.getDefault(), "%.1f", it / SCORE_DIVISOR) } ?: none

    SectionCard {
        // The surface is painted inside the recorded part, so the picture is not see-through
        Column(
            modifier = Modifier
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                }
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
                .padding(MaterialTheme.padding.medium),
        ) {
            Text(
                text = stringResource(MR.strings.year_in_review_title, data.year),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = MaterialTheme.padding.small),
            )
            Row {
                StatsItem(data.chaptersRead.toString(), stringResource(MR.strings.year_in_review_chapters))
                StatsItem(data.episodesWatched.toString(), stringResource(MR.strings.year_in_review_episodes))
            }
            Row {
                StatsItem(timeReading, stringResource(MR.strings.label_read_duration))
                StatsItem(timeWatching, stringResource(MR.strings.year_in_review_time_watched))
            }
            Row {
                StatsItem(
                    (data.animeFinished + data.mangaFinished).toString(),
                    stringResource(MR.strings.year_in_review_titles_finished),
                )
                StatsItem(
                    (data.animeStarted + data.mangaStarted).toString(),
                    stringResource(MR.strings.year_in_review_titles_started),
                )
            }
            Row {
                StatsItem(data.longestStreak.toString(), stringResource(MR.strings.label_longest_streak))
                StatsItem(meanScore, stringResource(MR.strings.year_in_review_mean_score))
            }
            if (data.topGenres.isNotEmpty()) {
                Text(
                    text = stringResource(MR.strings.year_in_review_genres),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = MaterialTheme.padding.medium),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.padding.extraSmall),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
                ) {
                    data.topGenres.forEach { genre ->
                        Text(
                            text = genre,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(MR.strings.year_in_review_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = MaterialTheme.padding.small),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = MaterialTheme.padding.small),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = {
                    scope.launch {
                        val bitmap = layer.toImageBitmap().asAndroidBitmap()
                        val file = withContext(Dispatchers.IO) { bitmap.saveAsPng(context.cacheImageDir, data.year) }
                        context.startActivityOrToast(file.getUriCompat(context).toShareIntent(context, "image/png"))
                    }
                },
            ) {
                Text(text = stringResource(MR.strings.year_in_review_share))
            }
        }
    }
}

private fun Bitmap.saveAsPng(directory: File, year: Int): File {
    directory.mkdirs()
    val file = File(directory, "year_in_review_$year.png")
    file.outputStream().use { compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    return file
}

/** AniList scores are out of 100 and shown out of 10. */
private const val SCORE_DIVISOR = 10.0
private const val PNG_QUALITY = 100
