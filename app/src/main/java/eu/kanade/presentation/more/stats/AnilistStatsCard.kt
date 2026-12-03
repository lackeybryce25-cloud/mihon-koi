package eu.kanade.presentation.more.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.stats.components.StatsItem
import eu.kanade.presentation.more.stats.data.AnilistStats
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.SectionCard
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import java.util.Locale

/** Mean score and the genres of the anime and of the manga on the user's AniList, as bars in the theme's color. */
@Composable
fun LazyItemScope.AnilistStatsCard(stats: AnilistStats) {
    SectionCard(MR.strings.anilist_stats_section) {
        MediaStats(stats.anime, stringResource(MR.strings.anilist_stats_anime))
        MediaStats(
            media = stats.manga,
            title = stringResource(MR.strings.anilist_stats_manga),
            modifier = Modifier.padding(top = MaterialTheme.padding.medium),
        )
    }
}

@Composable
private fun MediaStats(media: AnilistStats.Media, title: String, modifier: Modifier = Modifier) {
    val none = stringResource(MR.strings.none)
    val meanScore = media.meanScore?.let { String.format(Locale.getDefault(), "%.1f", it / SCORE_DIVISOR) } ?: none

    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row {
            StatsItem(media.titles.toString(), stringResource(MR.strings.anilist_stats_titles))
            StatsItem(meanScore, stringResource(MR.strings.anilist_stats_mean_score))
        }
        if (media.genres.isNotEmpty()) {
            Text(
                text = stringResource(MR.strings.anilist_stats_genres),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = MaterialTheme.padding.small),
            )
            val most = media.genres.maxOf { it.titles }
            media.genres.forEach { GenreBar(it, fraction = it.titles.toFloat() / most) }
        }
    }
}

@Composable
private fun GenreBar(genre: AnilistStats.GenreCount, fraction: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
    ) {
        Text(
            text = genre.genre,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(GENRE_LABEL_WIDTH),
            maxLines = 1,
        )
        Box(modifier = Modifier.weight(1f).height(BAR_HEIGHT)) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(BAR_HEIGHT / 2)),
            )
        }
        Text(text = genre.titles.toString(), style = MaterialTheme.typography.labelSmall)
    }
}

/** AniList scores are out of 100 and shown out of 10. */
private const val SCORE_DIVISOR = 10.0
private val GENRE_LABEL_WIDTH = 96.dp
private val BAR_HEIGHT = 10.dp
