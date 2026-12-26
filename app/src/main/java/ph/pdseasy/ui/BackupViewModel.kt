package ph.pdseasy.ui

import android.net.Uri
import android.provider.DocumentsContract
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ph.pdseasy.PdsApp
import ph.pdseasy.awaitPendingWrites
import ph.pdseasy.backup.BackupException
import ph.pdseasy.backup.OpenBackup
import ph.pdseasy.backup.PhotoIssue

sealed interface BackupState {
    data object Start : BackupState
    data class Working(val message: String) : BackupState
    /** The file is already chosen, and still empty. */
    data class NewPassword(val profiles: Int, val issues: List<PhotoIssue>, val destination: Uri) : BackupState
    data class OldPassword(val source: Uri, val error: String?) : BackupState
    data class Summary(val backup: OpenBackup) : BackupState
    data class Finished(val title: String, val message: String) : BackupState
}

/** Passwords are held only in memory, never in saved screen state. */
class BackupViewModel(private val app: PdsApp) : ViewModel() {
    var state by mutableStateOf<BackupState>(BackupState.Start)
        private set

    private fun work(message: String, block: suspend () -> BackupState) {
        if (state is BackupState.Working) return
        state = BackupState.Working(message)
        viewModelScope.launch {
            state = try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: BackupException) {
                BackupState.Finished("Not completed", e.problem.message)
            } catch (e: Exception) {
                BackupState.Finished("Not completed", "The file could not be read or written. Try another location.")
            } catch (e: OutOfMemoryError) {
                BackupState.Finished("Not completed", "This phone ran out of memory. Close other apps and try again.")
            }
        }
    }

    /** Called with the file the picker created, or null if the user cancelled. The password is asked for next. */
    fun destinationChosen(destination: Uri?) {
        if (destination == null) return
        work("Reading your profiles…") {
            app.awaitPendingWrites()
            withContext(Dispatchers.IO) {
                try {
                    if (!isEmpty(destination)) {
                        hasContent()
                    } else {
                        BackupState.NewPassword(app.repository.ids().size, app.backups.photoIssues(), destination)
                    }
                } catch (e: Exception) {
                    discardIfEmpty(destination)
                    throw e
                }
            }
        }
    }

    /** Encrypts into the chosen file, then checks it. The password is not kept. */
    fun save(password: String, leaveOut: Set<String>) {
        val step = state as? BackupState.NewPassword ?: return
        work("Encrypting and checking the backup…") {
            app.awaitPendingWrites()
            withContext(Dispatchers.IO) { write(step.destination, password, leaveOut) }
        }
    }

    private fun hasContent() =
        BackupState.Finished("Not saved", "That file already has content. Choose a new file name.")

    private suspend fun write(destination: Uri, secret: String, leaveOut: Set<String>): BackupState {
        val resolver = app.contentResolver
        // Never write over an existing file: a failure would destroy an earlier backup.
        if (!isEmpty(destination)) return hasContent()
        var complete = false
        try {
            @Suppress("DEPRECATION")
            val version = app.packageManager.getPackageInfo(app.packageName, 0).versionCode
            val written = checkNotNull(resolver.openOutputStream(destination, "wt")).use {
                app.backups.write(it, secret, version, leaveOut)
            }
            // Read back what the storage location kept, and check every part of it.
            val intact = try {
                checkNotNull(resolver.openInputStream(destination)).use { app.backups.open(it, secret) }.use {
                    it.sha256.contentEquals(written.sha256) && it.items.size == written.profiles
                }
            } catch (e: BackupException) {
                false
            }
            if (!intact) {
                return BackupState.Finished(
                    "Not saved", "The saved file did not pass its check. Try another location.",
                )
            }
            complete = true
            return BackupState.Finished(
                "Backup complete",
                "${written.profiles} profile(s) saved and checked. Keep a second copy away from this phone, " +
                    "and remember the password: it cannot be recovered.",
            )
        } finally {
            if (!complete) runCatching { DocumentsContract.deleteDocument(resolver, destination) }
        }
    }

    private fun isEmpty(file: Uri) =
        checkNotNull(app.contentResolver.openInputStream(file)).use { it.read() == -1 }

    /** Removes the file the picker created, but only while it is still empty. */
    private fun discardIfEmpty(file: Uri) {
        runCatching { if (isEmpty(file)) DocumentsContract.deleteDocument(app.contentResolver, file) }
    }

    fun chooseSource(source: Uri?) {
        if (source != null) state = BackupState.OldPassword(source, null)
    }

    fun openBackup(source: Uri, secret: String) = work("Checking the backup…") {
        withContext(Dispatchers.IO) {
            try {
                checkNotNull(app.contentResolver.openInputStream(source)).use {
                    BackupState.Summary(app.backups.open(it, secret))
                }
            } catch (e: BackupException) {
                BackupState.OldPassword(source, e.problem.message)
            }
        }
    }

    fun restore(backup: OpenBackup, selected: Set<String>) = work("Restoring…") {
        app.awaitPendingWrites()
        withContext(Dispatchers.IO) {
            val result = try {
                backup.use { app.backups.restore(it, selected) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // A restore is all or nothing, so a failure added nothing.
                return@withContext BackupState.Finished(
                    "Restore failed", "Nothing was added. Check free storage space and try again.",
                )
            }
            val skipped = if (result.skipped.isEmpty()) "" else "\n\nSkipped: ${result.skipped.joinToString()}"
            BackupState.Finished(
                "Restore complete",
                "Added: ${result.added.joinToString()}$skipped\n\nProfiles already on this phone were not changed.",
            )
        }
    }

    /** Back to the first step. Does nothing while work is running. */
    fun reset() {
        val current = state
        if (current is BackupState.Working) return
        if (current is BackupState.Summary) current.backup.close()
        if (current is BackupState.NewPassword) discardIfEmpty(current.destination)
        state = BackupState.Start
    }
}
