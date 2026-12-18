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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

/** AniList names like TV_SHORT or FINISHED, in words. */
private fun String.prettyName(): String {
    if (length <= SHORT_NAME) return uppercase(Locale.ROOT)

    return lowercase(Locale.ROOT).split('_').joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}

private const val SHORT_NAME = 3
