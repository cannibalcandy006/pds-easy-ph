package ph.pdseasy

import android.app.Application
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
}

suspend fun PdsApp.deleteProfile(id: String) {
    repository.delete(id)
    Photos.deleteAll(this, id)
}
