package ph.pdseasy

import org.junit.Assert.*
import org.junit.Test
import ph.pdseasy.backup.Documents
import java.io.File

// The app must have no way to delete, rename or truncate a document in the user's storage.
class NoDeletionTest {
    private val sources = File("src/main/java").walk().filter { it.extension == "kt" }.toList()

    @Test fun noSourceFileCallsAnythingThatDeletesOrTruncatesADocument() {
        assertTrue(sources.size > 10)
        val forbidden = Regex(
            "deleteDocument|removeDocument|renameDocument|moveDocument|DocumentFile|openOutputStream|" +
                "[rR]esolver\\s*\\.\\s*delete|\"r?wt\"|\"w\"",
        )
        val found = sources.flatMap { file ->
            forbidden.findAll(file.readText()).map { "${file.name}: ${it.value}" }.toList()
        }
        assertEquals(emptyList<String>(), found)
    }

    @Test fun theStorageInterfaceOffersNoDeletion() {
        assertEquals(
            setOf("create", "list", "openEmpty", "read"),
            Documents::class.java.declaredMethods.filterNot { it.isSynthetic }.map { it.name }.toSet(),
        )
    }
}
