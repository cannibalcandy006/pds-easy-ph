package ph.pdseasy

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import org.robolectric.Robolectric
import java.io.File

const val AUTHORITY = "fake.documents"
val TREE: Uri = Uri.parse("content://$AUTHORITY/tree/root")

/**
 * A storage provider over one local folder, answering the calls Android makes to a real one, with switches for
 * the ways a real one can misbehave. It records every attempt to delete, which no test may ever see.
 */
class FolderProvider : ContentProvider() {
    lateinit var folder: File

    var supportsCreate = true
    var listFails = false
    var stillLoading = false
    var listError: String? = null
    var createFails = false
    var returnNothing = false
    var returnedAuthority: String? = null
    var returnExisting: String? = null
    var reportedName: String? = null
    var reportsSize = true
    var contentAtCreate: String? = null
    var contentAtOpen: String? = null
    var writeFails = false

    val deletions = mutableListOf<String>()
    val created = mutableListOf<File>()
    val writeModes = mutableListOf<String>()

    override fun onCreate() = true
    override fun getType(uri: Uri) = "application/octet-stream"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<out String>?) = 0

    override fun delete(uri: Uri, selection: String?, args: Array<out String>?): Int {
        deletions += uri.toString()
        return 0
    }

    private fun id(uri: Uri) = uri.pathSegments[3]

    override fun query(uri: Uri, columns: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor? {
        val children = uri.lastPathSegment == "children"
        if (listFails && children) return null
        val cursor = MatrixCursor(columns!!.map { it }.toTypedArray())
        val files = if (children) folder.listFiles()!!.sorted()
        else listOf(if (id(uri) == "root") folder else File(folder, id(uri))).filter { it.exists() }
        files.forEach { file ->
            cursor.addRow(
                columns.map { column ->
                    when (column) {
                        Document.COLUMN_DOCUMENT_ID -> file.name
                        Document.COLUMN_DISPLAY_NAME -> reportedName?.takeIf { !children } ?: file.name
                        Document.COLUMN_SIZE -> file.length().takeIf { reportsSize }
                        Document.COLUMN_MIME_TYPE -> if (file.isDirectory) Document.MIME_TYPE_DIR else "application/octet-stream"
                        Document.COLUMN_FLAGS ->
                            if (supportsCreate) Document.FLAG_DIR_SUPPORTS_CREATE else Document.FLAG_SUPPORTS_DELETE
                        else -> null
                    }
                },
            )
        }
        if (children) {
            cursor.extras = Bundle().apply {
                putBoolean(DocumentsContract.EXTRA_LOADING, stillLoading)
                listError?.let { putString(DocumentsContract.EXTRA_ERROR, it) }
            }
        }
        return cursor
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val file = File(folder, id(uri))
        if (mode != "r") {
            writeModes += mode
            contentAtOpen?.let(file::writeText)
            if (writeFails) return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(mode))
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        if (method == "android:deleteDocument" || method == "android:removeDocument") deletions += method
        if (method != "android:createDocument") return Bundle()
        if (createFails) throw IllegalStateException("cannot create")
        val name = returnExisting ?: extras!!.getString(Document.COLUMN_DISPLAY_NAME)!!
        if (returnExisting == null) {
            val file = File(folder, name)
            check(file.createNewFile())
            contentAtCreate?.let(file::writeText)
            created += file
        }
        if (returnNothing) return Bundle()
        var uri = DocumentsContract.buildDocumentUriUsingTree(TREE, name)
        returnedAuthority?.let { uri = uri.buildUpon().authority(it).build() }
        return Bundle().apply { putParcelable("uri", uri) }
    }

    companion object {
        fun register(folder: File): FolderProvider =
            Robolectric.buildContentProvider(FolderProvider::class.java).create(AUTHORITY).get()
                .also { it.folder = folder }
    }
}
