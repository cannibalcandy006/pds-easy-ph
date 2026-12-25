package ph.pdseasy.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class SaveState { SAVED, SAVING, FAILED }

/**
 * Saves the newest value shortly after the last change. Writes never overlap, so an older value
 * cannot overwrite a newer one. Call only from one thread (the main thread in the app).
 */
class AutoSaver<T : Any>(
    private val scope: CoroutineScope,
    private val delayMillis: Long = 500,
    private val onState: (SaveState) -> Unit = {},
    private val save: suspend (T) -> Unit,
) {
    private var pending: T? = null
    private var timer: Job? = null
    private val writing = Mutex()

    fun schedule(value: T) {
        pending = value
        onState(SaveState.SAVING)
        timer?.cancel()
        timer = scope.launch {
            delay(delayMillis)
            flush()
        }
    }

    /** Writes any pending value now, in [scope] so that leaving a screen cannot cancel it. */
    fun flush(): Job = scope.launch {
        writing.withLock {
            val value = pending ?: return@withLock
            pending = null
            try {
                save(value)
                if (pending == null) onState(SaveState.SAVED)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (pending == null) pending = value
                onState(SaveState.FAILED)
            }
        }
    }
}
