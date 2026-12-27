package ph.pdseasy.ui

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ph.pdseasy.PdsApp
import ph.pdseasy.backup.BackupContainer
import ph.pdseasy.backup.Match
import ph.pdseasy.backup.OpenBackup
import ph.pdseasy.backup.PhotoIssue
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(app: PdsApp, onBack: () -> Unit) {
    val model = viewModel(key = "backup") { BackupViewModel(app) }
    val state = model.state
    val profiles by remember { app.repository.summaries() }.collectAsStateWithLifecycle(emptyList())

    // No screenshots or recent-apps preview of passwords and names.
    val window = (LocalContext.current as? Activity)?.window
    DisposableEffect(window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    val chooseFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
        model.destinationChosen(it)
    }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { model.chooseSource(it) }

    fun back() {
        if (state is BackupState.Working) return
        val leave = state == BackupState.Start
        model.reset()
        if (leave) onBack()
    }
    BackHandler { back() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Back up / Restore") },
                navigationIcon = { TextButton(onClick = ::back) { Text("Back") } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state) {
                BackupState.Start -> {
                    Text("A backup is one password-protected file with all your profiles and photos.")
                    Text(
                        if (profiles.isEmpty()) "There are no profiles to back up yet."
                        else "${profiles.size} profile(s) will be backed up. First choose a folder. The app creates a new " +
                            "file there. If Android will not let you pick Download, make or pick a folder inside it.",
                    )
                    Button(
                        onClick = { chooseFolder.launch(null) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = profiles.isNotEmpty(),
                    ) { Text("Create backup") }
                    OutlinedButton(onClick = { openFile.launch(arrayOf("*/*")) }, Modifier.fillMaxWidth()) {
                        Text("Restore backup")
                    }
                    Text("Restoring only adds profiles. It never replaces or deletes one.")
                    if (model.notices.isNotEmpty()) {
                        model.notices.forEach { Text(it, color = MaterialTheme.colorScheme.error) }
                        TextButton(onClick = { model.dismissNotices() }) { Text("OK") }
                    }
                }
                is BackupState.Working -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text(state.message)
                    Text("Keep the app open.")
                }
                is BackupState.NewPassword -> key(state.folder) {
                    NewPasswordStep(state.profiles, state.issues, model::save)
                }
                is BackupState.OldPassword -> key(state) {
                    OldPasswordStep(state.error) { model.openBackup(state.source, it) }
                }
                is BackupState.Summary -> SummaryStep(state.backup) { model.restore(state.backup, it) }
                is BackupState.Finished -> {
                    Text(state.title, style = MaterialTheme.typography.titleLarge)
                    Text(state.message)
                    Button(onClick = { model.reset() }) { Text("Done") }
                }
            }
        }
    }
}

@Composable
private fun CheckRow(checked: Boolean, label: String, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.padding(vertical = 8.dp))
    }
}

@Composable
private fun PasswordField(value: String, label: String, visible: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, onChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun NewPasswordStep(
    profiles: Int,
    issues: List<PhotoIssue>,
    onDone: (password: String, withoutPhotos: Set<String>) -> Unit,
) {
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var accepted by remember { mutableStateOf(false) }
    var understood by remember { mutableStateOf(false) }

    if (profiles == 0) {
        Text("There are no profiles to back up yet.")
        return
    }
    Text("$profiles profile(s) will be backed up.")
    if (issues.isNotEmpty()) {
        issues.forEach {
            Text("${it.profileName}: the photo is ${if (it.tooLarge) "larger than 20 MB" else "missing"}.")
        }
        CheckRow(accepted, "Back up without these photos") { accepted = it }
    }
    Text(
        "Create a password of at least ${BackupContainer.MIN_PASSWORD_LENGTH} characters. Several unrelated words " +
            "work well. Write it down and keep it somewhere safe. There is no reset or recovery: if you forget it, " +
            "this backup can never be opened, not even by the app's developer.",
    )
    PasswordField(first, "Backup password", visible) { first = it }
    PasswordField(second, "Type it again", visible) { second = it }
    CheckRow(visible, "Show password") { visible = it }
    if (second.isNotEmpty() && first != second) Text("The passwords do not match.", color = MaterialTheme.colorScheme.error)
    CheckRow(understood, "I understand a forgotten password cannot be recovered") { understood = it }
    Text(
        "If you save to a cloud folder, that app may upload the encrypted file later. This app has no internet " +
            "access and cannot tell whether an upload finished.",
    )
    Button(
        onClick = { onDone(first, issues.map { it.profileId }.toSet()) },
        enabled = BackupContainer.isLongEnough(first) && first == second && understood &&
            (issues.isEmpty() || accepted),
    ) { Text("Save backup") }
}

@Composable
private fun OldPasswordStep(error: String?, onDone: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    Text("Enter the password of this backup.")
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    PasswordField(password, "Backup password", visible) { password = it }
    CheckRow(visible, "Show password") { visible = it }
    Button(onClick = { onDone(password) }, enabled = password.isNotEmpty()) { Text("Open backup") }
}

@Composable
private fun SummaryStep(backup: OpenBackup, onRestore: (Set<String>) -> Unit) {
    var selected by remember(backup) {
        mutableStateOf(backup.items.filter { it.match != Match.IDENTICAL }.map { it.id }.toSet())
    }
    val dates = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    Text("Backup made ${dates.format(Date(backup.createdAt))}. Choose the profiles to restore.")
    backup.items.forEach { item ->
        val status = when (item.match) {
            Match.NEW -> "New"
            Match.IDENTICAL -> "Already on this phone (identical)"
            Match.DIFFERENT -> "Different version on this phone: will be added as a copy"
        }
        val photo = if (item.hasPhoto) "with photo" else "no photo"
        CheckRow(
            item.id in selected,
            "${item.name}\n$status\nUpdated ${dates.format(Date(item.updatedAt))}, $photo",
        ) { on -> selected = if (on) selected + item.id else selected - item.id }
    }
    Button(onClick = { onRestore(selected) }, enabled = selected.isNotEmpty()) { Text("Restore") }
}
