package ph.pdseasy.pdfpoc

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import java.io.File
import java.security.MessageDigest
import kotlin.math.abs
import kotlin.math.max

/** SHA-256 of the approved provisional template (the blank form exported by Excel for Android). */
const val TEMPLATE_SHA256 = "fd7bf633292d769b60d953e031adbaa7c7318dd73836f6785eeb3d52abda784f"

fun sha256(bytes: java.io.InputStream): String = bytes.use { input ->
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(64 * 1024)
    while (true) {
        val n = input.read(buffer)
        if (n < 0) break
        digest.update(buffer, 0, n)
    }
    digest.digest().joinToString("") { "%02x".format(it) }
}

/** Percent of pixels outside every filled area that differ visibly between two renderings. */
fun changedOutside(original: Bitmap, output: Bitmap, dpi: Int, allowed: List<Box>): Double {
    val w = original.width
    val h = original.height
    if (w != output.width || h != output.height) return 100.0
    val s = dpi / 72f
    val skip = BooleanArray(w * h)
    for (b in allowed) {
        for (y in ((b.y0 - 1) * s).toInt().coerceAtLeast(0) until ((b.y1 + 1) * s).toInt().coerceAtMost(h)) {
            for (x in ((b.x0 - 1) * s).toInt().coerceAtLeast(0) until ((b.x1 + 1) * s).toInt().coerceAtMost(w)) {
                skip[y * w + x] = true
            }
        }
    }
    val a = IntArray(w)
    val c = IntArray(w)
    var changed = 0L
    var counted = 0L
    for (y in 0 until h) {
        original.getPixels(a, 0, w, 0, y, w, 1)
        output.getPixels(c, 0, w, 0, y, w, 1)
        for (x in 0 until w) {
            if (skip[y * w + x]) continue
            counted++
            var diff = 0
            for (shift in intArrayOf(0, 8, 16)) diff = max(diff, abs((a[x] shr shift and 255) - (c[x] shr shift and 255)))
            if (diff > 48) changed++
        }
    }
    return 100.0 * changed / counted
}

class Outcome(val report: String, val files: List<File>)

/**
 * The whole test on the phone. [template] is a private copy; [originalHash] re-reads the file the
 * tester chose, so every generation is checked against the approved fingerprint before and after.
 */
class Trial(
    private val context: Context,
    private val template: File,
    // Only the emulator test passes another value, because it has no official template.
    private val expected: String = TEMPLATE_SHA256,
    private val originalHash: () -> String,
) {
    private var checks = 0

    private fun <T> guarded(block: () -> T): T {
        fun verify(moment: String) {
            check(originalHash() == expected) { "Original template changed $moment a run" }
            check(sha256(template.inputStream()) == expected) { "Working copy changed $moment a run" }
            checks += 2
        }
        verify("before")
        return block().also { verify("after") }
    }

    fun run(progress: (String) -> Unit, runs: Int = 10): Outcome {
        val dir = File(context.cacheDir, "results").apply { deleteRecursively(); mkdirs() }
        val report = StringBuilder()
        fun line(text: String) { report.appendLine(text) }
        val memory = ActivityManager.MemoryInfo()
        val manager = context.getSystemService(ActivityManager::class.java)
        manager.getMemoryInfo(memory)

        line("PDF trial, page 4. Fictional data only.")
        line("Phone: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        line("RAM ${memory.totalMem / 1_000_000} MB, free at start ${memory.availMem / 1_000_000} MB, app heap limit ${manager.memoryClass} MB")
        line("Build: ${context.packageManager.getPackageInfo(context.packageName, 0).versionName}")
        line("")
        line("SPEED AND MEMORY ($runs cold runs each, one page)")
        line("Limits: median 5 s or less, slowest 8 s or less, memory rise 150 MB or less, file 2 MB or less.")
        for (method in Method.values()) {
            progress("Measuring ${method.label}…")
            try {
                val out = File(dir, "speed-${method.label}.pdf")
                val results = (1..runs).map { guarded { coldRun(context, method, template, Page4.INDEX, Dataset.TYPICAL, Photo.FIT, out) } }
                val times = results.map { it.millis }.sorted()
                val median = (times[(times.size - 1) / 2] + times[times.size / 2]) / 2
                val rise = results.maxOf { it.peakKb - it.baselineKb } / 1024
                val peak = results.maxOf { it.peakKb } / 1024
                val bytes = results.last().bytes
                val pass = median <= 5000 && times.last() <= 8000 && rise <= 150 && bytes <= 2 * 1024 * 1024
                line("${method.label}: ${if (pass) "PASS" else "FAIL"}. median $median ms, slowest ${times.last()} ms, fastest ${times.first()} ms")
                line("  peak memory $peak MB (rise $rise MB), PDF ${bytes / 1024} KB")
                line("  all times ms: ${results.joinToString { it.millis.toString() }}")
                out.delete()
            } catch (t: Throwable) {
                line("${method.label}: FAIL. ${t.message}")
            }
        }

        line("")
        line("RENDERING AND TEXT")
        line("Changed pixels outside filled areas at 200 dpi (limits: D 0.01%, C 0.5%).")
        val original = renderPage(template, Page4.INDEX, 200)
        val files = mutableListOf<File>()
        val cases = listOf(
            Triple("typical-photo-fit", Dataset.TYPICAL, Photo.FIT),
            Triple("typical-photo-true-size", Dataset.TYPICAL, Photo.TRUE_SIZE),
            Triple("longest-text", Dataset.LONGEST, Photo.FIT),
            Triple("all-24-boxes", Dataset.ALL_BOXES, Photo.NONE),
        )
        for (method in Method.values()) for ((name, dataset, photo) in cases) {
            progress("Making ${method.label} $name…")
            try {
                val out = File(dir, "${method.label}-$name.pdf")
                guarded { coldRun(context, method, template, Page4.INDEX, dataset, photo, out) }
                files += out
                val plan = Sample.plan(Fitter(context), dataset, photo)
                val allowed = Page4.fields.map { it.box } + plan.ticks + listOfNotNull(plan.photo, plan.whiteOut)
                val image = renderPage(out, 0, 200)
                val outside = changedOutside(original, image, 200, allowed)
                val limit = if (method == Method.D) 0.01 else 0.5
                val inked = plan.ticks.count { changedOutside(crop(original, it), crop(image, it), 200, emptyList()) > 1.0 }
                image.recycle()
                line("${method.label} $name: ${if (outside <= limit && inked == plan.ticks.size) "PASS" else "FAIL"}. outside ${"%.4f".format(outside)}%, ticks visible $inked/${plan.ticks.size}, ${out.length() / 1024} KB")
                if (dataset == Dataset.TYPICAL && photo == Photo.FIT) textReport(out, method, expected == TEMPLATE_SHA256, ::line)
            } catch (t: Throwable) {
                line("${method.label} $name: FAIL. ${t.message}")
            }
        }
        original.recycle()

        line("")
        line("TOO-LONG TEXT")
        for (method in Method.values()) {
            val out = File(dir, "${method.label}-too-long.pdf")
            val error = runCatching {
                guarded { coldRun(context, method, template, Page4.INDEX, Dataset.TOO_LONG, Photo.FIT, out) }
            }.exceptionOrNull()?.message
            line("${method.label}: ${if (error?.contains("35a") == true && !out.exists()) "PASS, refused" else "FAIL"} ($error)")
        }

        line("")
        line("Template SHA-256 checked $checks times (original and working copy, before and after each run): unchanged.")
        line("Final original SHA-256: ${originalHash()}")
        File(dir, "report.txt").writeText(report.toString())
        return Outcome(report.toString(), files)
    }

    private fun crop(bitmap: Bitmap, b: Box): Bitmap {
        val s = 200 / 72f
        return Bitmap.createBitmap(bitmap, (b.x0 * s).toInt(), (b.y0 * s).toInt(), (b.width * s).toInt(), (b.height * s).toInt())
    }

    private fun textReport(
        pdf: File,
        method: Method,
        auditApprovedTemplate: Boolean,
        line: (String) -> Unit,
    ) {
        val text = MethodD.extractText(context, pdf) ?: return
        val flat = text.replace(Regex("\\s+"), "")
        fun has(s: String) = flat.contains(s.replace(Regex("\\s+"), ""))
        val plan = Sample.plan(Fitter(context), Dataset.TYPICAL, Photo.FIT)
        line("  text: ${flat.length} characters selectable; sample entries found ${plan.lines.count { has(it.text) }}/${plan.lines.size}")
        line("  form wording found: REFERENCES=${has("REFERENCES")}, consanguinity=${has("consanguinity")}; ñ found=${has("Niña")}")
        val hidden = listOf("#####", "####", "###", "##", "FALSE").filter(::has)
        val dontKnow = has("Don't Know")
        line("  hidden placeholders found: ${hidden.ifEmpty { listOf("none") }}; visible Don't Know label found=$dontKnow")
        if (method == Method.D && auditApprovedTemplate) {
            check(hidden.isEmpty()) { "Hidden template placeholders remain searchable: $hidden" }
            check(dontKnow) { "Visible CSC label 'Don't Know' was not preserved" }
            check(has("REFERENCES") && has("consanguinity")) { "Visible CSC wording was lost" }
            check(plan.lines.all { has(it.text) }) { "One or more fictional applicant entries are not searchable" }
        }
    }
}
