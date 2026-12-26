package ph.pdseasy

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract.Document
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ph.pdseasy.backup.AndroidDocuments
import java.io.File

/** One document, answering the calls Android makes to a real storage provider. */
class OneDocumentProvider : ContentProvider() {
    var file: File? = null
    var refuse = false

    override fun onCreate() = true
    override fun getType(uri: Uri) = "application/octet-stream"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, args: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<out String>?) = 0

    override fun query(uri: Uri, columns: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor {
        val cursor = MatrixCursor(columns!!.map { it }.toTypedArray())
        file?.takeIf { it.exists() }?.let { f ->
            cursor.addRow(
                columns!!.map {
                    when (it) {
                        Document.COLUMN_DISPLAY_NAME -> f.name
                        Document.COLUMN_SIZE -> f.length()
                        Document.COLUMN_LAST_MODIFIED -> f.lastModified()
                        Document.COLUMN_FLAGS -> Document.FLAG_SUPPORTS_DELETE
                        else -> null
                    }
                },
            )
        }
        return cursor
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor =
        ParcelFileDescriptor.open(file!!, ParcelFileDescriptor.MODE_READ_ONLY)

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        if (method == "android:deleteDocument") {
            if (refuse) throw UnsupportedOperationException("Delete not supported")
            file!!.delete()
        }
        return Bundle()
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class AndroidDocumentsTest {
    private val provider = Robolectric.buildContentProvider(OneDocumentProvider::class.java).create("fake.documents").get()
    private val documents =
        AndroidDocuments(ApplicationProvider.getApplicationContext<android.app.Application>().contentResolver)
    private val uri = "content://fake.documents/document/1"

    @Test fun readsAndDeletesThroughAProvider() {
        val file = File.createTempFile("backup", ".pdsbak")
        provider.file = file
        val info = documents.info(uri)!!
        assertEquals(file.name, info.name)
        assertEquals(0L, info.size)
        assertEquals(file.lastModified(), info.modified)
        assertTrue(info.canDelete)
        assertTrue(documents.isEmpty(uri))
        assertTrue(documents.delete(uri))
        assertFalse(file.exists())
        assertNull(documents.info(uri))
    }

    @Test fun aRefusalDoesNotDelete() {
        val file = File.createTempFile("backup", ".pdsbak")
        provider.file = file
        provider.refuse = true
        assertFalse(runCatching { documents.delete(uri) }.getOrDefault(false))
        assertTrue(file.exists())
        documents.keepAccess(uri) // not granted here: must not throw
        documents.releaseAccess(uri)
    }
}
