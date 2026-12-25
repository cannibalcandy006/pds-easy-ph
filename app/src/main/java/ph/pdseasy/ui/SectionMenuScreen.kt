package ph.pdseasy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ph.pdseasy.data.SaveState

@Composable
fun SectionMenuScreen(editor: EditorViewModel, onOpen: (Section) -> Unit, onBack: () -> Unit) {
    PdsScaffold(editor.profile?.profileName ?: "", editor.saveState, onBack) { modifier ->
        LazyColumn(
            modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Section.entries) { section ->
                Card(onClick = { onOpen(section) }, modifier = Modifier.fillMaxWidth()) {
                    Text(section.title, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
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
