package eu.kanade.presentation.more.settings.screen.nemo

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import eu.kanade.domain.nemo.BadPackException
import eu.kanade.domain.nemo.PondEgg
import eu.kanade.domain.nemo.PondEggNames
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondNods
import eu.kanade.domain.nemo.PondPack
import eu.kanade.domain.nemo.PondStage
import eu.kanade.domain.nemo.decodePondPacks
import eu.kanade.domain.nemo.encodePondPacks
import eu.kanade.domain.nemo.pondSpecFor
import eu.kanade.domain.nemo.pondSpeciesName
import eu.kanade.domain.nemo.withPack
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.theme.AURA_MILLIS
import eu.kanade.presentation.theme.PondFishWithTitle
import eu.kanade.presentation.theme.koiFor
import eu.kanade.presentation.theme.rememberQuirkTurns
import eu.kanade.tachiyomi.data.nemo.readPondPack
import eu.kanade.tachiyomi.util.system.launchOrToast
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.Rounded
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.Delete
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

/**
 * Every nod on a sample fish, so a batch can be checked without owning each title, and the packs that add to them. The
 * pack in the file at [packUri] is offered right away.
 */
@Composable
fun PondNodsScreen(packUri: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember { context.appGraph.nemoPreferences }
    val storedPacks by preferences.pondPacks.collectAsState()
    val packs = remember(storedPacks) { decodePondPacks(storedPacks) }
    var dialog by remember { mutableStateOf<PackDialog?>(null) }
    suspend fun offer(uri: Uri) {
        dialog = try {
            PackDialog.Add(context.readPondPack(uri))
        } catch (e: BadPackException) {
            PackDialog.Problem(e.message.orEmpty())
        }
    }

    val chooseFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch { offer(uri) }
    }
    // Kept over a rotation, so a pack that was turned down isn't offered again
    var wasOffered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(packUri) {
        if (packUri != null && !wasOffered) {
            offer(packUri.toUri())
            wasOffered = true
        }
    }

    val navigator = LocalNavigator.current
    val palette = koiFor(AppTheme.DEFAULT)
    val sparkle = rememberInfiniteTransition(label = "nods").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(AURA_MILLIS, easing = LinearEasing)),
        label = "aura",
    )

    // The newest pack comes first, as it is what was just added
    val samples = remember(packs) {
        val fromPacks = packs.asReversed().flatMap { pack -> pack.nods.map { it.titles.first() to it.egg } }
        (fromPacks + PondNods).mapIndexed { index, (name, egg) -> sampleFish(index, name, egg) }
    }
    val listState = rememberLazyListState()
    // Only the nods on screen take turns, or each would wait minutes for its own
    val onScreen by remember(samples) {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo.map { it.key }
            samples.filter { it.titleId in visible }
        }
    }
    val quirks = rememberQuirkTurns(onScreen, gapMillis = SAMPLE_QUIRK_GAP_MILLIS)

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.pond_nods_title),
                navigateUp = navigator::pop,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.pond_pack_import),
                                icon = MaterialSymbols.Rounded.Add,
                                onClick = { chooseFile.launchOrToast(context, PackFileTypes) },
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(state = listState, contentPadding = contentPadding) {
            if (packs.isEmpty()) {
                item {
                    Text(
                        text = stringResource(MR.strings.pond_pack_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            items(packs.asReversed(), key = { pack -> pack.id }) { pack ->
                PackRow(pack = pack, onRemove = { dialog = PackDialog.Remove(pack) })
            }
            itemsIndexed(samples, key = { _, fish -> fish.titleId }) { index, fish ->
                val koi = palette[index % palette.size]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                            // What a fish wears stands out above it
                            .padding(start = 20.dp, top = 30.dp, end = 20.dp, bottom = 12.dp),
                    ) {
                        PondFishWithTitle(
                            fish = fish,
                            width = SAMPLE_WIDTH,
                            body = koi.body,
                            stripes = koi.stripes,
                            face = null,
                            sparkle = sparkle,
                            movingRight = { false },
                            upsideDown = false,
                            glow = Modifier,
                            quirkProgress = { quirks.progressOf(fish.titleId) },
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = fish.title, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = partsOf(fish.egg),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Text(
                    text = stringResource(MR.strings.pond_nods_names, PondEggNames.joinToString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }

    val closeDialog = { dialog = null }
    when (val shown = dialog) {
        is PackDialog.Add -> {
            val replaces = packs.any { it.id == shown.pack.id }
            PackAlert(
                title = shown.pack.name,
                text = listOfNotNull(
                    contentsOf(shown.pack),
                    if (replaces) stringResource(MR.strings.pond_pack_replaces) else null,
                ).joinToString("\n\n"),
                confirm = stringResource(MR.strings.action_add),
                onConfirm = { preferences.pondPacks.set(encodePondPacks(packs.withPack(shown.pack))) },
                onDismissRequest = closeDialog,
            )
        }
        is PackDialog.Remove -> PackAlert(
            title = stringResource(MR.strings.pond_pack_remove, shown.pack.name),
            text = stringResource(MR.strings.pond_pack_remove_summary),
            confirm = stringResource(MR.strings.action_remove),
            onConfirm = { preferences.pondPacks.set(encodePondPacks(packs - shown.pack)) },
            onDismissRequest = closeDialog,
        )
        is PackDialog.Problem -> PackAlert(
            title = stringResource(MR.strings.pond_pack_problem),
            text = shown.reason,
            confirm = null,
            onConfirm = {},
            onDismissRequest = closeDialog,
        )
        null -> Unit
    }
}

/** What the user is asked or told about a pack. */
private sealed interface PackDialog {
    data class Add(val pack: PondPack) : PackDialog
    data class Remove(val pack: PondPack) : PackDialog
    data class Problem(val reason: String) : PackDialog
}

@Composable
private fun PackRow(pack: PondPack, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = pack.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = contentsOf(pack),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Delete,
                contentDescription = stringResource(MR.strings.action_remove),
            )
        }
    }
}

@Composable
private fun contentsOf(pack: PondPack): String {
    return stringResource(MR.strings.pond_pack_contents, pack.nods.size, pack.file.fish.size, pack.file.items.size)
}

/** Asks about a pack with [confirm] on the button, or only shows the text when that is null. */
@Composable
private fun PackAlert(
    title: String,
    text: String,
    confirm: String?,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = title) },
        text = { Text(text = text) },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                    onConfirm()
                },
            ) {
                Text(text = confirm ?: stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            if (confirm != null) {
                TextButton(onClick = onDismissRequest) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            }
        },
    )
}

private fun sampleFish(index: Int, name: String, egg: PondEgg): PondFish {
    val id = index + 1L
    return PondFish(
        titleId = id,
        title = name,
        progress = SAMPLE_PROGRESS,
        hasNewChapters = false,
        caughtUp = false,
        spec = pondSpecFor(id, egg.species, egg.drawing),
        stage = PondStage.ADULT,
        egg = egg,
    )
}

private fun partsOf(egg: PondEgg): String {
    val parts = listOfNotNull(
        egg.species?.let(::pondSpeciesName),
        egg.accessory?.name,
        egg.aura?.name,
        egg.eye?.name,
        egg.quirk?.name,
        if (egg.ghost) "GHOST" else null,
    )
    return parts.joinToString(", ") { it.lowercase().replace('_', ' ') }
}

private val SAMPLE_WIDTH = 72.dp
private const val SAMPLE_PROGRESS = 0.6f
/** Any file, since not every app names a JSON file as one. */
private val PackFileTypes = arrayOf("*/*")
private const val SAMPLE_QUIRK_GAP_MILLIS = 1_000L
