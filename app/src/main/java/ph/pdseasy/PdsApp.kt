package ph.pdseasy

import android.app.Application
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import ph.pdseasy.backup.AndroidDocuments
import ph.pdseasy.backup.BackupStore
import ph.pdseasy.backup.PendingBackups
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import ph.pdseasy.data.PdsDatabase
import ph.pdseasy.data.Photos
import ph.pdseasy.data.ProfileRepository

class PdsApp : Application() {
    /** Outlives screens, so a pending save still finishes. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val repository by lazy { ProfileRepository(PdsDatabase.open(this)) }
    val backups by lazy { BackupStore(repository, filesDir, cacheDir) }
    val pendingBackups by lazy { PendingBackups(filesDir, AndroidDocuments(contentResolver)) }

    /** Apart from [appScope]: a slow storage provider must not hold up saving or backup. */
    val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Left over if the app was closed during a restore. The copies in the cache are still encrypted.
        cacheDir.listFiles()?.filter { it.name.startsWith(BackupStore.CACHE_PREFIX) }?.forEach { it.delete() }
        if (File(filesDir, BackupStore.JOURNAL).exists()) appScope.launch(Dispatchers.IO) { backups.cleanUp() }
        // The empty file of a backup that was never finished.
        if (File(filesDir, PendingBackups.RECORD).exists()) cleanupScope.launch { pendingBackups.sweep() }
    }
}

/** Waits for saves, renames and deletes that are still running. */
suspend fun PdsApp.awaitPendingWrites() {
    appScope.coroutineContext.job.children.toList().joinAll()
}

suspend fun PdsApp.deleteProfile(id: String) {
    repository.delete(id)
    Photos.deleteAll(this, id)
}
