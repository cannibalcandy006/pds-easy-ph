package ph.pdseasy.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun SectionScreen(editor: EditorViewModel, section: Section, onBack: () -> Unit, onOpen: (Section) -> Unit) {
    PdsScaffold(section.title, editor.saveState, onBack) { modifier ->
        Text("Not built yet.", modifier.padding(16.dp))
    }
}
