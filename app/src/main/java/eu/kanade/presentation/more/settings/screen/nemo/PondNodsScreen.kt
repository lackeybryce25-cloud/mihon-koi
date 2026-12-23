package eu.kanade.presentation.more.settings.screen.nemo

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.PondEgg
import eu.kanade.domain.nemo.PondEggNames
import eu.kanade.domain.nemo.PondFish
import eu.kanade.domain.nemo.PondNods
import eu.kanade.domain.nemo.PondStage
import eu.kanade.domain.nemo.pondSpecFor
import eu.kanade.domain.nemo.pondSpeciesName
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.theme.AURA_MILLIS
import eu.kanade.presentation.theme.PondFishWithTitle
import eu.kanade.presentation.theme.koiFor
import eu.kanade.presentation.theme.rememberQuirkTurns
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

/** Every built in nod on a sample fish, so a batch can be checked without owning each title. */
@Composable
fun PondNodsScreen() {
    val navigator = LocalNavigator.current
    val palette = koiFor(AppTheme.DEFAULT)
    val sparkle = rememberInfiniteTransition(label = "nods").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(AURA_MILLIS, easing = LinearEasing)),
        label = "aura",
    )

    val samples = remember { PondNods.mapIndexed { index, (name, egg) -> sampleFish(index, name, egg) } }
    val listState = rememberLazyListState()
    // Only the nods on screen take turns, or each would wait minutes for its own
    val onScreen by remember {
        derivedStateOf { listState.layoutInfo.visibleItemsInfo.mapNotNull { samples.getOrNull(it.index) } }
    }
    val quirks = rememberQuirkTurns(onScreen, gapMillis = SAMPLE_QUIRK_GAP_MILLIS)

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.pond_nods_title),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(state = listState, contentPadding = contentPadding) {
            itemsIndexed(samples, key = { _, fish -> fish.title }) { index, fish ->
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
}

private fun sampleFish(index: Int, name: String, egg: PondEgg): PondFish {
    val id = index + 1L
    return PondFish(
        titleId = id,
        title = name,
        progress = SAMPLE_PROGRESS,
        hasNewChapters = false,
        caughtUp = false,
        spec = pondSpecFor(id, egg.species),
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
private const val SAMPLE_QUIRK_GAP_MILLIS = 1_000L
