package eu.kanade.presentation.more.settings.screen.nemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.nemo.DiscoverFilters
import eu.kanade.domain.nemo.DiscoverFormat
import eu.kanade.domain.nemo.DiscoverGenres
import eu.kanade.domain.nemo.DiscoverMinScores
import eu.kanade.domain.nemo.DiscoverSort
import eu.kanade.domain.nemo.DiscoverStatus
import eu.kanade.presentation.components.AdaptiveSheet
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

/** Chooses what Discover is narrowed down by. Nothing changes until Apply, and Clear applies no filters at all. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverFiltersSheet(
    filters: DiscoverFilters,
    anime: Boolean,
    onApply: (DiscoverFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(filters) }
    var yearFrom by remember { mutableStateOf(filters.yearFrom?.toString().orEmpty()) }
    var yearTo by remember { mutableStateOf(filters.yearTo?.toString().orEmpty()) }

    AdaptiveSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Section(MR.strings.discover_filters_sort)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiscoverSort.entries.forEach { sort ->
                    FilterChip(
                        selected = draft.sort == sort,
                        onClick = { draft = draft.copy(sort = sort) },
                        label = { Text(stringResource(sort.label())) },
                    )
                }
            }

            Section(MR.strings.discover_filters_genre)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiscoverGenres.forEach { genre ->
                    FilterChip(
                        selected = draft.genre == genre,
                        onClick = { draft = draft.copy(genre = genre.takeIf { draft.genre != genre }) },
                        label = { Text(genre) },
                    )
                }
            }

            Section(MR.strings.discover_filters_format)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiscoverFormat.entries.filter { it.anime == anime }.forEach { format ->
                    FilterChip(
                        selected = draft.format == format,
                        onClick = { draft = draft.copy(format = format.takeIf { draft.format != format }) },
                        label = { Text(stringResource(format.label())) },
                    )
                }
            }

            Section(MR.strings.discover_filters_status)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiscoverStatus.entries.forEach { status ->
                    FilterChip(
                        selected = draft.status == status,
                        onClick = { draft = draft.copy(status = status.takeIf { draft.status != status }) },
                        label = { Text(stringResource(status.label())) },
                    )
                }
            }

            Section(MR.strings.discover_filters_score)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = draft.minScore == null,
                    onClick = { draft = draft.copy(minScore = null) },
                    label = { Text(stringResource(MR.strings.discover_filters_any)) },
                )
                DiscoverMinScores.forEach { score ->
                    FilterChip(
                        selected = draft.minScore == score,
                        onClick = { draft = draft.copy(minScore = score) },
                        label = { Text(stringResource(MR.strings.discover_filters_score_at_least, score)) },
                    )
                }
            }

            Section(MR.strings.discover_filters_year)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                YearField(MR.strings.discover_filters_year_from, yearFrom, Modifier.weight(1f)) { yearFrom = it }
                YearField(MR.strings.discover_filters_year_to, yearTo, Modifier.weight(1f)) { yearTo = it }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onApply(DiscoverFilters()) }) {
                    Text(text = stringResource(MR.strings.discover_filters_clear))
                }
                Button(
                    onClick = {
                        onApply(draft.copy(yearFrom = yearFrom.toIntOrNull(), yearTo = yearTo.toIntOrNull()))
                    },
                ) {
                    Text(text = stringResource(MR.strings.discover_filters_apply))
                }
            }
        }
    }
}

@Composable
private fun Section(title: StringResource) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun YearField(label: StringResource, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { text -> onChange(text.filter { it.isDigit() }.take(YEAR_DIGITS)) },
        label = { Text(stringResource(label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

private fun DiscoverSort.label(): StringResource = when (this) {
    DiscoverSort.DEFAULT -> MR.strings.discover_sort_default
    DiscoverSort.POPULARITY -> MR.strings.discover_sort_popularity
    DiscoverSort.SCORE -> MR.strings.discover_sort_score
    DiscoverSort.NEWEST -> MR.strings.discover_sort_newest
}

private fun DiscoverFormat.label(): StringResource = when (this) {
    DiscoverFormat.TV -> MR.strings.discover_format_tv
    DiscoverFormat.TV_SHORT -> MR.strings.discover_format_tv_short
    DiscoverFormat.MOVIE -> MR.strings.discover_format_movie
    DiscoverFormat.OVA -> MR.strings.discover_format_ova
    DiscoverFormat.ONA -> MR.strings.discover_format_ona
    DiscoverFormat.SPECIAL -> MR.strings.discover_format_special
    DiscoverFormat.MANGA -> MR.strings.discover_format_manga
    DiscoverFormat.ONE_SHOT -> MR.strings.discover_format_one_shot
    DiscoverFormat.NOVEL -> MR.strings.discover_format_novel
}

private fun DiscoverStatus.label(): StringResource = when (this) {
    DiscoverStatus.RELEASING -> MR.strings.discover_status_releasing
    DiscoverStatus.FINISHED -> MR.strings.discover_status_finished
    DiscoverStatus.NOT_YET_RELEASED -> MR.strings.discover_status_not_yet
    DiscoverStatus.HIATUS -> MR.strings.discover_status_hiatus
}

private const val YEAR_DIGITS = 4
