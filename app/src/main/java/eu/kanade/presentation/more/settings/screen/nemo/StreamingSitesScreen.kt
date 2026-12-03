package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.domain.nemo.NemoPreferences
import eu.kanade.domain.nemo.StreamingSite
import eu.kanade.domain.nemo.isWebAddress
import eu.kanade.presentation.components.AppBar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Delete
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.LazyColumnWithAction
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun StreamingSitesScreen() {
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<StreamingSitesViewModel>()
    val sites by viewModel.sites.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddSiteDialog(
            onAdd = {
                viewModel.add(it)
                showAddDialog = false
            },
            onDismissRequest = { showAddDialog = false },
        )
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.streaming_sites),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumnWithAction(
            contentPadding = contentPadding,
            actionLabel = stringResource(MR.strings.streaming_site_add),
            onClickAction = { showAddDialog = true },
        ) {
            if (sites.isEmpty()) {
                item {
                    Text(
                        text = stringResource(MR.strings.streaming_sites_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            items(sites, key = { it.encode() }) { site ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = site.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = site.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { viewModel.remove(site) }) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Delete,
                            contentDescription = stringResource(MR.strings.action_delete),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddSiteDialog(
    onAdd: (StreamingSite) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    val valid = name.isNotBlank() && isWebAddress(address)

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(MR.strings.streaming_site_add)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(MR.strings.streaming_site_name)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(stringResource(MR.strings.streaming_site_address)) },
                    supportingText = { Text(stringResource(MR.strings.streaming_site_address_hint)) },
                    singleLine = true,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onAdd(StreamingSite(name.trim(), address.trim())) },
            ) {
                Text(text = stringResource(MR.strings.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    )
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class StreamingSitesViewModel(
    private val nemoPreferences: NemoPreferences,
) : ViewModel() {

    val sites: StateFlow<List<StreamingSite>> = nemoPreferences.streamingSites.changes()
        .map { decodeSites(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, decodeSites(nemoPreferences.streamingSites.get()))

    fun add(site: StreamingSite) {
        nemoPreferences.streamingSites.set(nemoPreferences.streamingSites.get() + site.encode())
    }

    fun remove(site: StreamingSite) {
        nemoPreferences.streamingSites.set(nemoPreferences.streamingSites.get() - site.encode())
    }

    private fun decodeSites(stored: Set<String>): List<StreamingSite> {
        return stored.mapNotNull(StreamingSite::decode).sortedBy { it.name.lowercase() }
    }
}
