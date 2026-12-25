package ph.pdseasy.ui.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ph.pdseasy.model.Profile
import ph.pdseasy.model.Review
import ph.pdseasy.ui.EditorViewModel
import ph.pdseasy.ui.Section

fun LazyListScope.reviewSection(editor: EditorViewModel, profile: Profile, onOpen: (Section) -> Unit) {
    val notes = Review.notes(profile)
    item { DateAccomplished(profile.dateAccomplished) { v -> editor.edit { it.copy(dateAccomplished = v) } } }
    item {
        Text(
            if (notes.isEmpty()) "Nothing left to check." else "${notes.size} items to check. Your draft is saved either way.",
            style = MaterialTheme.typography.titleMedium,
        )
    }
    item { Text("Excel and PDF export are not available yet.", style = MaterialTheme.typography.bodySmall) }
    notes.groupBy { it.part }.forEach { (part, list) ->
        val section = Section.valueOf(part.name)
        item(key = "r-${part.name}") {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(section.title, style = MaterialTheme.typography.titleSmall)
                    list.forEach { Text(it.message, style = MaterialTheme.typography.bodySmall) }
                    TextButton(onClick = { onOpen(section) }) { Text("Open section") }
                }
            }
        }
    }
}
