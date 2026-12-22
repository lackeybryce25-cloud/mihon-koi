package eu.kanade.presentation.track

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.WheelTextPicker
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Asks for a score out of [scores], and for a diary line if there is one to write, once [title] is finished.
 *
 * @param scoreIndex the score it has now, or 0 for none, in which case the wheel starts in the middle.
 */
@Composable
fun FinishedTitleDialog(
    title: String,
    scores: List<String>,
    scoreIndex: Int,
    onSave: (scoreIndex: Int, diaryText: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val startIndex = scoreIndex.takeIf { it > 0 } ?: (scores.size / 2)
    var picked by rememberSaveable(title) { mutableIntStateOf(startIndex) }
    var diaryText by rememberSaveable(title) { mutableStateOf("") }

    AlertDialog(
        // A tap beside the dialog would lose what was written
        onDismissRequest = {},
        title = { Text(text = stringResource(MR.strings.finished_title, title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(text = stringResource(MR.strings.finished_message))
                WheelTextPicker(
                    items = scores,
                    startIndex = picked,
                    onSelectionChanged = { picked = it },
                )
                OutlinedTextField(
                    value = diaryText,
                    onValueChange = { diaryText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(MR.strings.finished_diary)) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(picked, diaryText.trim()) }) {
                Text(text = stringResource(MR.strings.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(MR.strings.finished_skip))
            }
        },
    )
}
