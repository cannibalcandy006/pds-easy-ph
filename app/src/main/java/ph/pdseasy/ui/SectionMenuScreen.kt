package ph.pdseasy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ph.pdseasy.data.SaveState
import ph.pdseasy.model.Review

@Composable
fun SectionMenuScreen(editor: EditorViewModel, onOpen: (Section) -> Unit, onBack: () -> Unit) {
    PdsScaffold(editor.profile?.profileName ?: "", editor.saveState, onBack) { modifier ->
        val notes = editor.profile?.let { Review.notes(it) }.orEmpty().groupBy { it.part.name }
        LazyColumn(
            modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Section.entries) { section ->
                Card(onClick = { onOpen(section) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(section.title, style = MaterialTheme.typography.titleMedium)
                        if (section != Section.REVIEW) {
                            val count = notes[section.name]?.size ?: 0
                            Text(if (count == 0) "Complete" else "$count to check", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdsScaffold(title: String, saveState: SaveState, onBack: () -> Unit, content: @Composable (Modifier) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 2, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = {
                    Text(
                        when (saveState) {
                            SaveState.SAVED -> "Saved"
                            SaveState.SAVING -> "Saving…"
                            SaveState.FAILED -> "Not saved"
                        },
                        Modifier.padding(end = 12.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (saveState == SaveState.FAILED) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        },
    ) { padding -> content(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) }
}
