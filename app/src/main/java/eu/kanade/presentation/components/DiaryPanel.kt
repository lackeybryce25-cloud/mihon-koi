package eu.kanade.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.nemo.DiaryEntry
import eu.kanade.presentation.util.formatChapterNumber
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import java.text.DateFormat
import java.util.Date

/**
 * The diary of one title: a box to write a new entry and the earlier entries below it, each with the date and the
 * chapter or episode the reader was at. [progressUnit] is the string that turns that number into words. The
 * caller keeps the [draft] so it survives switching tabs.
 */
@Composable
fun DiaryPanel(
    entries: List<DiaryEntry>,
    progressUnit: StringResource,
    draft: String,
    onDraftChange: (String) -> Unit,
    onAdd: (String) -> Unit,
    onEdit: (DiaryEntry, String) -> Unit,
    onDelete: (DiaryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editing by remember { mutableStateOf<DiaryEntry?>(null) }

    editing?.let { entry ->
        EditEntryDialog(
            entry = entry,
            onSave = { text ->
                onEdit(entry, text)
                editing = null
            },
            onDelete = {
                onDelete(entry)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = stringResource(MR.strings.diary_add_hint)) },
            minLines = 2,
        )
        Button(
            onClick = {
                onAdd(draft.trim())
                onDraftChange("")
            },
            modifier = Modifier.align(Alignment.End),
            enabled = draft.isNotBlank(),
        ) {
            Text(text = stringResource(MR.strings.diary_add))
        }

        if (entries.isEmpty()) {
            Text(
                text = stringResource(MR.strings.diary_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        entries.forEach { entry ->
            DiaryRow(entry = entry, progressUnit = progressUnit, onClick = { editing = entry })
        }
    }
}

@Composable
private fun DiaryRow(entry: DiaryEntry, progressUnit: StringResource, onClick: () -> Unit) {
    val progress = entry.progress
        ?.let { stringResource(progressUnit, formatChapterNumber(it)) }
        ?: stringResource(MR.strings.diary_not_started)
    val date = remember(entry.id) { DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(entry.id)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = "$progress · $date",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = entry.text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun EditEntryDialog(
    entry: DiaryEntry,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(entry.id) { mutableStateOf(entry.text) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(MR.strings.diary_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                )
                TextButton(onClick = onDelete) {
                    Text(text = stringResource(MR.strings.action_delete))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.trim()) }, enabled = text.isNotBlank()) {
                Text(text = stringResource(MR.strings.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    )
}
