package ph.pdseasy.pdfpoc

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.DeadObjectException
import android.os.Process
import android.os.SystemClock
import java.io.File

enum class Method(val label: String, val dpi: Int) { D("D", 0), C200("C200", 200), C300("C300", 300) }

data class Run(val millis: Long, val baselineKb: Long, val peakKb: Long, val bytes: Long)

private fun statusKb(key: String): Long =
    File("/proc/self/status").readLines().first { it.startsWith("$key:") }.filter { it.isDigit() }.toLong()

fun generate(context: Context, method: Method, template: File, pageIndex: Int, plan: Plan, out: File) {
    if (method == Method.D) MethodD.write(context, template, pageIndex, plan, out)
    else writeMethodC(context, template, pageIndex, plan, method.dpi, out)
}

/** Runs one generation in the ":worker" process and reports time and that process's peak memory. */
class Worker : ContentProvider() {
    override fun call(name: String, arg: String?, extras: Bundle?): Bundle {
        val context = context!!
        val e = extras!!
        val result = Bundle()
        result.putInt("pid", Process.myPid())
        try {
            val baseline = statusKb("VmRSS")
            val start = SystemClock.elapsedRealtime()
            val plan = Sample.plan(Fitter(context), Dataset.valueOf(e.getString("dataset")!!), Photo.valueOf(e.getString("photo")!!))
            val out = File(e.getString("out")!!)
            generate(context, Method.valueOf(e.getString("method")!!), File(e.getString("template")!!), e.getInt("page"), plan, out)
            result.putLong("millis", SystemClock.elapsedRealtime() - start)
            result.putLong("baselineKb", baseline)
            result.putLong("peakKb", statusKb("VmHWM"))
            result.putLong("bytes", out.length())
        } catch (t: Throwable) {
            result.putString("error", "${t.javaClass.simpleName}: ${t.message}")
        }
        return result
    }

    override fun onCreate() = true
    override fun query(u: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
}

/** One cold run: a fresh worker process, which is stopped afterwards. Call off the main thread. */
fun coldRun(context: Context, method: Method, template: File, pageIndex: Int, dataset: Dataset, photo: Photo, out: File): Run {
    val extras = Bundle().apply {
        putString("method", method.name)
        putString("dataset", dataset.name)
        putString("photo", photo.name)
        putString("template", template.absolutePath)
        putString("out", out.absolutePath)
        putInt("page", pageIndex)
    }
    val uri = Uri.parse("content://ph.pdseasy.pdfpoc.worker")
    var attempt = 0
    while (true) {
        val client = context.contentResolver.acquireUnstableContentProviderClient(uri) ?: error("Worker did not start")
        try {
            val result = client.call("generate", null, extras) ?: error("Worker gave no result")
            client.close()
            Process.killProcess(result.getInt("pid"))
            SystemClock.sleep(1500) // Let Android notice the process is gone.
            result.getString("error")?.let { error(it) }
            return Run(result.getLong("millis"), result.getLong("baselineKb"), result.getLong("peakKb"), result.getLong("bytes"))
        } catch (e: DeadObjectException) {
            client.close()
            // A crash or out-of-memory kill during generation also lands here, so give up after one retry.
            if (++attempt > 1) throw IllegalStateException("The worker process died (crash or out of memory)")
            SystemClock.sleep(1500)
        }
    }
}
