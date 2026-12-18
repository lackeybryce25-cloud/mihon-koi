package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.HiddenDiscover
import eu.kanade.domain.nemo.withoutHiddenDiscover
import eu.kanade.presentation.components.AppBar
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen

/** The titles hidden from Discover, each with a button that brings it back. */
@Composable
fun DiscoverHiddenScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val saved by remember { preferences.hiddenDiscover.changes() }
        .collectAsState(initial = preferences.hiddenDiscover.get())
    val hidden = remember(saved) { HiddenDiscover.parseAll(saved) }
    fun restore(mediaIds: Set<Long>) {
        preferences.hiddenDiscover.set(withoutHiddenDiscover(saved, mediaIds))
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.discover_hidden_title),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        if (hidden.isEmpty()) {
            EmptyScreen(
                message = stringResource(MR.strings.discover_hidden_empty),
                modifier = Modifier.padding(contentPadding),
            )
            return@Scaffold
        }

        LazyColumn(contentPadding = contentPadding) {
            item {
                TextButton(
                    onClick = { restore(hidden.mapTo(HashSet()) { it.mediaId }) },
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    Text(text = stringResource(MR.strings.discover_restore_all))
                }
            }
            items(hidden, key = { it.mediaId }) { title ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = title.title.ifBlank { title.mediaId.toString() },
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { restore(setOf(title.mediaId)) }) {
                        Text(text = stringResource(MR.strings.discover_restore))
                    }
                }
            }
        }
    }
}
