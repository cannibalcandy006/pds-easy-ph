package ph.pdseasy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import ph.pdseasy.model.Kind
import ph.pdseasy.model.NOT_APPLICABLE
import ph.pdseasy.model.Validation

/** One official field. The N/A button is only offered; nothing is filled in automatically. */
@Composable
fun Field(label: String, value: String?, onChange: (String?) -> Unit, kind: Kind = Kind.TEXT) {
    val problem = Validation.problem(kind, value)
    val isDate = kind == Kind.DATE || kind == Kind.DATE_OR_PRESENT
    val hint = when (kind) {
        Kind.DATE -> "dd/mm/yyyy"
        Kind.DATE_OR_PRESENT -> "dd/mm/yyyy, or Present"
        Kind.YEAR -> "yyyy"
        Kind.SALARY_GRADE -> "00-0"
        else -> null
    }
    val support = problem ?: hint
    // The cursor is tracked here so it can move to the end when slashes are added to a date.
    var input by remember { mutableStateOf(TextFieldValue(value ?: "")) }
    val shown = if (input.text == (value ?: "")) input
    else TextFieldValue(value ?: "", TextRange((value ?: "").length))
    OutlinedTextField(
        value = shown,
        onValueChange = { typed ->
            val text = if (isDate) Validation.formatDate(typed.text) else typed.text
            input = if (text == typed.text) typed else TextFieldValue(text, TextRange(text.length))
            if (text != (value ?: "")) onChange(text.ifEmpty { null })
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = problem != null,
        supportingText = support?.let { { Text(it) } },
        trailingIcon = if (value.isNullOrEmpty()) {
            { TextButton(onClick = { onChange(NOT_APPLICABLE) }) { Text(NOT_APPLICABLE) } }
        } else null,
        keyboardOptions = KeyboardOptions(
            capitalization = if (kind == Kind.TEXT) KeyboardCapitalization.Characters else KeyboardCapitalization.None,
            keyboardType = when (kind) {
                Kind.EMAIL -> KeyboardType.Email
                // DATE keeps the normal keyboard so that N/A, Present and "/" can be typed.
                else -> KeyboardType.Text
            },
        ),
    )
}

/** Single choice shown as chips. Tapping the selected chip clears the answer. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Choice(label: String?, options: List<T>, selected: T?, name: (T) -> String, onSelect: (T?) -> Unit) {
    Column {
        if (label != null) Text(label, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(if (option == selected) null else option) },
                    label = { Text(name(option)) },
                )
            }
        }
    }
}

@Composable
fun Heading(text: String) {
    Text(text, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
}
