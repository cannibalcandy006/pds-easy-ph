package ph.pdseasy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ph.pdseasy.PdsApp
import ph.pdseasy.R
import ph.pdseasy.data.ProfileSummary
import ph.pdseasy.deleteProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesScreen(app: PdsApp, onOpen: (String) -> Unit, onBackup: () -> Unit) {
    val profiles by remember { app.repository.summaries() }.collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    var adding by rememberSaveable { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<ProfileSummary?>(null) }
    var deleting by remember { mutableStateOf<ProfileSummary?>(null) }
    val version = remember { app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty() }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = { adding = true }) { Text("New profile") } },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { Text(stringResource(R.string.home_note), style = MaterialTheme.typography.bodyMedium) }
            item { Text("Test version $version. Use fictional information only.", style = MaterialTheme.typography.bodySmall) }
            item {
                Column {
                    Text("Your profiles are only on this phone. Keep a backup.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = onBackup) { Text("Back up / Restore") }
                }
            }
            if (profiles.isEmpty()) item { Text(stringResource(R.string.home_empty)) }
            items(profiles, key = { it.id }) { p ->
                Card(onClick = { onOpen(p.id) }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(p.profileName, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { renaming = p }) { Text("Rename") }
                        TextButton(onClick = { deleting = p }) { Text("Delete") }
                    }
                }
            }
        }
    }

    if (adding) {
        NameDialog("New profile", "", onDismiss = { adding = false }) { name ->
            adding = false
            scope.launch { onOpen(app.repository.create(name)) }
        }
    }
    renaming?.let { p ->
        NameDialog("Rename profile", p.profileName, onDismiss = { renaming = null }) { name ->
            renaming = null
            app.appScope.launch { app.repository.rename(p.id, name) }
        }
    }
    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${p.profileName}?") },
            text = { Text("All information in this profile will be removed from this phone. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    app.appScope.launch { app.deleteProfile(p.id) }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(name, { name = it }, label = { Text("Profile name") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { onConfirm(name.trim()) }, enabled = name.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
