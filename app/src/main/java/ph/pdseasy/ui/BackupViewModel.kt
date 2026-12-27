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
import ph.pdseasy.backup.OpenBackup
import ph.pdseasy.backup.PendingBackups
import ph.pdseasy.backup.PhotoIssue
import ph.pdseasy.backup.UnsafeDestination
import ph.pdseasy.backup.createNew
import java.io.OutputStream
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
        val shown = notices
        cleanUp { dismissNotices(shown) }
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
        "The app could not be sure it can safely create a new file there, so no backup data was written. " +
            "Existing files were left untouched.",
    )

    private suspend fun write(folder: String, secret: String, leaveOut: Set<String>): BackupState {
        @Suppress("DEPRECATION")
        val version = app.packageManager.getPackageInfo(app.packageName, 0).versionCode
        val requested = newName()
        val ticket = try {
            pending.begin(requested)
        } catch (e: Exception) {
            return BackupState.Finished("Not saved", "Free some storage space and try again. No file was created.")
        }
        // What the user is still told afterwards. Removal is only mentioned once writing has started.
        var notice: String? = PendingBackups.unconfirmed(requested)
        try {
            val file = try {
                documents.createNew(folder, requested)
            } catch (e: UnsafeDestination) {
                notice = null
                return unusableFolder()
            } catch (e: Exception) {
                return notSaved(notice)
            }
            notice = PendingBackups.untouched(file.name)
            try {
                val written = documents.openEmpty(file.uri).use {
                    pending.writing(ticket, file.name)
                    notice = PendingBackups.incomplete(file.name)
                    val output = WriteTracker(it)
                    val result = try {
                        app.backups.write(output, secret, version, leaveOut)
                    } catch (e: Throwable) {
                        // Some failures, such as a missing photo, happen before the first byte.
                        if (!output.attempted) notice = PendingBackups.untouched(file.name)
                        throw e
                    }
                    output.flush()
                    it.fd.sync()
                    result
                }
                // Read back what the storage app returns, and check every part of it.
                val intact = documents.read(file.uri).use { app.backups.open(it, secret) }.use {
                    it.sha256.contentEquals(written.sha256) && it.items.size == written.profiles
                }
                if (!intact) return notSaved(notice)
                notice = null
                return BackupState.Finished(
                    "Backup file checked",
                    "${written.profiles} profile(s) saved as \"${file.name}\". The app read the file back and it " +
                        "passed the check. This does not mean a cloud upload has finished: if the folder belongs " +
                        "to a cloud app, check there. Keep a second copy away from this phone. If you forget the " +
                        "password, this backup cannot be opened.",
                )
            } catch (e: Exception) {
                return notSaved(notice)
            } catch (e: OutOfMemoryError) {
                return notSaved(notice)
            }
        } finally {
            pending.end(ticket, notice)
        }
    }

    private fun notSaved(notice: String?) = BackupState.Finished("Not saved", notice.orEmpty())

    /** Notes whether anything was handed to the file, even by a write that then failed. */
    private class WriteTracker(private val out: OutputStream) : OutputStream() {
        var attempted = false
            private set

        override fun write(b: Int) {
            attempted = true
            out.write(b)
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            attempted = true
            out.write(b, off, len)
        }

        override fun flush() = out.flush()
    }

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
