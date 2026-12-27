package ph.pdseasy.pdfpoc

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LayoutTest {
    private val fitter = Fitter(ApplicationProvider.getApplicationContext<Context>())

    private fun assertInside(plan: Plan) {
        for (line in plan.lines) {
            val field = Page4.fields.first { line.x == it.box.x0 && line.baseline > it.box.y0 && line.baseline <= it.box.y1 }
            assertTrue(line.text, fitter.width(line.text, line.size) <= field.box.width + 0.01f)
            assertTrue(line.text, line.size in 6f..8f)
        }
    }

    @Test fun thereAre24SeparateBoxesInsideThePage() {
        val all = Page4.boxes.values.flatMap { listOf(it.first, it.second) }
        assertEquals(24, all.toSet().size)
        assertTrue(all.all { it.x0 > 0 && it.x1 < Page4.WIDTH && it.y0 > 0 && it.y1 < Page4.HEIGHT })
    }

    @Test fun typicalAndLongestDataStayInsideTheirFields() {
        for (dataset in listOf(Dataset.TYPICAL, Dataset.LONGEST)) {
            val plan = Sample.plan(fitter, dataset, Photo.FIT)
            assertTrue(plan.lines.size >= Page4.fields.size)
            assertInside(plan)
        }
    }

    @Test fun nothingIsCut() {
        val plan = Sample.plan(fitter, Dataset.TYPICAL, Photo.FIT)
        val written = plan.lines.joinToString(" ") { it.text }
        assertEquals(Page4.fields.joinToString(" ") { Sample.typical.getValue(it.name) }, written)
    }

    @Test fun textThatDoesNotFitIsRefusedByName() {
        val error = assertThrows(TooLong::class.java) { Sample.plan(fitter, Dataset.TOO_LONG, Photo.FIT) }
        assertEquals("35a", error.field)
    }

    @Test fun signatureDateThumbmarkAndOathStayBlank() {
        val plan = Sample.plan(fitter, Dataset.LONGEST, Photo.TRUE_SIZE)
        assertTrue(plan.lines.none { it.baseline > 640f && it.x > 217f })
        assertTrue(plan.lines.none { it.baseline > 740f })
    }

    @Test fun trueSizePhotoIs35By45Millimetres() {
        assertEquals(35f, Page4.photoTrueSize.width * 25.4f / 72f, 0.01f)
        assertEquals(45f, Page4.photoTrueSize.height * 25.4f / 72f, 0.01f)
        assertTrue(Page4.photoFit.height <= Page4.photoFrame.height + 0.01f)
    }

    /** Writes the exact layout so it can be previewed over the real template away from CI. */
    @Test fun writePreviewLayouts() {
        val dir = File("build/preview").apply { mkdirs() }
        fun q(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
        fun b(x: Box) = "[${x.x0},${x.y0},${x.x1},${x.y1}]"
        for (dataset in listOf(Dataset.TYPICAL, Dataset.LONGEST, Dataset.ALL_BOXES)) {
            for (photo in listOf(Photo.FIT, Photo.TRUE_SIZE)) {
                val p = Sample.plan(fitter, dataset, photo)
                File(dir, "${dataset.name}-${photo.name}.json").writeText(
                    "{\"lines\":[" + p.lines.joinToString(",") { "[${it.x},${it.baseline},${it.size},${q(it.text)}]" } +
                        "],\"ticks\":[" + p.ticks.joinToString(",", transform = ::b) +
                        "],\"photo\":" + p.photo?.let(::b) + ",\"whiteOut\":" + (p.whiteOut?.let(::b) ?: "null") + "}",
                )
            }
        }
    }
}
