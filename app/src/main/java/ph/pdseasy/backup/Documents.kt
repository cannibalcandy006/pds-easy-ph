package ph.pdseasy.backup

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException

data class DocumentInfo(val name: String, val size: Long?, val modified: Long?, val canDelete: Boolean)

/** What cleanup needs from whichever storage provider holds the chosen file. */
interface Documents {
    /** Null if the provider says there is no such document. Throws if it cannot be asked. */
    fun info(uri: String): DocumentInfo?
    fun isEmpty(uri: String): Boolean
    fun delete(uri: String): Boolean
    /** Asks to keep access after the app is closed. Not every provider agrees. */
    fun keepAccess(uri: String)
    fun releaseAccess(uri: String)
}

class AndroidDocuments(private val resolver: ContentResolver) : Documents {
    private val access = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

    override fun info(uri: String): DocumentInfo? {
        val columns = arrayOf(
            Document.COLUMN_DISPLAY_NAME, Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED, Document.COLUMN_FLAGS,
        )
        val cursor = resolver.query(Uri.parse(uri), columns, null, null, null)
            ?: throw IOException("Storage is not available")
        cursor.use {
            if (!it.moveToFirst()) return null
            fun index(column: String) = it.getColumnIndex(column).takeIf { i -> i >= 0 && !it.isNull(i) }
            return DocumentInfo(
                name = index(Document.COLUMN_DISPLAY_NAME)?.let(it::getString).orEmpty(),
                size = index(Document.COLUMN_SIZE)?.let(it::getLong),
                modified = index(Document.COLUMN_LAST_MODIFIED)?.let(it::getLong)?.takeIf { time -> time > 0 },
                canDelete = index(Document.COLUMN_FLAGS)
                    ?.let { i -> it.getInt(i) and Document.FLAG_SUPPORTS_DELETE != 0 } ?: false,
            )
        }
    }

    override fun isEmpty(uri: String): Boolean =
        checkNotNull(resolver.openInputStream(Uri.parse(uri))).use { it.read() == -1 }

    override fun delete(uri: String): Boolean = DocumentsContract.deleteDocument(resolver, Uri.parse(uri))

    override fun keepAccess(uri: String) {
        runCatching { resolver.takePersistableUriPermission(Uri.parse(uri), access) }
    }

    override fun releaseAccess(uri: String) {
        runCatching { resolver.releasePersistableUriPermission(Uri.parse(uri), access) }
    }
}
