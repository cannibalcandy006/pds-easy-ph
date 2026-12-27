package ph.pdseasy.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import ph.pdseasy.PdsApp

/** Three levels: profile list, a profile's sections, one section. */
@Composable
fun PdsNav(app: PdsApp) {
    var profileId by rememberSaveable { mutableStateOf<String?>(null) }
    var sectionName by rememberSaveable { mutableStateOf<String?>(null) }

    var backup by rememberSaveable { mutableStateOf(false) }

    val id = profileId
    if (backup) {
        BackupScreen(app, onBack = { backup = false })
        return
    }
    if (id == null) {
        ProfilesScreen(app, onOpen = { profileId = it }, onBackup = { backup = true })
        return
    }

    val editor = viewModel(key = id) { EditorViewModel(app, id) }
    LaunchedEffect(editor) { editor.refreshName() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { editor.flush() }
    DisposableEffect(editor) { onDispose { editor.flush() } }

    val section = sectionName?.let { Section.valueOf(it) }
    BackHandler { if (section != null) sectionName = null else profileId = null }

    if (section == null) {
        SectionMenuScreen(editor, onOpen = { sectionName = it.name }, onBack = { profileId = null })
    } else {
        SectionScreen(editor, section, onBack = { sectionName = null }, onOpen = { sectionName = it.name })
    }
}
