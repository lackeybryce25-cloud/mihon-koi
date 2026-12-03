package eu.kanade.presentation.more.settings.screen.nemo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.ChipChoice
import eu.kanade.domain.nemo.DiaryEntry
import eu.kanade.domain.nemo.SavedStreamingLink
import eu.kanade.domain.nemo.StreamingSite
import eu.kanade.domain.nemo.hostOf
import eu.kanade.domain.nemo.isChipHidden
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.DiaryPanel
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.track.TrackDateSelector
import eu.kanade.presentation.track.TrackScoreSelector
import eu.kanade.presentation.track.TrackStatusSelector
import eu.kanade.tachiyomi.data.track.anilist.Anilist
import eu.kanade.tachiyomi.data.track.anilist.AnilistAnimeEntry
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Delete
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.time.Instant

/** How scores are shown and turned back into AniList's 0 to 100, which depends on the user's score format. */
class AnimeScoreFormat(
    val labels: List<String>,
    val indexOf: (Int) -> Int,
    val scoreAt: (Int) -> Int,
)

/** One anime in full, like a manga's page: details and tracking on one side, where to watch on the other. */
@Composable
fun AnimeDetailScreen(
    entry: AnilistAnimeEntry,
    sites: List<StreamingSite>,
    savedLinks: List<SavedStreamingLink>,
    choices: List<ChipChoice>,
    scoreFormat: AnimeScoreFormat,
    onOpenSite: (String) -> Unit,
    onChoice: (ChipChoice) -> Unit,
    onEditLinks: () -> Unit,
    onNextEpisode: () -> Unit,
    notes: String,
    diary: List<DiaryEntry>,
    onNotesChange: (String) -> Unit,
    onAddDiaryEntry: (String) -> Unit,
    onEditDiaryEntry: (DiaryEntry, String) -> Unit,
    onDeleteDiaryEntry: (DiaryEntry) -> Unit,
    onSave: (AnilistAnimeEntry) -> Unit,
    onRemove: () -> Unit,
    onBack: () -> Unit,
) {
    var confirmRemove by remember { mutableStateOf(false) }
    BackHandler(onBack = onBack)

    if (confirmRemove) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text(text = stringResource(MR.strings.anime_remove_from_list)) },
            text = { Text(text = stringResource(MR.strings.anime_remove_confirm, entry.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRemove = false
                        onRemove()
                    },
                ) {
                    Text(text = stringResource(MR.strings.action_remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = entry.title,
                navigateUp = onBack,
                actions = {
                    AppBarActions(
                        actions = listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.anime_remove_from_list),
                                icon = MaterialSymbols.Rounded.Delete,
                                onClick = { confirmRemove = true },
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        val isWide = LocalConfiguration.current.screenWidthDp >= WIDE_LAYOUT_DP
        val details: @Composable () -> Unit = {
            AnimeDetails(entry = entry)
            AnimeTracking(
                entry = entry,
                scoreFormat = scoreFormat,
                onNextEpisode = onNextEpisode,
                onSave = onSave,
            )
            AnimeJournal(
                mediaId = entry.mediaId,
                notes = notes,
                diary = diary,
                onNotesChange = onNotesChange,
                onAddEntry = onAddDiaryEntry,
                onEditEntry = onEditDiaryEntry,
                onDeleteEntry = onDeleteDiaryEntry,
            )
        }
        val watch: @Composable () -> Unit = {
            AnimeWatchSites(
                entry = entry,
                sites = sites,
                savedLinks = savedLinks,
                choices = choices,
                onOpenSite = onOpenSite,
                onChoice = onChoice,
                onEditLinks = onEditLinks,
            )
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
                LazyColumn(modifier = Modifier.weight(WIDE_DETAILS_WEIGHT)) {
                    item { Column(modifier = Modifier.padding(16.dp), content = { details() }) }
                }
                LazyColumn(modifier = Modifier.weight(1f - WIDE_DETAILS_WEIGHT)) {
                    item { Column(modifier = Modifier.padding(16.dp), content = { watch() }) }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
                item {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        details()
                        watch()
                    }
                }
            }
        }
    }
}

/** Notes and the diary of one anime, both kept in the app only. */
@Composable
private fun AnimeJournal(
    mediaId: Long,
    notes: String,
    diary: List<DiaryEntry>,
    onNotesChange: (String) -> Unit,
    onAddEntry: (String) -> Unit,
    onEditEntry: (DiaryEntry, String) -> Unit,
    onDeleteEntry: (DiaryEntry) -> Unit,
) {
    // The saved notes only seed the field, so typing is never overwritten by the preference coming back
    var notesText by remember(mediaId) { mutableStateOf(notes) }
    var draft by rememberSaveable(mediaId) { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(MR.strings.anime_notes_title), style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = notesText,
            onValueChange = {
                notesText = it
                onNotesChange(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = stringResource(MR.strings.anime_notes_hint)) },
            minLines = 3,
        )
        Text(
            text = stringResource(MR.strings.anime_diary_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        DiaryPanel(
            entries = diary,
            progressUnit = MR.strings.diary_progress_episode,
            draft = draft,
            onDraftChange = { draft = it },
            onAdd = onAddEntry,
            onEdit = onEditEntry,
            onDelete = onDeleteEntry,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimeDetails(entry: AnilistAnimeEntry) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            MangaCover.Book(
                data = entry.coverUrl,
                modifier = Modifier.width(COVER_WIDTH_DP.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = entry.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = progressText(entry),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                entry.nextEpisode?.let { nextEpisode ->
                    Text(
                        text = nextEpisodeText(nextEpisode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        entry.description?.takeIf { it.isNotBlank() }?.let { description ->
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_DESCRIPTION_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { expanded = !expanded },
            )
        }

        if (entry.genres.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                entry.genres.forEach { genre ->
                    val shape = AssistChipDefaults.shape
                    Text(
                        text = genre,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

private enum class TrackingEdit { Status, Episodes, Score, Start, Finish }

@Composable
private fun AnimeTracking(
    entry: AnilistAnimeEntry,
    scoreFormat: AnimeScoreFormat,
    onNextEpisode: () -> Unit,
    onSave: (AnilistAnimeEntry) -> Unit,
) {
    var editing by remember { mutableStateOf<TrackingEdit?>(null) }
    val close = { editing = null }

    when (editing) {
        TrackingEdit.Status -> {
            var selection by remember { mutableStateOf(entry.status) }
            AdaptiveSheet(onDismissRequest = close) {
                TrackStatusSelector(
                    selection = selection,
                    onSelectionChange = { selection = it },
                    selections = STATUS_ORDER.toMap(),
                    onConfirm = {
                        onSave(entry.withStatus(selection))
                        close()
                    },
                    onDismissRequest = close,
                )
            }
        }
        TrackingEdit.Episodes -> EpisodesDialog(
            progress = entry.progress,
            episodes = entry.episodes,
            onConfirm = {
                onSave(entry.copy(progress = it))
                close()
            },
            onDismissRequest = close,
        )
        TrackingEdit.Score -> {
            var selection by remember { mutableStateOf(scoreFormat.labels[scoreFormat.indexOf(entry.score)]) }
            AdaptiveSheet(onDismissRequest = close) {
                TrackScoreSelector(
                    selection = selection,
                    onSelectionChange = { selection = it },
                    selections = scoreFormat.labels,
                    onConfirm = {
                        onSave(entry.copy(score = scoreFormat.scoreAt(scoreFormat.labels.indexOf(selection))))
                        close()
                    },
                    onDismissRequest = close,
                )
            }
        }
        TrackingEdit.Start -> DateDialog(
            title = stringResource(MR.strings.track_started_reading_date),
            date = entry.startedAt,
            onSave = {
                onSave(entry.copy(startedAt = it))
                close()
            },
            onDismissRequest = close,
        )
        TrackingEdit.Finish -> DateDialog(
            title = stringResource(MR.strings.track_finished_reading_date),
            date = entry.completedAt,
            onSave = {
                onSave(entry.copy(completedAt = it))
                close()
            },
            onDismissRequest = close,
        )
        null -> Unit
    }

    val notSet = stringResource(MR.strings.anime_date_not_set)
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Text(
                text = stringResource(MR.strings.anime_tracking),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            TrackingRow(
                label = stringResource(MR.strings.status),
                value = STATUS_ORDER.toMap()[entry.status]?.let { stringResource(it) } ?: "",
                onClick = { editing = TrackingEdit.Status },
            )
            TrackingRow(
                label = stringResource(MR.strings.anime_episodes),
                value = progressText(entry),
                onClick = { editing = TrackingEdit.Episodes },
            )
            TrackingRow(
                label = stringResource(MR.strings.score),
                value = scoreFormat.labels[scoreFormat.indexOf(entry.score)],
                onClick = { editing = TrackingEdit.Score },
            )
            TrackingRow(
                label = stringResource(MR.strings.track_started_reading_date),
                value = entry.startedAt?.toString() ?: notSet,
                onClick = { editing = TrackingEdit.Start },
            )
            TrackingRow(
                label = stringResource(MR.strings.track_finished_reading_date),
                value = entry.completedAt?.toString() ?: notSet,
                onClick = { editing = TrackingEdit.Finish },
            )
            if (entry.status != Anilist.COMPLETED) {
                Button(
                    onClick = onNextEpisode,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(text = stringResource(MR.strings.anime_watchlist_next_episode))
                }
            }
        }
    }
}

@Composable
private fun TrackingRow(label: String, value: String, onClick: () -> Unit) {
    Column {
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun EpisodesDialog(
    progress: Int,
    episodes: Int?,
    onConfirm: (Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var text by remember { mutableStateOf(progress.toString()) }
    val maximum = episodes ?: Int.MAX_VALUE
    val entered = text.toIntOrNull()?.takeIf { it in 0..maximum }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(MR.strings.anime_episodes)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter(Char::isDigit) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = entered == null,
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { entered?.let(onConfirm) },
                enabled = entered != null,
            ) {
                Text(text = stringResource(MR.strings.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    )
}

@Composable
private fun DateDialog(
    title: String,
    date: LocalDate?,
    onSave: (LocalDate?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val initialMillis = date?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds() ?: System.currentTimeMillis()
    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        TrackDateSelector(
            title = title,
            initialSelectedDateMillis = initialMillis,
            selectableDates = DatePickerDefaults.AllDates,
            onConfirm = { millis ->
                onSave(Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date)
            },
            onRemove = { onSave(null) }.takeIf { date != null },
            onDismissRequest = onDismissRequest,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimeWatchSites(
    entry: AnilistAnimeEntry,
    sites: List<StreamingSite>,
    savedLinks: List<SavedStreamingLink>,
    choices: List<ChipChoice>,
    onOpenSite: (String) -> Unit,
    onChoice: (ChipChoice) -> Unit,
    onEditLinks: () -> Unit,
) {
    var hiding by remember { mutableStateOf<AnimeChip?>(null) }
    var showingHidden by remember { mutableStateOf(false) }
    val chips = entry.streamingLinks.map { AnimeChip(it.site, it.url, isSiteWide = false) } +
        savedLinks.map { AnimeChip(it.name, it.address, isSiteWide = false) } +
        sites.map { AnimeChip(it.name, it.address, isSiteWide = true) }
    val (hiddenChips, shownChips) = chips.partition {
        isChipHidden(entry.mediaId, it.address, it.isSiteWide, savedLinks, choices)
    }

    if (showingHidden && hiddenChips.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showingHidden = false },
            title = { Text(text = stringResource(MR.strings.anime_chip_hidden_sites)) },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    hiddenChips.forEach { chip ->
                        AssistChip(
                            onClick = { onChoice(ChipChoice(entry.mediaId, chip.address, hidden = false)) },
                            label = { Text(chip.label) },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showingHidden = false }) {
                    Text(text = stringResource(MR.strings.action_close))
                }
            },
        )
    }

    hiding?.let { chip ->
        AlertDialog(
            onDismissRequest = { hiding = null },
            title = { Text(text = stringResource(MR.strings.anime_chip_hide_title, chip.label)) },
            text = { Text(text = stringResource(MR.strings.anime_chip_hide_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChoice(ChipChoice(entry.mediaId, chip.address, hidden = true))
                        hiding = null
                    },
                ) {
                    Text(text = stringResource(MR.strings.anime_chip_hide))
                }
            },
            dismissButton = {
                TextButton(onClick = { hiding = null }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(MR.strings.anime_where_to_watch),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = { if (hiddenChips.isNotEmpty()) showingHidden = true },
                ),
            )
            TextButton(onClick = onEditLinks) {
                Text(text = stringResource(MR.strings.action_edit))
            }
        }

        if (chips.isEmpty()) {
            Text(
                text = stringResource(MR.strings.anime_watchlist_no_links),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        shownChips.forEach { chip ->
            SiteRow(
                chip = chip,
                onClick = { onOpenSite(chip.address) },
                onLongClick = { hiding = chip },
            )
        }
    }
}

/** A site to watch on, laid out like a chapter in the manga list. Long press hides it for this anime. */
@Composable
private fun SiteRow(chip: AnimeChip, onClick: () -> Unit, onLongClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 12.dp),
    ) {
        Text(text = chip.label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = hostOf(chip.address),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A link to open for one anime, either from AniList, saved for it or for a whole [isSiteWide] site. */
private data class AnimeChip(
    val label: String,
    val address: String,
    val isSiteWide: Boolean,
)

/** AniList finishes an anime itself when it is marked completed, so the episodes follow. */
private fun AnilistAnimeEntry.withStatus(newStatus: Long): AnilistAnimeEntry {
    val finishedProgress = if (newStatus == Anilist.COMPLETED && episodes != null) episodes else progress
    return copy(status = newStatus, progress = finishedProgress)
}

private const val WIDE_LAYOUT_DP = 720
private const val WIDE_DETAILS_WEIGHT = 0.42f
private const val COVER_WIDTH_DP = 120
private const val COLLAPSED_DESCRIPTION_LINES = 5
