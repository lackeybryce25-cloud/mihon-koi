package eu.kanade.presentation.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.tachiyomi.ui.reader.model.ReaderChapter
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.secondaryItemAlpha

/** Every chapter the reader can open, in reading order, opened at the one being read. */
@Composable
fun ReaderChapterListDialog(
    chapters: List<ReaderChapter>,
    currentChapterId: Long?,
    onClickChapter: (ReaderChapter) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val currentIndex = chapters.indexOfFirst { it.chapter.id == currentChapterId }.coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentIndex)

    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text(
                text = stringResource(MR.strings.chapters),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.heightIn(max = 480.dp),
            ) {
                items(chapters, key = { it.chapter.id }) { readerChapter ->
                    val chapter = readerChapter.chapter
                    val isCurrent = chapter.id == currentChapterId
                    val nameColor = if (isCurrent) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onClickChapter(readerChapter) }
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                            .then(if (chapter.read && !isCurrent) Modifier.secondaryItemAlpha() else Modifier),
                    ) {
                        Text(
                            text = chapter.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = nameColor,
                        )
                        chapter.scanlator?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
