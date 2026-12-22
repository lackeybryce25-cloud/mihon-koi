package eu.kanade.tachiyomi.ui.stats

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.more.stats.StatsScreenContent
import eu.kanade.presentation.more.stats.StatsScreenState
import eu.kanade.tachiyomi.util.system.launchOrToast
import eu.kanade.tachiyomi.util.system.toast
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun StatsScreen() {
    val navigator = LocalNavigator.current

    val viewModel = metroViewModel<StatsViewModel>()
    val state by viewModel.state.collectAsState()
    val yearInReview by viewModel.yearInReview.collectAsState()
    val anilistStats by viewModel.anilistStats.collectAsState()
    val anilistEntries by viewModel.anilistEntries.collectAsState()

    val context = LocalContext.current
    val chooseFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) viewModel.exportFinishedTitles(uri)
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { context.toast(it) }
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.label_stats),
                navigateUp = navigator::pop,
                actions = {
                    if (anilistEntries.any { it.isCompleted }) {
                        AppBarActions(
                            actions = listOf(
                                AppBar.OverflowAction(
                                    title = stringResource(MR.strings.finished_export),
                                    onClick = { chooseFile.launchOrToast(context, EXPORT_NAME) },
                                ),
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        if (state is StatsScreenState.Loading) {
            LoadingScreen()
            return@Scaffold
        }

        StatsScreenContent(
            state = state as StatsScreenState.Success,
            yearInReview = yearInReview,
            anilistStats = anilistStats,
            paddingValues = paddingValues,
        )
    }
}

private const val EXPORT_NAME = "finished_titles.csv"
