package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.nemo.PondDecoration
import eu.kanade.domain.nemo.chaptersForNextLevel
import eu.kanade.domain.nemo.pondLevelToShow
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.theme.drawDecorationSample
import eu.kanade.presentation.theme.readLifetimeChapters
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.text.NumberFormat

/** The pond level and the decorations, each with a tick for whether the pond shows it once it is unlocked. */
@Composable
fun PondDecorationsScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val savedLevel by preferences.pondLevel.collectAsState()
    val hidden by preferences.hiddenPondDecorations.collectAsState()
    val size by preferences.pondSize.collectAsState()
    val places by preferences.pondDecorationPlaces.collectAsState()
    val chapters by produceState<Int?>(initialValue = null) { value = readLifetimeChapters(context) }
    val level = pondLevelToShow(chaptersRead = chapters ?: 0, highest = savedLevel)

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.pond_decorations_title),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(contentPadding = contentPadding) {
            item { LevelSummary(level = level, chapters = chapters) }
            items(PondDecoration.entries, key = { it.name }) { decoration ->
                val unlocked = decoration.unlockLevel <= level
                val shown = decoration.name !in hidden
                DecorationRow(
                    decoration = decoration,
                    unlocked = unlocked,
                    shown = shown,
                    onToggle = {
                        preferences.hiddenPondDecorations.set(
                            if (shown) hidden + decoration.name else hidden - decoration.name,
                        )
                    },
                )
            }
            item {
                Text(
                    text = stringResource(MR.strings.pond_decorations_cap, size.decorationCap),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            item {
                Text(
                    text = stringResource(MR.strings.pond_decorations_move_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item {
                TextButton(
                    onClick = { preferences.pondDecorationPlaces.delete() },
                    enabled = places.isNotEmpty(),
                    modifier = Modifier.padding(horizontal = 4.dp),
                ) {
                    Text(text = stringResource(MR.strings.pond_decorations_reset))
                }
            }
        }
    }
}

@Composable
private fun LevelSummary(level: Int, chapters: Int?) {
    val numbers = remember { NumberFormat.getIntegerInstance() }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(text = stringResource(MR.strings.pond_level, level), style = MaterialTheme.typography.titleLarge)
        if (chapters != null) {
            val next = chaptersForNextLevel(level)
            val read = numbers.format(chapters)
            Text(
                text = if (next == null) {
                    stringResource(MR.strings.pond_level_top, read)
                } else {
                    stringResource(MR.strings.pond_level_progress, read, level + 1, numbers.format(next))
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DecorationRow(decoration: PondDecoration, unlocked: Boolean, shown: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (unlocked) 1f else LOCKED_ALPHA)
            .clickable(enabled = unlocked, onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Canvas(
            modifier = Modifier
                .size(width = 96.dp, height = 64.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
        ) {
            drawDecorationSample(decoration)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(decoration.nameRes()), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(
                    if (unlocked) MR.strings.pond_decoration_unlocked_at else MR.strings.pond_decoration_unlocks_at,
                    decoration.unlockLevel,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Checkbox(checked = unlocked && shown, onCheckedChange = null, enabled = unlocked)
    }
}

private fun PondDecoration.nameRes(): StringResource = when (this) {
    PondDecoration.PEBBLES -> MR.strings.pond_decoration_pebbles
    PondDecoration.SEAWEED -> MR.strings.pond_decoration_seaweed
    PondDecoration.DRIFTWOOD -> MR.strings.pond_decoration_driftwood
    PondDecoration.LOTUS -> MR.strings.pond_decoration_lotus
    PondDecoration.TREASURE_CHEST -> MR.strings.pond_decoration_treasure_chest
    PondDecoration.LILY_PAD -> MR.strings.pond_decoration_lily_pad
    PondDecoration.ROCK_ARCH -> MR.strings.pond_decoration_rock_arch
    PondDecoration.CORAL -> MR.strings.pond_decoration_coral
    PondDecoration.LANTERN -> MR.strings.pond_decoration_lantern
    PondDecoration.SUNKEN_SHIP -> MR.strings.pond_decoration_sunken_ship
}

private const val LOCKED_ALPHA = 0.5f
