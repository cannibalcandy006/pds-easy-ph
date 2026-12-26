package ph.pdseasy.backup

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

data class FolderEntry(val id: String, val name: String)

data class Created(val uri: String, val id: String, val name: String, val size: Long?)

/**
 * The only calls a backup makes on the user's storage. There is deliberately no way here to delete,
 * rename or truncate a document.
 */
interface Documents {
    /** Everything in the folder. Throws if it cannot take new files or cannot be listed completely. */
    fun list(folder: String): List<FolderEntry>
    fun create(folder: String, name: String): Created
    /** For writing, in append mode. Throws, having written nothing, unless the open file holds no bytes. */
    fun openEmpty(uri: String): FileOutputStream
    fun read(uri: String): InputStream
}

/** The destination could not be shown to be a new file, so nothing may be written to it. */
class UnsafeDestination(message: String) : IOException(message)

/** A document the provider handed back that may be new, but failed a later check. */
class NotVerified(val name: String) : IOException("\"$name\" could not be verified")

/**
 * Creates a file and checks that it is new: an ID and a name the folder did not have before, and no content.
 * Opening it checks the content once more, on the open file itself.
 */
fun Documents.createNew(folder: String, name: String): Created {
    val before = list(folder)
    fun taken(wanted: String) = before.any { it.name.equals(wanted, ignoreCase = true) }
    if (taken(name)) throw UnsafeDestination("A file with that name is already there")
    val created = create(folder, name)
    // An existing file: say nothing that could lead the user to remove it.
    if (before.any { it.id == created.id } || taken(created.name)) {
        throw UnsafeDestination("The storage returned an existing file")
    }
    if (created.size != 0L) throw NotVerified(created.name)
    return created
}

class AndroidDocuments(private val resolver: ContentResolver) : Documents {
    override fun list(folder: String): List<FolderEntry> {
        val tree = Uri.parse(folder)
        val id = DocumentsContract.getTreeDocumentId(tree)
        query(DocumentsContract.buildDocumentUriUsingTree(tree, id), Document.COLUMN_MIME_TYPE, Document.COLUMN_FLAGS)
            .use {
                val usable = it.moveToFirst() && it.getString(0) == Document.MIME_TYPE_DIR &&
                    it.getInt(1) and Document.FLAG_DIR_SUPPORTS_CREATE != 0
                if (!usable) throw UnsafeDestination("New files cannot be created there")
            }
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, id)
        query(children, Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME).use {
            val extras = it.extras
            if (extras.getBoolean(DocumentsContract.EXTRA_LOADING) ||
                extras.getString(DocumentsContract.EXTRA_ERROR) != null
            ) {
                throw UnsafeDestination("The folder could not be listed completely")
            }
            val found = ArrayList<FolderEntry>(it.count)
            while (it.moveToNext()) {
                if (it.isNull(0) || it.isNull(1)) throw UnsafeDestination("The folder could not be listed completely")
                found += FolderEntry(it.getString(0), it.getString(1))
            }
            return found
        }
    }

    override fun create(folder: String, name: String): Created {
        val tree = Uri.parse(folder)
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val uri = DocumentsContract.createDocument(resolver, parent, MIME_TYPE, name)
            ?: throw UnsafeDestination("The file could not be created")
        if (uri.authority != tree.authority) throw UnsafeDestination("The storage returned an unexpected file")
        query(uri, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_SIZE).use {
            if (!it.moveToFirst() || it.isNull(0)) throw NotVerified(name)
            val size = if (it.isNull(1)) null else it.getLong(1)
            return Created(uri.toString(), DocumentsContract.getDocumentId(uri), it.getString(0), size)
        }
    }

    override fun openEmpty(uri: String): FileOutputStream {
        // "wa" appends: even if every other check were wrong, existing bytes would not be replaced.
        val file = resolver.openFileDescriptor(Uri.parse(uri), "wa")
            ?: throw UnsafeDestination("The file could not be opened")
        // -1 means the size is unknown (a pipe or socket), which is not good enough.
        if (file.statSize != 0L) {
            file.close()
            throw UnsafeDestination("The file is not empty, or its size cannot be checked")
        }
        return ParcelFileDescriptor.AutoCloseOutputStream(file)
    }

    override fun read(uri: String): InputStream =
        resolver.openInputStream(Uri.parse(uri)) ?: throw IOException("The file could not be read")

    private fun query(uri: Uri, vararg columns: String): Cursor =
        resolver.query(uri, arrayOf(*columns), null, null, null) ?: throw IOException("Storage is not available")

    private companion object {
        const val MIME_TYPE = "application/octet-stream"
    }
}
