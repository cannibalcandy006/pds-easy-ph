package ph.pdseasy

import android.net.Uri
import ph.pdseasy.backup.DocumentInfo
import ph.pdseasy.backup.Documents
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/** A storage provider over local files, with the ways a real one can refuse. */
class FakeDocuments : Documents {
    var canDelete = true
    var deleteResult = true
    var deleteThrows = false
    var reportsTime = true
    var unavailable = false
    var accessLost = false
    var reportsName = true
    var reportsSize = true
    var readFails = false
    val deleted = mutableListOf<String>()

    private fun file(uri: String) = File(Uri.parse(uri).path!!)

    private fun check() {
        if (unavailable) throw IOException("drive removed")
        if (accessLost) throw SecurityException("no access")
    }

    override fun info(uri: String): DocumentInfo? {
        check()
        val file = file(uri)
        if (!file.exists()) return null
        return DocumentInfo(
            if (reportsName) file.name else "",
            file.length().takeIf { reportsSize },
            file.lastModified().takeIf { reportsTime },
            canDelete,
        )
    }

    override fun isEmpty(uri: String): Boolean {
        check()
        if (readFails) throw IOException("cannot read")
        if (!file(uri).exists()) throw FileNotFoundException(uri)
        return file(uri).length() == 0L
    }

    override fun delete(uri: String): Boolean {
        check()
        if (deleteThrows) throw UnsupportedOperationException("refused")
        if (!deleteResult) return false
        deleted += uri
        return file(uri).delete()
    }

    override fun keepAccess(uri: String) = Unit
    override fun releaseAccess(uri: String) = Unit
}
