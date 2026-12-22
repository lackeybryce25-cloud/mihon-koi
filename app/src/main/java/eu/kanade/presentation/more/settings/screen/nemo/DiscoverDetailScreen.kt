package eu.kanade.presentation.more.settings.screen.nemo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.CheckedSource
import eu.kanade.domain.nemo.SourceCheck
import eu.kanade.domain.nemo.SourceChecks
import eu.kanade.domain.nemo.discoverMarkerFor
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverDetail
import eu.kanade.tachiyomi.data.track.anilist.AnilistDiscoverItem
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen
import java.util.Locale

/** One entry on Discover, with what AniList says about it and the entries it recommends next to it. */
@Composable
fun DiscoverDetailScreen(
    state: DiscoverViewModel.DetailState,
    libraryIds: Set<Long>,
    hiddenIds: Set<Long>,
    onBack: () -> Unit,
    onAdd: (AnilistDiscoverItem) -> Unit,
    onOpen: (Long) -> Unit,
    sourceChecks: SourceChecks?,
    onCheckSources: () -> Unit,
    onOpenMatch: (CheckedSource) -> Unit,
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = (state as? DiscoverViewModel.DetailState.Ready)?.detail?.item?.title,
                navigateUp = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding)) {
            when (state) {
                DiscoverViewModel.DetailState.Closed,
                DiscoverViewModel.DetailState.Loading,
                -> LoadingScreen()
                is DiscoverViewModel.DetailState.Error -> EmptyScreen(
                    message = stringResource(MR.strings.discover_error, state.reason),
                )
                is DiscoverViewModel.DetailState.Ready -> DetailContent(
                    detail = state.detail,
                    libraryIds = libraryIds,
                    hiddenIds = hiddenIds,
                    onAdd = onAdd,
                    onOpen = onOpen,
                    sourceChecks = sourceChecks,
                    onCheckSources = onCheckSources,
                    onOpenMatch = onOpenMatch,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    detail: AnilistDiscoverDetail,
    libraryIds: Set<Long>,
    hiddenIds: Set<Long>,
    onAdd: (AnilistDiscoverItem) -> Unit,
    onOpen: (Long) -> Unit,
    sourceChecks: SourceChecks?,
    onCheckSources: () -> Unit,
    onOpenMatch: (CheckedSource) -> Unit,
) {
    val item = detail.item
    val marker = discoverMarkerFor(item.mediaId, libraryIds, item.onList, item.planning)
    val recommendations = detail.recommendations.filter { it.mediaId !in hiddenIds }
    val countLabel = detail.count?.let {
        stringResource(if (detail.isAnime) MR.strings.discover_info_episodes else MR.strings.discover_info_chapters, it)
    }
    val facts = listOfNotNull(
        detail.format?.prettyName(),
        detail.status?.prettyName(),
        countLabel,
        detail.year?.toString(),
        item.averageScore?.let { stringResource(MR.strings.discover_score, it) },
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MangaCover.Book(data = item.coverUrl, modifier = Modifier.width(112.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = facts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (detail.studios.isNotEmpty()) {
                        Text(
                            text = stringResource(MR.strings.discover_info_studio, detail.studios.joinToString()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val label = marker.label()
                    if (label != null) {
                        Text(
                            text = stringResource(label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Button(onClick = { onAdd(item) }) {
                            Text(text = stringResource(MR.strings.discover_add_planning))
                        }
                    }
                }
            }
        }
        if (!detail.isAnime) {
            item {
                SourceCheckSection(checks = sourceChecks, onCheck = onCheckSources, onOpen = onOpenMatch)
            }
        }
        item {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item.genres.forEach { genre ->
                    AssistChip(onClick = {}, label = { Text(text = genre) })
                }
            }
        }
        item {
            Text(
                text = detail.description ?: stringResource(MR.strings.discover_no_description),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        if (recommendations.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(MR.strings.discover_recommendations),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recommendations, key = { it.mediaId }) { recommended ->
                        Column(
                            modifier = Modifier
                                .width(96.dp)
                                .clickable { onOpen(recommended.mediaId) },
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            MangaCover.Book(data = recommended.coverUrl, modifier = Modifier.fillMaxWidth())
                            Text(
                                text = recommended.title,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A button that looks for the manga on the user's sources, then the ones that have it as they answer. */
@Composable
private fun SourceCheckSection(checks: SourceChecks?, onCheck: () -> Unit, onOpen: (CheckedSource) -> Unit) {
    if (checks == null) {
        OutlinedButton(onClick = onCheck, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(text = stringResource(MR.strings.discover_sources_check))
        }
        return
    }

    val found = checks.found
    val total = checks.sources.size
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = when {
                checks.finished < total -> stringResource(
                    MR.strings.discover_sources_progress,
                    checks.finished,
                    total,
                )
                found.isEmpty() -> stringResource(MR.strings.discover_sources_not_found, total)
                else -> stringResource(MR.strings.discover_sources_found, found.size, total)
            },
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        found.forEach { source ->
            val match = source.check as? SourceCheck.Found ?: return@forEach
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(source) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(text = source.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if (match.certain) {
                        match.manga.title
                    } else {
                        stringResource(MR.strings.discover_sources_possible, match.manga.title)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        checks.unanswered.forEach { source ->
            val reason = if (source.check == SourceCheck.TimedOut) {
                MR.strings.discover_sources_timed_out
            } else {
                MR.strings.discover_sources_failed
            }
            Text(
                text = stringResource(reason, source.name),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }
        if (checks.finished == total) {
            TextButton(onClick = onCheck, modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(text = stringResource(MR.strings.discover_sources_again))
            }
        }
    }
}

/** AniList names like TV_SHORT or FINISHED, in words. */
private fun String.prettyName(): String {
    if (length <= SHORT_NAME) return uppercase(Locale.ROOT)

    return lowercase(Locale.ROOT).split('_').joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}

private const val SHORT_NAME = 3
