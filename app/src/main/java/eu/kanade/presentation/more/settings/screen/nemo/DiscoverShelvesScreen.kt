package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.ShelfSetting
import eu.kanade.domain.nemo.encodeShelfSettings
import eu.kanade.domain.nemo.moved
import eu.kanade.domain.nemo.parseShelfSettings
import eu.kanade.domain.nemo.toggled
import eu.kanade.presentation.components.AppBar
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.KeyboardArrowRight
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

/** The Discover shelves of each tab, which can be moved up and down and switched off. */
@Composable
fun DiscoverShelvesScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val saved by remember { preferences.discoverShelves.changes() }
        .collectAsState(initial = preferences.discoverShelves.get())
    val settings = remember(saved) { parseShelfSettings(saved) }

    fun save(changed: List<ShelfSetting>) {
        preferences.discoverShelves.set(encodeShelfSettings(changed))
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.discover_shelves_title),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(contentPadding = contentPadding) {
            listOf(true, false).forEach { anime ->
                item(key = "header-$anime") {
                    Text(
                        text = stringResource(if (anime) MR.strings.discover_anime else MR.strings.discover_manga),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
                val onTab = settings.filter { it.shelf.anime == anime }
                items(onTab.size, key = { onTab[it].shelf.id }) { index ->
                    val setting = onTab[index]
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(setting.shelf.label()),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { save(settings.moved(setting.shelf, by = -1)) }, enabled = index > 0) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(MR.strings.discover_shelf_move_up),
                                modifier = Modifier.rotate(-90f),
                            )
                        }
                        IconButton(
                            onClick = { save(settings.moved(setting.shelf, by = 1)) },
                            enabled = index < onTab.lastIndex,
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(MR.strings.discover_shelf_move_down),
                                modifier = Modifier.rotate(90f),
                            )
                        }
                        Switch(
                            checked = setting.shown,
                            onCheckedChange = { save(settings.toggled(setting.shelf)) },
                        )
                    }
                }
            }
        }
    }
}
