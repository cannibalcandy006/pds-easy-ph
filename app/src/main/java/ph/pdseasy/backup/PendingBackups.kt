package ph.pdseasy.backup

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Remembers the name of a backup that has not finished, so the user can be told about it even if Android closed
 * the app. It only keeps names in the app's private folder. It never touches the file itself.
 */
class PendingBackups(private val folder: File) {
    /** How far a backup got. Each step is saved before the next one starts. */
    private enum class Stage { REQUESTED, CREATED, WRITING }

    private data class Entry(val id: String, val name: String, val stage: Stage = Stage.REQUESTED)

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

    /**
     * Call once the new file has passed its checks. The storage may have given it another name than the one asked
     * for. Throws if this cannot be saved.
     */
    @Synchronized
    fun created(id: String, name: String) = advance(id, Stage.CREATED, name)

    /**
     * Call just before the first byte goes into the file. Throws if this cannot be saved, so nothing is written
     * that would later be described wrongly.
     */
    @Synchronized
    fun writing(id: String) = advance(id, Stage.WRITING)

    private fun advance(id: String, stage: Stage, name: String? = null) {
        val saved = read()
        val entries = saved.entries.map { if (it.id == id) Entry(id, name ?: it.name, stage) else it }
        save(entries, saved.notices)
    }

    /** The backup ended. [notice] is what the user should still be told after leaving the screen. */
    @Synchronized
    fun end(id: String, notice: String? = null) {
        active -= id
        val saved = read()
        val notices = if (notice == null) saved.notices else (saved.notices + notice).distinct()
        // On full storage the entry stays, and is reported at the next start instead.
        runCatching { save(saved.entries.filterNot { it.id == id }, notices) }
    }

    /** Reports backups that never ended, for example because Android closed the app. */
    @Synchronized
    fun sweep() {
        read().entries.filterNot { it.id in active }.forEach {
            val notice = when (it.stage) {
                Stage.REQUESTED -> interrupted(it.name)
                Stage.CREATED -> untouched(it.name)
                Stage.WRITING -> incomplete(it.name)
            }
            end(it.id, notice)
        }
    }

    /** Every warning stays until the user dismisses it: there is no limit and no expiry. */
    @Synchronized
    fun notices(): List<String> = read().notices

    /** Removes only the warnings the user was shown. */
    @Synchronized
    fun dismissNotices(shown: List<String>) {
        val saved = read()
        runCatching { save(saved.entries, saved.notices - shown.toSet()) }
    }

    private fun read(): Saved {
        if (!record.exists()) return Saved(emptyList(), emptyList())
        return runCatching {
            val root = JSONObject(record.readText())
            val list = root.getJSONArray("entries")
            val notices = root.getJSONArray("notices")
            Saved(
                List(list.length()) {
                    val o = list.getJSONObject(it)
                    Entry(o.getString("id"), o.getString("name"), Stage.valueOf(o.getString("stage")))
                },
                List(notices.length()) { notices.getString(it) },
            )
            // A damaged record must not make warnings vanish without a word.
        }.getOrDefault(Saved(emptyList(), listOf(UNREADABLE)))
    }

    private fun save(entries: List<Entry>, notices: List<String>) {
        if (entries.isEmpty() && notices.isEmpty()) {
            record.delete()
            return
        }
        val list = JSONArray()
        entries.forEach { list.put(JSONObject().put("id", it.id).put("name", it.name).put("stage", it.stage.name)) }
        val text = JSONObject().put("entries", list).put("notices", JSONArray(notices)).toString()
        val temporary = File(folder, "$RECORD.tmp")
        FileOutputStream(temporary).use {
            it.write(text.toByteArray(Charsets.UTF_8))
            it.fd.sync()
        }
        check(temporary.renameTo(record)) { "Could not save the record" }
    }

    companion object {
        const val RECORD = "pending-backup.json"
        const val UNREADABLE =
            "The list of earlier backup warnings could not be read. Check your backup folders: a file there may be " +
                "incomplete. \"Restore backup\" shows whether it opens."

        /** A new, checked file that nothing was written into. No advice to remove anything. */
        fun untouched(name: String) =
            "The app created a new file named \"$name\", but no backup data was written to it. The file was left " +
                "empty. Your existing files were not modified."

        /** The new file could not be opened as empty, so it may not be: say nothing about its content. */
        fun notOpened(name: String) =
            "The app created a new file named \"$name\", but could not open it as an empty file, so no backup " +
                "data was written to it. The app did not change or delete it."

        /** A file was asked for and could not be checked. It may not exist. */
        fun unconfirmed(name: String) =
            "The app could not confirm what the storage did when asked for \"$name\". No backup data was written. " +
                "A file of that name may or may not be in the folder you chose. The app did not write to it or delete it."

        fun interrupted(name: String) =
            "A backup stopped before any data was written. A file named \"$name\" may or may not be in the folder " +
                "you chose. The app left it as it was."

        /** Only for a file this backup created and started to write. */
        fun incomplete(name: String) =
            "A backup did not finish. \"$name\" may be empty or incomplete, and the app did not remove it. " +
                "Open it with \"Restore backup\" to check it. If it does not open, you can delete it yourself."
    }
}
