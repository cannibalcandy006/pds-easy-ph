package ph.pdseasy.backup

import java.io.OutputStream

/**
 * Runs [beforeFirstWrite] once, just before the first bytes are handed to [out]. If it throws, nothing is handed
 * over, and it runs again on a later attempt.
 */
class WriteTracker(private val out: OutputStream, private val beforeFirstWrite: () -> Unit) : OutputStream() {
    private var started = false

    private fun start() {
        if (started) return
        beforeFirstWrite()
        started = true
    }

    override fun write(b: Int) {
        start()
        out.write(b)
    }

    override fun write(b: ByteArray, off: Int, len: Int) {
        if (len > 0) start()
        out.write(b, off, len)
    }

    override fun flush() = out.flush()
}
