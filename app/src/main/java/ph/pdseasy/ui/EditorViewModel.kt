package ph.pdseasy.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ph.pdseasy.PdsApp
import ph.pdseasy.data.AutoSaver
import ph.pdseasy.data.SaveState
import ph.pdseasy.model.Profile

/** Holds the profile being edited. Every change is saved automatically. */
class EditorViewModel(app: PdsApp, private val id: String) : ViewModel() {
    private val repository = app.repository

    // Compose state (not a Flow) so text field cursors stay in place while typing.
    var profile by mutableStateOf<Profile?>(null)
        private set
    var saveState by mutableStateOf(SaveState.SAVED)
        private set

    private val saver = AutoSaver<Profile>(app.appScope, onState = { saveState = it }) { repository.save(it) }

    init {
        viewModelScope.launch { profile = repository.load(id) }
    }

    fun edit(change: (Profile) -> Profile) {
        val old = profile ?: return
        val new = change(old)
        if (new == old) return
        profile = new
        saver.schedule(new)
    }

    fun flush() {
        saver.flush()
    }

    override fun onCleared() = flush()
}
