package eu.kanade.presentation.manga

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.domain.nemo.DiaryEntry
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.DiaryPanel
import eu.kanade.presentation.manga.components.MangaNotesTextArea
import eu.kanade.tachiyomi.ui.manga.notes.MangaNotesViewModel
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun MangaNotesScreen(
    state: MangaNotesViewModel.State,
    navigateUp: () -> Unit,
    onUpdate: (String) -> Unit,
    onAddEntry: (String) -> Unit,
    onEditEntry: (DiaryEntry, String) -> Unit,
    onDeleteEntry: (DiaryEntry) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(NOTES_TAB) }
    // Kept here, not in the diary, so a half written entry survives a look at the notes
    var draft by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = { topBarScrollBehavior ->
            AppBar(
                titleContent = {
                    AppBarTitle(
                        title = stringResource(MR.strings.action_edit_notes),
                        subtitle = state.manga.title,
                    )
                },
                navigateUp = navigateUp,
                scrollBehavior = topBarScrollBehavior,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
                .imePadding(),
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == NOTES_TAB,
                    onClick = { selectedTab = NOTES_TAB },
                    text = { Text(text = stringResource(MR.strings.diary_tab_notes)) },
                )
                Tab(
                    selected = selectedTab == DIARY_TAB,
                    onClick = { selectedTab = DIARY_TAB },
                    text = { Text(text = stringResource(MR.strings.diary_tab_diary)) },
                )
            }

            if (selectedTab == NOTES_TAB) {
                MangaNotesTextArea(state = state, onUpdate = onUpdate)
            } else {
                DiaryPanel(
                    entries = state.diary,
                    progressUnit = MR.strings.diary_progress_chapter,
                    draft = draft,
                    onDraftChange = { draft = it },
                    onAdd = onAddEntry,
                    onEdit = onEditEntry,
                    onDelete = onDeleteEntry,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                )
            }
        }
    }
}

private const val NOTES_TAB = 0
private const val DIARY_TAB = 1
