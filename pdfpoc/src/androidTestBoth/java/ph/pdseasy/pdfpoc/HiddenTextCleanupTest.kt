package ph.pdseasy.pdfpoc

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.util.Matrix
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HiddenTextCleanupTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private data class Anchor(val x: Float, val y: Float)

    private val anchors = listOf(
        Anchor(365.47f, 793.80f), Anchor(414.79f, 794.28f), Anchor(365.71f, 767.04f),
        Anchor(365.71f, 751.78f), Anchor(417.07f, 751.78f),
        Anchor(365.47f, 712.78f), Anchor(415.99f, 712.78f),
        Anchor(365.11f, 667.66f), Anchor(415.63f, 667.66f),
        Anchor(365.47f, 615.70f), Anchor(415.99f, 615.70f),
        Anchor(365.47f, 573.31f), Anchor(415.99f, 573.31f),
        Anchor(365.47f, 536.47f), Anchor(415.99f, 536.47f),
        Anchor(365.11f, 508.75f), Anchor(415.63f, 508.75f),
        Anchor(365.47f, 479.83f), Anchor(415.99f, 479.83f),
        Anchor(365.71f, 408.91f), Anchor(417.07f, 408.91f),
        Anchor(365.71f, 385.61f), Anchor(417.07f, 385.61f),
        Anchor(365.71f, 362.33f), Anchor(417.07f, 362.33f),
    )

    @Test fun removesOnlyTheAuditedWhiteTextObjects() {
        PDFBoxResourceLoader.init(context.applicationContext)
        val template = File(context.cacheDir, "hidden-text-fixture.pdf")
        val cleaned = File(context.cacheDir, "hidden-text-cleaned.pdf")

        PDDocument().use { source ->
            val page = PDPage(PDRectangle(595f, 841f))
            source.addPage(page)
            PDPageContentStream(source, page).use { stream ->
                stream.setNonStrokingColor(255, 255, 255)
                for (anchor in anchors) {
                    stream.beginText()
                    stream.setFont(PDType1Font.HELVETICA, 8.4f)
                    stream.setTextMatrix(Matrix.getTranslateInstance(anchor.x, anchor.y))
                    stream.showText("#####")
                    stream.endText()
                }

                // White text at an unapproved position is deliberately retained.
                stream.beginText()
                stream.setFont(PDType1Font.HELVETICA, 8.4f)
                stream.setTextMatrix(Matrix.getTranslateInstance(500f, 400f))
                stream.showText("KEEP_WHITE")
                stream.endText()

                stream.setNonStrokingColor(0, 0, 0)
                stream.beginText()
                stream.setFont(PDType1Font.HELVETICA, 8.4f)
                stream.setTextMatrix(Matrix.getTranslateInstance(450f, 380f))
                stream.showText("Don't Know")
                stream.endText()
            }
            source.save(template)
        }

        val before = renderPage(template, 0, 200)
        PDDocument.load(template).use { document ->
            assertEquals(25, HiddenTextCleanup.removeConfirmedObjects(document, document.getPage(0)))
            document.save(cleaned)
        }
        val after = renderPage(cleaned, 0, 200)
        assertEquals(0.0, changedOutside(before, after, 200, emptyList()), 0.0001)
        before.recycle()
        after.recycle()

        val text = MethodD.extractText(context, cleaned)!!
        assertFalse("Audited placeholders must not remain searchable", text.contains("#####"))
        assertTrue("Unrelated white text must be retained", text.contains("KEEP_WHITE"))
        assertTrue("Visible black label must be retained", text.contains("Don't Know"))
    }
}
