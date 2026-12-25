package ph.pdseasy

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.data.PdsDatabase
import ph.pdseasy.data.ProfileRepository
import ph.pdseasy.model.*

// Sample values are fictional.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ProfileRepositoryTest {
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(), PdsDatabase::class.java,
    ).allowMainThreadQueries().build()
    private val repo = ProfileRepository(db)

    @After fun close() = db.close()

    @Test fun everyPartOfAProfileSurvivesSaveAndLoad() = runBlocking {
        val id = repo.create("Sample")
        val full = sampleProfile(id)
        repo.save(full)
        assertEquals(full, repo.load(id))
    }

    @Test fun emptyProfileAndEmptyRowsSurvive() = runBlocking {
        val id = repo.create("Empty")
        val p = repo.load(id)!!
        assertEquals(Profile(id, "Empty"), p)
        val withRow = p.copy(familyBackground = FamilyBackground(children = listOf(Child())))
        repo.save(withRow)
        assertEquals(withRow, repo.load(id))
    }

    @Test fun saveKeepsTheNewNameAfterRename() = runBlocking {
        val id = repo.create("Old")
        val stale = repo.load(id)!!
        repo.rename(id, "New")
        repo.save(stale)
        assertEquals("New", repo.load(id)!!.profileName)
    }

    @Test fun profilesAreSeparateAndDeleteRemovesRows() = runBlocking {
        val a = repo.create("A")
        val b = repo.create("B")
        repo.save(sampleProfile(a).copy(profileName = "A"))
        repo.delete(a)
        repo.save(sampleProfile(a)) // a late autosave must not bring it back
        assertNull(repo.load(a))
        assertTrue(db.profiles().childRows(a).isEmpty())
        assertEquals(listOf(b), repo.summaries().first().map { it.id })
    }
}
