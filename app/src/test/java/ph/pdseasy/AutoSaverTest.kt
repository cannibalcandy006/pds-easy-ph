package ph.pdseasy

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import ph.pdseasy.data.AutoSaver
import ph.pdseasy.data.SaveState

@OptIn(ExperimentalCoroutinesApi::class)
class AutoSaverTest {
    @Test fun quickChangesAreSavedOnceWithTheNewestValue() = runTest {
        val saved = mutableListOf<String>()
        val saver = AutoSaver<String>(this) { saved += it }
        saver.schedule("a")
        saver.schedule("ab")
        advanceUntilIdle()
        assertEquals(listOf("ab"), saved)
    }

    @Test fun flushSavesImmediately() = runTest {
        val saved = mutableListOf<String>()
        val saver = AutoSaver<String>(this, delayMillis = 10_000) { saved += it }
        saver.schedule("a")
        saver.flush().join()
        assertEquals(listOf("a"), saved)
    }

    @Test fun failureIsReportedAndRetriedOnNextFlush() = runTest {
        var fail = true
        val saved = mutableListOf<String>()
        var state = SaveState.SAVED
        val saver = AutoSaver<String>(this, onState = { state = it }) { if (fail) error("disk") else saved += it }
        saver.schedule("a")
        advanceUntilIdle()
        assertEquals(SaveState.FAILED, state)
        fail = false
        saver.flush().join()
        assertEquals(listOf("a"), saved)
        assertEquals(SaveState.SAVED, state)
    }
}
