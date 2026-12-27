package ph.pdseasy

import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.backup.AndroidDocuments
import ph.pdseasy.backup.NotVerified
import ph.pdseasy.backup.UnsafeDestination
import ph.pdseasy.backup.createNew
import java.io.File

// Which destinations may be written to, through the real calls to a storage provider.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class SafeDestinationTest {
    @get:Rule val temporary = TemporaryFolder()
    private val folder by lazy { temporary.newFolder("chosen") }
    private val provider by lazy { FolderProvider.register(folder) }
    private val documents by lazy {
        AndroidDocuments(ApplicationProvider.getApplicationContext<android.app.Application>().contentResolver)
    }
    private val tree = TREE.toString()

    private fun existing(name: String = "old.pdsbak", content: String = "an earlier backup") =
        File(folder, name).apply { writeText(content) }

    @After fun nothingWasDeleted() = assertTrue(provider.deletions.isEmpty())

    private fun create(name: String = "new.pdsbak") = documents.createNew(tree, name)

    private inline fun <reified T : Exception> rejected(block: () -> Unit) {
        try {
            block()
            fail("Accepted")
        } catch (e: Exception) {
            if (e !is T) throw e
        }
        assertTrue(provider.writeModes.isEmpty())
    }

    @Test fun aNewFileIsAcceptedAndOpenedForAppendingOnly() {
        val other = existing()
        provider
        val file = create()
        documents.openEmpty(file.uri).use { it.write("content".toByteArray()) }
        assertEquals("new.pdsbak", file.name)
        assertEquals("content", documents.read(file.uri).use { it.reader().readText() })
        assertEquals(listOf("wa"), provider.writeModes)
        assertEquals("an earlier backup", other.readText())
    }

    @Test fun aNameAlreadyInTheFolderIsRejectedBeforeCreating() {
        val old = existing(content = "")
        provider
        rejected<UnsafeDestination> { create("OLD.pdsbak") }
        assertTrue(provider.created.isEmpty())
        assertEquals(0, old.length())
    }

    @Test fun anExistingEmptyFileHandedBackIsRejected() {
        val old = existing(content = "")
        provider.returnExisting = old.name
        rejected<NotVerified> { create() }
        assertTrue(old.exists())
    }

    @Test fun anExistingFileWithContentHandedBackIsRejected() {
        val old = existing()
        provider.returnExisting = old.name
        rejected<NotVerified> { create() }
        assertEquals("an earlier backup", old.readText())
    }

    @Test fun aCreatedFileReportingAnExistingNameIsRejected() {
        existing()
        provider.reportedName = "old.pdsbak"
        rejected<NotVerified> { create() }
    }

    @Test fun aCreatedFileThatIsNotEmptyIsRejected() {
        provider.contentAtCreate = "not ours"
        rejected<NotVerified> { create() }
        assertEquals("not ours", File(folder, "new.pdsbak").readText())
    }

    @Test fun anUnknownSizeIsRejected() {
        provider.reportsSize = false
        rejected<NotVerified> { create() }
    }

    @Test fun contentFoundOnOpeningStopsTheWrite() {
        val file = run { provider; create() }
        provider.contentAtOpen = "arrived late"
        try {
            documents.openEmpty(file.uri)
            fail("Accepted")
        } catch (e: UnsafeDestination) {
            assertEquals("arrived late", File(folder, "new.pdsbak").readText())
        }
    }

    @Test fun aNullOrForeignResultReportsTheRequestedName() {
        fun requested(setUp: FolderProvider.() -> Unit) {
            provider.apply {
                returnNothing = false
                returnedAuthority = null
                setUp()
            }
            val name = if (provider.returnNothing) "a.pdsbak" else "b.pdsbak"
            try {
                create(name)
                fail("Accepted")
            } catch (e: NotVerified) {
                assertEquals(name, e.name)
            }
        }
        requested { returnNothing = true }
        requested { returnedAuthority = "somewhere.else" }
        assertTrue(provider.writeModes.isEmpty())
    }

    private fun unlistable(setUp: FolderProvider.() -> Unit) {
        provider.apply {
            supportsCreate = true
            listFails = false
            stillLoading = false
            listError = null
            setUp()
        }
        try {
            create()
            fail("Accepted")
        } catch (e: UnsafeDestination) {
            assertTrue(provider.created.isEmpty())
        }
    }

    @Test fun aFolderThatCannotBeFullyCheckedGetsNoFile() {
        unlistable { supportsCreate = false }
        unlistable { listFails = true }
        unlistable { stillLoading = true }
        unlistable { listError = "offline" }
    }
}
