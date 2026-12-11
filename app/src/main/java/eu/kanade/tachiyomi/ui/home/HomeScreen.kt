package eu.kanade.tachiyomi.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEffect
import eu.kanade.presentation.more.settings.screen.nemo.AnimeWatchlistScreen
import eu.kanade.presentation.more.settings.screen.nemo.DiscoverScreen
import eu.kanade.presentation.util.rememberAnimatedVectorPainter
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.browse.BrowseShowExtensionsEvent
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoryTab
import eu.kanade.tachiyomi.ui.library.LibrarySearchEvent
import eu.kanade.tachiyomi.ui.library.LibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.Serializable
import mihon.app.di.appGraph
import mihon.core.navigation.DownloadQueueRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.Navigator
import mihon.core.navigation.NavigatorDisplay
import mihon.core.navigation.predictiveBackPop
import mihon.core.navigation.rememberNavigator
import mihon.core.navigation.rememberPredictiveBackNavEntryDecorator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.LiveTv
import mihon.presentation.core.util.isTabletUi
import soup.compose.material.motion.animation.materialFadeThroughIn
import soup.compose.material.motion.animation.materialFadeThroughOut
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Serializable
sealed interface TopLevelRoute : NavKey {

    val reselectEventKey: String
        get() = "TabReselectEvent:$this"

    @Composable
    fun options(isSelected: Boolean): TabOptions

    @Serializable
    data object Library : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_library)
            return TabOptions(
                title = stringResource(MR.strings.label_library),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object Updates : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_updates)
            return TabOptions(
                title = stringResource(MR.strings.label_recent_updates),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object History : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.animated_history)
            return TabOptions(
                title = stringResource(MR.strings.label_recent_manga),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }
    }

    @Serializable
    data object Browse : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val enter = AnimatedImageVector.animatedVectorResource(R.drawable.animated_browse_enter)
            val exit = AnimatedImageVector.animatedVectorResource(R.drawable.animated_browse_exit)
            return TabOptions(
                title = stringResource(MR.strings.browse),
                icon = rememberAnimatedVectorPainter(enter, exit, isSelected),
            )
        }
    }

    @Serializable
    data object Discover : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.discover),
                icon = rememberVectorPainter(MaterialSymbols.Rounded.Explore),
            )
        }
    }

    @Serializable
    data object Watchlist : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            return TabOptions(
                title = stringResource(MR.strings.label_watchlist),
                icon = rememberVectorPainter(MaterialSymbols.Rounded.LiveTv),
            )
        }
    }

    @Serializable
    data object More : TopLevelRoute {
        @Composable
        override fun options(isSelected: Boolean): TabOptions {
            val enter = AnimatedImageVector.animatedVectorResource(R.drawable.animated_more_enter)
            val exit = AnimatedImageVector.animatedVectorResource(R.drawable.animated_more_exit)
            return TabOptions(
                title = stringResource(MR.strings.label_more),
                icon = rememberAnimatedVectorPainter(enter, exit, isSelected),
            )
        }
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val tabNavigator = rememberNavigator(TopLevelRoute.Library)
    val navigator = LocalNavigator.current
    val showAnime by remember { context.appGraph.nemoPreferences.showAnime }.collectAsState()
    val nemoPreferences = remember { context.appGraph.nemoPreferences }
    val hiddenTabs by remember { nemoPreferences.hiddenTabs }.collectAsState()
    var editingTabs by remember { mutableStateOf(false) }
    val availableTabs = if (showAnime) TABS else TABS - TopLevelRoute.Watchlist
    // While editing, every tab shows so a hidden one can be brought back where it was
    val tabs = if (editingTabs) availableTabs else availableTabs.filter { !it.isHiddenIn(hiddenTabs) }
    BackHandler(enabled = editingTabs) { editingTabs = false }
    LaunchedEffect(hiddenTabs, editingTabs) {
        val showing = tabNavigator.current as? TopLevelRoute
        if (editingTabs || showing?.isHiddenIn(hiddenTabs) != true) return@LaunchedEffect
        tabNavigator.replaceAll(tabs.firstOrNull() ?: TopLevelRoute.More)
    }
    LaunchedEffect(showAnime) {
        if (!showAnime && tabNavigator.current == TopLevelRoute.Watchlist) {
            tabNavigator.replaceAll(TopLevelRoute.Library)
        }
    }
    val resultEventBus = LocalResultEventBus.current
    val tabletUi = isTabletUi()
    val navigationSuiteType = if (tabletUi) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteType.NavigationBar
    }
    val navigationSuiteState = rememberNavigationSuiteScaffoldState()
    LaunchedEffect(navigationSuiteState, tabletUi) {
        if (tabletUi) navigationSuiteState.show()
    }

    ResultEffect<ShowBottomNavEvent> {
        if (tabletUi || it.visible) {
            navigationSuiteState.show()
        } else {
            navigationSuiteState.hide()
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteType = navigationSuiteType,
        state = navigationSuiteState,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationRailContainerColor = MaterialTheme.colorScheme
                .surfaceColorAtElevation(3.dp),
        ),
        navigationItemVerticalArrangement = Arrangement.Center,
        navigationItems = {
            tabs.fastForEach { tab ->
                NavigationSuiteItem(
                    tab = tab,
                    tabNavigator = tabNavigator,
                    navigationSuiteType = navigationSuiteType,
                    editing = editingTabs,
                    hidden = tab.isHiddenIn(hiddenTabs),
                    onToggleHidden = {
                        val updated = if (tab.isHiddenIn(hiddenTabs)) {
                            hiddenTabs - tab.hideKey
                        } else {
                            hiddenTabs + tab.hideKey
                        }
                        nemoPreferences.hiddenTabs.set(updated)
                    },
                    onStartEditing = { editingTabs = true },
                    onDoneEditing = { editingTabs = false },
                )
            }
        },
    ) {
        val tabStateHolder = rememberSaveableStateHolder()
        NavigatorDisplay(
            navigator = tabNavigator,
            entryDecorators = listOf(
                remember(tabStateHolder) {
                    NavEntryDecorator { entry ->
                        tabStateHolder.SaveableStateProvider(entry.contentKey) { entry.Content() }
                    }
                },
                rememberPredictiveBackNavEntryDecorator(tabNavigator),
            ),
            transitionSpec = { spec },
            popTransitionSpec = { spec },
            predictivePopTransitionSpec = { predictiveBackPop() },
            entryProvider = entryProvider {
                entry<TopLevelRoute.Library> {
                    LibraryTab()
                }

                entry<TopLevelRoute.Updates> {
                    UpdatesTab()
                }

                entry<TopLevelRoute.History> {
                    HistoryTab()
                }

                entry<TopLevelRoute.Browse> {
                    BrowseTab()
                }

                entry<TopLevelRoute.Discover> {
                    DiscoverScreen()
                }

                entry<TopLevelRoute.Watchlist> {
                    AnimeWatchlistScreen(navigateUp = null)
                }

                entry<TopLevelRoute.More> {
                    MoreTab()
                }
            },
        )
    }

    ResultEffect<TabEvent> {
        val route = when (it) {
            is TabEvent.Library -> {
                if (it.query != null) resultEventBus.sendResult(LibrarySearchEvent(it.query))
                TopLevelRoute.Library
            }
            TabEvent.Updates -> TopLevelRoute.Updates
            TabEvent.History -> TopLevelRoute.History
            TabEvent.Anime -> if (showAnime) TopLevelRoute.Watchlist else TopLevelRoute.Library
            is TabEvent.Browse -> {
                if (it.toExtensions) resultEventBus.sendResult(BrowseShowExtensionsEvent)
                TopLevelRoute.Browse
            }
            is TabEvent.More -> TopLevelRoute.More
        }
        tabNavigator.replaceAll(route)

        if (it is TabEvent.Library && it.mangaIdToOpen != null) {
            navigator.push(MangaRoute(it.mangaIdToOpen))
        }
        if (it is TabEvent.More && it.toDownloads) {
            navigator.push(DownloadQueueRoute)
        }
    }
}

@Composable
private fun NavigationSuiteItem(
    tab: TopLevelRoute,
    tabNavigator: Navigator,
    navigationSuiteType: NavigationSuiteType,
    editing: Boolean,
    hidden: Boolean,
    onToggleHidden: () -> Unit,
    onStartEditing: () -> Unit,
    onDoneEditing: () -> Unit,
) {
    val resultEventBus = LocalResultEventBus.current
    val selected = tabNavigator.current == tab
    val options = tab.options(selected)
    val isMore = tab == TopLevelRoute.More
    val hideOrShow = stringResource(if (hidden) MR.strings.tab_show else MR.strings.tab_hide)

    NavigationSuiteItem(
        navigationSuiteType = navigationSuiteType,
        selected = selected,
        modifier = Modifier
            .alpha(if (editing && hidden) HIDDEN_TAB_ALPHA else 1f)
            .onLongPress(enabled = !editing, onLongPress = onStartEditing),
        onClick = {
            when {
                editing && isMore -> onDoneEditing()
                editing -> onToggleHidden()
                !selected -> tabNavigator.replaceAll(tab)
                else -> resultEventBus.sendResult(
                    resultKey = tab.reselectEventKey,
                    result = Unit,
                )
            }
        },
        icon = {
            Icon(
                painter = options.icon,
                contentDescription = options.title,
            )
        },
        label = {
            Text(
                text = if (editing && isMore) stringResource(MR.strings.tab_done) else options.title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        badge = when {
            editing && isMore -> null
            editing -> editBadge(hidden, hideOrShow)
            else -> tabBadge(tab)
        },
    )
}

private fun editBadge(hidden: Boolean, description: String): @Composable () -> Unit = {
    Badge {
        Text(
            text = if (hidden) "+" else "-",
            modifier = Modifier.semantics { contentDescription = description },
        )
    }
}

/**
 * Runs [onLongPress] when a press is held, and then swallows the release so the item underneath is not also clicked.
 */
private fun Modifier.onLongPress(enabled: Boolean, onLongPress: () -> Unit): Modifier {
    if (!enabled) return this
    return pointerInput(onLongPress) {
        awaitEachGesture {
            awaitFirstDown(pass = PointerEventPass.Initial)
            val released = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                waitForUpOrCancellation(PointerEventPass.Initial)
                true
            }
            if (released != null) return@awaitEachGesture

            onLongPress()
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
        }
    }
}

private val TopLevelRoute.hideKey: String
    get() = this::class.simpleName.orEmpty()

/** More is the way back into Settings, so it is never hidden. */
private fun TopLevelRoute.isHiddenIn(hiddenTabs: Set<String>): Boolean {
    return this != TopLevelRoute.More && hideKey in hiddenTabs
}

private const val HIDDEN_TAB_ALPHA = 0.4f

@Composable
private fun tabBadge(tab: TopLevelRoute): (@Composable () -> Unit)? {
    val context = LocalContext.current
    val count by produceState(initialValue = 0, tab) {
        val graph = context.appGraph
        when (tab) {
            is TopLevelRoute.Updates -> {
                combine(
                    graph.libraryPreferences.newShowUpdatesCount.changes(),
                    graph.libraryPreferences.newUpdatesCount.changes(),
                ) { show, count ->
                    if (show) count else 0
                }
                    .collectLatest { value = it }
            }

            is TopLevelRoute.Browse -> {
                graph.sourcePreferences.extensionUpdatesCount.changes()
                    .collectLatest { value = it }
            }

            else -> value = 0
        }
    }
    if (count <= 0) return null
    return {
        Badge {
            val desc = when (tab) {
                is TopLevelRoute.Updates -> pluralStringResource(
                    MR.plurals.notification_chapters_generic,
                    count = count,
                    count,
                )

                is TopLevelRoute.Browse -> pluralStringResource(
                    MR.plurals.update_check_notification_ext_updates,
                    count = count,
                    count,
                )

                else -> null
            }
            Text(
                text = count.toString(),
                modifier = Modifier.semantics {
                    if (desc != null) contentDescription = desc
                },
            )
        }
    }
}

sealed interface TabEvent {
    data class Library(val mangaIdToOpen: Long? = null, val query: String? = null) : TabEvent
    data object Updates : TabEvent
    data object History : TabEvent
    data object Anime : TabEvent
    data class Browse(val toExtensions: Boolean = false) : TabEvent
    data class More(val toDownloads: Boolean) : TabEvent
}

@Suppress("ConstPropertyName")
private const val TabFadeDuration = 200

data class ShowBottomNavEvent(val visible: Boolean)

data class TabOptions(
    val title: String,
    val icon: Painter,
)

private val spec = materialFadeThroughIn(
    initialScale = 1f,
    durationMillis = TabFadeDuration,
) togetherWith materialFadeThroughOut(durationMillis = TabFadeDuration)

private val TABS: List<TopLevelRoute> = listOf(
    TopLevelRoute.Library,
    TopLevelRoute.Updates,
    TopLevelRoute.History,
    TopLevelRoute.Browse,
    TopLevelRoute.Discover,
    TopLevelRoute.Watchlist,
    TopLevelRoute.More,
)
