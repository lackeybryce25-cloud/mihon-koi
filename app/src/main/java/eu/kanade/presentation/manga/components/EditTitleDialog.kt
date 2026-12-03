package eu.kanade.presentation.manga.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun EditTitleDialog(
    title: String,
    onConfirm: (String) -> Unit,
    onReset: (() -> Unit)?,
    onDismissRequest: () -> Unit,
) {
    var newTitle by remember { mutableStateOf(title) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = stringResource(MR.strings.action_edit_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text(text = stringResource(MR.strings.title)) },
                )
                if (onReset != null) {
                    TextButton(
                        onClick = {
                            onReset()
                            onDismissRequest()
                        },
                    ) {
                        Text(text = stringResource(MR.strings.action_reset_to_source))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = newTitle.isNotBlank() && newTitle.trim() != title,
                onClick = {
                    onConfirm(newTitle)
                    onDismissRequest()
                },
            ) {
                Text(text = stringResource(MR.strings.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(MR.strings.action_cancel))
            }
        },
    )
}
