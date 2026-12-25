package ph.pdseasy

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.data.PdsDatabase
import ph.pdseasy.data.ProfileRepository

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class IntegrityTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test fun dataSurvivesClosingAndReopeningTheDatabaseFile() = runBlocking {
        val first = PdsDatabase.open(context)
        val id = ProfileRepository(first).create("Sample")
        ProfileRepository(first).save(sampleProfile(id))
        first.close()

        val second = PdsDatabase.open(context)
        assertEquals(sampleProfile(id), ProfileRepository(second).load(id))
        second.close()
    }

    @Test fun savingAndDeletingOneProfileLeavesTheOtherAlone() = runBlocking {
        val db = PdsDatabase.open(context)
        val repo = ProfileRepository(db)
        val a = repo.create("Sample")
        val b = repo.create("Sample")
        repo.save(sampleProfile(a))
        repo.save(sampleProfile(b))
        repo.save(sampleProfile(a).copy(references = emptyList(), specialSkillsAndHobbies = listOf("Z")))
        assertEquals(sampleProfile(b), repo.load(b))
        repo.delete(a)
        assertEquals(sampleProfile(b), repo.load(b))
        db.close()
    }
}
