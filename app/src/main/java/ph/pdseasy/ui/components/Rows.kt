package ph.pdseasy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A repeated official table. One entry is open at a time, so long lists stay usable on small screens.
 * Entries stay in form order and can be moved up or down.
 */
fun <T> LazyListScope.entries(
    key: String,
    list: List<T>,
    open: MutableState<String?>,
    limit: Int,
    addLabel: String,
    new: () -> T,
    summary: (T) -> String,
    onChange: (List<T>) -> Unit,
    canAdd: Boolean = list.size < limit,
    editor: @androidx.compose.runtime.Composable ColumnScope.(T, (T) -> Unit) -> Unit,
) {
    items(list.size, key = { "$key-$it" }) { i ->
        val item = list[i]
        val id = "$key-$i"
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}. ${summary(item)}", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = { open.value = if (open.value == id) null else id }) {
                        Text(if (open.value == id) "Close" else "Edit")
                    }
                }
                if (open.value == id) {
                    editor(item) { changed -> onChange(list.toMutableList().also { it[i] = changed }) }
                    Row {
                        fun move(to: Int) {
                            onChange(list.toMutableList().also { it.add(to, it.removeAt(i)) })
                            open.value = "$key-$to"
                        }
                        TextButton(onClick = { move(i - 1) }, enabled = i > 0) { Text("Move up") }
                        TextButton(onClick = { move(i + 1) }, enabled = i < list.lastIndex) { Text("Move down") }
                        Spacer(Modifier.weight(1f))
                        var confirming by remember { mutableStateOf(false) }
                        TextButton(onClick = { confirming = true }) { Text("Remove") }
                        if (confirming) {
                            Confirm("Remove this entry?", summary(item), "Remove entry", { confirming = false }) {
                                open.value = null
                                onChange(list.filterIndexed { n, _ -> n != i })
                            }
                        }
                    }
                }
            }
        }
    }
    item(key = "$key-add") {
        Column {
            OutlinedButton(
                onClick = {
                    onChange(list + new())
                    open.value = "$key-${list.size}"
                },
                enabled = canAdd,
            ) { Text(addLabel) }
            if (!canAdd) {
                Text(
                    "The official form has no more rows.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
