package ph.pdseasy.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ph.pdseasy.PdsApp
import ph.pdseasy.data.AutoSaver
import ph.pdseasy.data.Photos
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

    /** The profile may have been renamed from the list since this editor was created. */
    fun refreshName() {
        viewModelScope.launch {
            val name = repository.load(id)?.profileName ?: return@launch
            profile = profile?.copy(profileName = name)
        }
    }

    fun edit(change: (Profile) -> Profile) {
        val old = profile ?: return
        val new = change(old)
        if (new == old) return
        profile = new
        saver.schedule(new)
    }

    fun flush() = saver.flush()

    /** The old photo file is deleted only after the profile that points to the new one is saved. */
    fun replacePhoto(context: Context, name: String?) {
        val old = profile?.photoPath
        edit { it.copy(photoPath = name) }
        val saving = flush()
        if (old != null) viewModelScope.launch {
            saving.join()
            if (saveState != SaveState.FAILED) Photos.file(context, old).delete()
        }
    }

    override fun onCleared() {
        flush()
    }
}
