package ph.pdseasy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import ph.pdseasy.ui.sections.familySection
import ph.pdseasy.ui.sections.personalSection

@Composable
fun SectionScreen(editor: EditorViewModel, section: Section, onBack: () -> Unit, onOpen: (Section) -> Unit) {
    PdsScaffold(section.title, editor.saveState, onBack) { modifier ->
        val profile = editor.profile ?: return@PdsScaffold
        // A new scroll position and open entry for every section.
        key(section) {
            val open = rememberSaveable { mutableStateOf<String?>(null) }
            LazyColumn(
                modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (section) {
                    Section.PERSONAL -> personalSection(profile.personalInformation) { v ->
                        editor.edit { it.copy(personalInformation = v) }
                    }
                    Section.FAMILY -> familySection(profile.familyBackground, open) { v ->
                        editor.edit { it.copy(familyBackground = v) }
                    }
                    else -> item { Text("Not built yet.") }
                }
                Section.entries.getOrNull(section.ordinal + 1)?.let { next ->
                    item(key = "next") { Button(onClick = { onOpen(next) }) { Text("Next: ${next.title}") } }
                }
            }
        }
    }
}
