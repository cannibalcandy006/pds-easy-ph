package ph.pdseasy.backup

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Remembers the name of a backup that has not finished, so the user can be told about it even if Android closed
 * the app. It only keeps names in the app's private folder. It never touches the file itself.
 */
class PendingBackups(private val folder: File) {
    private data class Entry(val id: String, val name: String)

    private class Saved(val entries: List<Entry>, val notices: List<String>)

    /** Backups running in this process. [sweep] leaves them alone. */
    private val active = mutableSetOf<String>()

    private val record get() = File(folder, RECORD)

    /** Call before the file is created. Throws if the name cannot be saved, so no file goes untracked. */
    @Synchronized
    fun begin(name: String): String {
        val id = UUID.randomUUID().toString()
        val saved = read()
        save(saved.entries + Entry(id, name), saved.notices)
        active += id
        return id
    }

    /** The storage may have given the file another name. */
    @Synchronized
    fun rename(id: String, name: String) {
        val saved = read()
        save(saved.entries.map { if (it.id == id) it.copy(name = name) else it }, saved.notices)
    }

    /** The backup ended. [notice] is what the user should still be told after leaving the screen. */
    @Synchronized
    fun end(id: String, notice: String? = null) {
        active -= id
        val saved = read()
        val notices = if (notice == null) saved.notices else (saved.notices + notice).distinct().takeLast(LIMIT)
        // On full storage the entry stays, and is reported at the next start instead.
        runCatching { save(saved.entries.filterNot { it.id == id }, notices) }
    }

    /** Reports backups that never ended, for example because Android closed the app. */
    @Synchronized
    fun sweep() {
        read().entries.filterNot { it.id in active }.forEach { end(it.id, incomplete(it.name)) }
    }

    @Synchronized
    fun notices(): List<String> = read().notices

    @Synchronized
    fun dismissNotices() {
        runCatching { save(read().entries, emptyList()) }
    }

    private fun read(): Saved = runCatching {
        val root = JSONObject(record.readText())
        val list = root.getJSONArray("entries")
        val notices = root.getJSONArray("notices")
        Saved(
            List(list.length()) {
                val o = list.getJSONObject(it)
                Entry(o.getString("id"), o.getString("name"))
            },
            List(notices.length()) { notices.getString(it) },
        )
    }.getOrDefault(Saved(emptyList(), emptyList()))

    private fun save(entries: List<Entry>, notices: List<String>) {
        if (entries.isEmpty() && notices.isEmpty()) {
            record.delete()
            return
        }
        val list = JSONArray()
        entries.takeLast(LIMIT).forEach { list.put(JSONObject().put("id", it.id).put("name", it.name)) }
        val temporary = File(folder, "$RECORD.tmp")
        temporary.writeText(JSONObject().put("entries", list).put("notices", JSONArray(notices)).toString())
        check(temporary.renameTo(record)) { "Could not save the record" }
    }

    companion object {
        const val RECORD = "pending-backup.json"
        private const val LIMIT = 5

        fun incomplete(name: String) =
            "A backup did not finish. If \"$name\" is in the folder you chose, it may be empty or incomplete. " +
                "The app did not remove it: check it and delete it yourself."
    }
}
