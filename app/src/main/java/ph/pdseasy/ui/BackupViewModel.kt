package ph.pdseasy.ui

import android.net.Uri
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
import ph.pdseasy.backup.AndroidDocuments
import ph.pdseasy.backup.BackupException
import ph.pdseasy.backup.Documents
import ph.pdseasy.backup.NotVerified
import ph.pdseasy.backup.OpenBackup
import ph.pdseasy.backup.PendingBackups
import ph.pdseasy.backup.PhotoIssue
import ph.pdseasy.backup.UnsafeDestination
import ph.pdseasy.backup.createNew
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface BackupState {
    data object Start : BackupState
    data class Working(val message: String) : BackupState
    /** The folder is chosen. No file exists yet. */
    data class NewPassword(val profiles: Int, val issues: List<PhotoIssue>, val folder: Uri) : BackupState
    data class OldPassword(val source: Uri, val error: String?) : BackupState
    data class Summary(val backup: OpenBackup) : BackupState
    data class Finished(val title: String, val message: String) : BackupState
}

/** Passwords are held only in memory, never in saved screen state. */
class BackupViewModel(
    private val app: PdsApp,
    private val pending: PendingBackups = app.pendingBackups,
) : ViewModel() {
    private val documents: Documents = AndroidDocuments(app.contentResolver)

    var state by mutableStateOf<BackupState>(BackupState.Start)
        private set
    /** Files that may be empty or incomplete, for the user to check. */
    var notices by mutableStateOf(emptyList<String>())
        private set

    init {
        cleanUp { sweep() }
    }

    private fun cleanUp(action: PendingBackups.() -> Unit) {
        viewModelScope.launch {
            notices = withContext(Dispatchers.IO) {
                pending.action()
                pending.notices()
            }
        }
    }

    fun dismissNotices() {
        cleanUp { dismissNotices() }
    }

    private fun work(message: String, block: suspend () -> BackupState) {
        if (state is BackupState.Working) return
        state = BackupState.Working(message)
        viewModelScope.launch {
            val next = try {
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
            notices = withContext(Dispatchers.IO) { pending.notices() }
            state = next
        }
    }

    /** Called with the folder the user picked, or null if cancelled. Nothing is created yet. */
    fun destinationChosen(folder: Uri?) {
        if (folder == null) return
        work("Reading your profiles…") {
            app.awaitPendingWrites()
            withContext(Dispatchers.IO) {
                try {
                    documents.list(folder.toString())
                } catch (e: Exception) {
                    return@withContext unusableFolder()
                }
                BackupState.NewPassword(app.repository.ids().size, app.backups.photoIssues(), folder)
            }
        }
    }

    /** Creates a new file in the chosen folder, encrypts into it, then checks it. The password is not kept. */
    fun save(password: String, leaveOut: Set<String>) {
        val step = state as? BackupState.NewPassword ?: return
        work("Encrypting and checking the backup…") {
            app.awaitPendingWrites()
            withContext(Dispatchers.IO) { write(step.folder.toString(), password, leaveOut) }
        }
    }

    private fun unusableFolder() = BackupState.Finished(
        "Choose another folder",
        "The app could not be sure it can safely create a new file there, so nothing was written.",
    )

    private suspend fun write(folder: String, secret: String, leaveOut: Set<String>): BackupState {
        @Suppress("DEPRECATION")
        val version = app.packageManager.getPackageInfo(app.packageName, 0).versionCode
        var name = newName()
        val ticket = try {
            pending.begin(name)
        } catch (e: Exception) {
            return BackupState.Finished("Not saved", "Free some storage space and try again. No file was created.")
        }
        var complete = false
        var notice: String? = null
        try {
            // Until the file is known to be new, a failure may or may not have left one behind.
            notice = PendingBackups.incomplete(name)
            val file = try {
                documents.createNew(folder, name)
            } catch (e: UnsafeDestination) {
                notice = null
                return unusableFolder()
            } catch (e: NotVerified) {
                name = e.name
                notice = PendingBackups.incomplete(name)
                return notSaved(notice)
            } catch (e: Exception) {
                return notSaved(notice)
            }
            name = file.name
            notice = PendingBackups.incomplete(name)
            try {
                pending.rename(ticket, name)
                val written = documents.openEmpty(file.uri).use {
                    val result = app.backups.write(it, secret, version, leaveOut)
                    it.flush()
                    it.fd.sync()
                    result
                }
                // Read back what the storage location kept, and check every part of it.
                val intact = documents.read(file.uri).use { app.backups.open(it, secret) }.use {
                    it.sha256.contentEquals(written.sha256) && it.items.size == written.profiles
                }
                if (!intact) return notSaved(notice)
                complete = true
                return BackupState.Finished(
                    "Backup complete",
                    "${written.profiles} profile(s) saved and checked as \"$name\". Keep a second copy away " +
                        "from this phone, and remember the password: it cannot be recovered.",
                )
            } catch (e: Exception) {
                return notSaved(notice)
            } catch (e: OutOfMemoryError) {
                return notSaved(notice)
            }
        } finally {
            pending.end(ticket, if (complete) null else notice)
        }
    }

    private fun notSaved(notice: String?) = BackupState.Finished("Not saved", notice.orEmpty())

    /** Unlikely to exist already: date, time and a random part. */
    private fun newName(): String {
        val time = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(Date())
        return "PDS-Backup-$time-${UUID.randomUUID().toString().take(6)}.pdsbak"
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
        state = BackupState.Start
    }
}
