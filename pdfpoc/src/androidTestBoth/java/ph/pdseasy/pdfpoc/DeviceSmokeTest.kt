package ph.pdseasy.pdfpoc

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs both methods on a real Android system with a made-up four-page background. The official
 * template is not in the repository, so this proves the code runs, not how the CSC page looks.
 */
@RunWith(AndroidJUnit4::class)
class DeviceSmokeTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun background(): File {
        val file = File(context.cacheDir, "synthetic.pdf")
        val document = PdfDocument()
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
        for (n in 1..4) {
            val page = document.startPage(PdfDocument.PageInfo.Builder(Page4.WIDTH, Page4.HEIGHT, n).create())
            page.canvas.drawText("SYNTHETIC PAGE $n", 60f, 500f, pen)
            document.finishPage(page)
        }
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    @Test fun everyMethodMakesOnePageInASeparateProcess() {
        val template = background()
        val before = sha256(template.inputStream())
        val original = renderPage(template, Page4.INDEX, 200)
        for (method in Method.values()) {
            val out = File(context.cacheDir, "${method.label}.pdf")
            // Twice: the second run proves a fresh worker starts after the first is stopped.
            repeat(2) {
                val run = coldRun(context, method, template, Page4.INDEX, Dataset.TYPICAL, Photo.FIT, out)
                assertTrue(run.peakKb >= run.baselineKb)
                assertTrue(run.bytes > 0)
                println("${method.label}: $run")
            }
            val plan = Sample.plan(Fitter(context), Dataset.TYPICAL, Photo.FIT)
            val allowed = Page4.fields.map { it.box } + plan.ticks + listOfNotNull(plan.photo, plan.whiteOut)
            val outside = changedOutside(original, renderPage(out, 0, 200), 200, allowed)
            assertTrue("$method changed $outside%", outside < 0.5)
            val text = MethodD.extractText(context, out)!!
            assertTrue("$method text: $text", text.replace(" ", "").contains("Sampleordinance"))
        }
        assertEquals(before, sha256(template.inputStream()))
    }

    /** The same sequence the tester runs on the phone, with two timed runs instead of ten. */
    @Test fun wholeTrialRunsAndChecksPass() {
        val template = background()
        val hash = sha256(template.inputStream())
        val outcome = Trial(context, template, hash) { sha256(template.inputStream()) }.run({}, runs = 2)
        println(outcome.report)
        assertEquals(12, outcome.files.size)
        val rendering = outcome.report.lines().filter { line -> Method.values().any { line.startsWith("${it.label} ") } }
        assertEquals(outcome.report, 12, rendering.count { ": PASS." in it })
        assertEquals(outcome.report, 3, outcome.report.lines().count { "PASS, refused" in it })
        for (method in Method.values()) assertTrue(outcome.report, "${method.label}: PASS. median" in outcome.report || "${method.label}: FAIL. median" in outcome.report)
    }

    @Test fun theScreenOpens() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { assertFalse(it.isFinishing) }
        }
    }

    @Test fun tooLongTextMakesNoFile() {
        val out = File(context.cacheDir, "none.pdf").apply { delete() }
        val error = runCatching {
            coldRun(context, Method.D, background(), Page4.INDEX, Dataset.TOO_LONG, Photo.FIT, out)
        }.exceptionOrNull()
        assertTrue(error?.message.orEmpty().contains("35a"))
        assertFalse(out.exists())
    }
}
