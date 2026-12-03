package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.AnimeDisplayMode
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.Badge
import tachiyomi.presentation.core.components.BadgeGroup
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.time.Clock

/** One anime in a grid display mode; [AnimeDisplayMode.List] has its own layout in [AnimeListItem]. */
@Composable
internal fun AnimeGridItem(
    entry: AnilistAnimeEntry,
    displayMode: AnimeDisplayMode,
    onClick: () -> Unit,
) {
    val showTitleOnCover = displayMode == AnimeDisplayMode.CompactGrid
    Column {
        AnimeCover(entry = entry, showTitleOnCover = showTitleOnCover, onClick = onClick)
        if (displayMode == AnimeDisplayMode.ComfortableGrid) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(4.dp),
            )
        }
    }
}

@Composable
private fun AnimeCover(
    entry: AnilistAnimeEntry,
    showTitleOnCover: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
    ) {
        MangaCover.Book(
            data = entry.coverUrl,
            contentDescription = entry.title,
            modifier = Modifier.fillMaxWidth(),
        )
        entry.nextEpisode?.let { nextEpisode ->
            BadgeGroup(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp),
            ) {
                Badge(text = nextEpisodeBadgeText(nextEpisode))
            }
        }
        if (showTitleOnCover) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.33f)
                    .background(Brush.verticalGradient(0f to Color.Transparent, 1f to Color(0xAA000000))),
            )
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
internal fun AnimeListItem(
    entry: AnilistAnimeEntry,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        MangaCover.Book(
            data = entry.coverUrl,
            contentDescription = entry.title,
            modifier = Modifier
                .padding(end = 12.dp)
                .width(48.dp),
        )
        Column {
            Text(text = entry.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = progressText(entry),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            entry.nextEpisode?.let { nextEpisode ->
                Text(
                    text = nextEpisodeText(nextEpisode),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
internal fun progressText(entry: AnilistAnimeEntry): String {
    return if (entry.episodes != null) {
        stringResource(MR.strings.anime_watchlist_progress, entry.progress, entry.episodes)
    } else {
        stringResource(MR.strings.anime_watchlist_progress_unknown, entry.progress)
    }
}

@Composable
internal fun nextEpisodeText(nextEpisode: AnilistAnimeEntry.NextEpisode): String {
    val untilAiring = nextEpisode.airsAt - Clock.System.now()
    if (!untilAiring.isPositive()) {
        return stringResource(MR.strings.anime_watchlist_airing_now, nextEpisode.number)
    }
    return untilAiring.toComponents { days, hours, minutes, _, _ ->
        when {
            days > 0 -> stringResource(MR.strings.anime_watchlist_airs_in_days, nextEpisode.number, days, hours)
            hours > 0 -> stringResource(MR.strings.anime_watchlist_airs_in_hours, nextEpisode.number, hours, minutes)
            else -> stringResource(MR.strings.anime_watchlist_airs_in_minutes, nextEpisode.number, minutes)
        }
    }
}

@Composable
private fun nextEpisodeBadgeText(nextEpisode: AnilistAnimeEntry.NextEpisode): String {
    val untilAiring = nextEpisode.airsAt - Clock.System.now()
    if (!untilAiring.isPositive()) {
        return stringResource(MR.strings.anime_badge_now, nextEpisode.number)
    }
    return untilAiring.toComponents { days, hours, minutes, _, _ ->
        when {
            days > 0 -> stringResource(MR.strings.anime_badge_days, nextEpisode.number, days)
            hours > 0 -> stringResource(MR.strings.anime_badge_hours, nextEpisode.number, hours)
            else -> stringResource(MR.strings.anime_badge_minutes, nextEpisode.number, minutes)
        }
    }
}
