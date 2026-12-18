package eu.kanade.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.isLivingPondStatus
import eu.kanade.domain.nemo.isUpsideDownDay
import eu.kanade.domain.nemo.toAnimePondSchool
import eu.kanade.domain.nemo.toPondFish
import eu.kanade.domain.track.model.AnilistListStatus
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import mihon.app.di.appGraph
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.util.collectAsState

/**
 * The pond at the top of the Anime tab, when the living pond is turned on: the living pond for the shows being watched
 * and an aquarium for the other statuses, as in the library. [entries] are the shows of [status], and [libraryIds] is
 * every show on the list, so a show of another status keeps the place it was dragged to. [onOpen] gets the library id
 * of the show. With the living pond off the tab keeps the plain koi of the theme.
 */
@Composable
fun AnimePond(
    status: Long,
    entries: List<AnilistAnimeEntry>,
    libraryIds: Set<Long>,
    onOpen: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.nemoPreferences }
    val enabled by preferences.livingPond.collectAsState()
    if (!enabled) {
        KoiPond(modifier = modifier)
        return
    }

    val collapsed by preferences.livingPondCollapsed.collectAsState()
    // Outside the fish themes the pond still shows, in the theme's own colors
    val appTheme = LocalDecoratedTheme.current ?: AppTheme.DEFAULT
    val aquariumPicks = remember { mutableMapOf<Long, List<Long>>() }
    val moment = rememberPondMoment(withStreak = !collapsed)
    val customEggs = rememberCustomEggs()
    val byId = remember(entries) { entries.associateBy { it.libraryId } }
    val size by preferences.pondSize.collectAsState()
    val decorations = rememberPondDecorations(size)

    PondShell(
        collapsed = collapsed,
        onCollapsedChange = { preferences.livingPondCollapsed.set(it) },
        modifier = modifier,
    ) {
        if (isLivingPondStatus(status)) {
            val school = remember(entries, moment, customEggs) { entries.toAnimePondSchool(moment, customEggs) }
            LivingPond(
                appTheme = appTheme,
                school = school,
                moment = moment,
                positions = preferences.animePondPositions,
                forgotten = { absent -> absent.filter { it !in libraryIds } },
                colorsOf = { fish -> rememberCoverColors(byId.getValue(fish.titleId)) },
                newlyOut = MR.strings.pond_fish_new_episodes,
                onOpen = onOpen,
                decorations = decorations,
                height = size.livingHeightDp.dp,
            )
        } else {
            val swimmers by preferences.aquariumFish.collectAsState()
            PondAquarium(
                appTheme = appTheme,
                candidates = remember(entries) { entries.map { it.libraryId } },
                memory = aquariumPicks,
                memoryKey = status,
                swimmers = swimmers,
                fishOf = { id -> byId.getValue(id).toPondFish(moment, customEggs) },
                colorsOf = { fish -> rememberCoverColors(byId.getValue(fish.titleId)) },
                upsideDown = moment.isUpsideDownDay,
                waterTint = waterTintFor(AnilistListStatus.fromTrackStatus(status)?.categoryName.orEmpty()),
                decorations = decorations,
                height = size.aquariumHeightDp.dp,
                onOpen = onOpen,
            )
        }
    }
}
