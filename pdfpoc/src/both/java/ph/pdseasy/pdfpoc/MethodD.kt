package ph.pdseasy.pdfpoc

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType0Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File

/** Method D: writes on a copy of the original page with PdfBox-Android. The template file is only read. */
object MethodD {
    const val AVAILABLE = true

    fun write(context: Context, template: File, pageIndex: Int, plan: Plan, out: File) {
        PDFBoxResourceLoader.init(context.applicationContext)
        val approvedTemplate = sha256(template.inputStream()) == TEMPLATE_SHA256
        PDDocument.load(template).use { source ->
            PDDocument().use { document ->
                val original = source.getPage(pageIndex)
                val page = document.importPage(original)
                page.resources = original.resources

                // This cleanup is limited to the exact, hash-approved page-4 template.
                // Synthetic smoke-test templates and unknown revisions are left untouched.
                if (approvedTemplate && pageIndex == Page4.INDEX) {
                    val removed = HiddenTextCleanup.removeConfirmedObjects(document, page)
                    check(removed == 25) {
                        "Expected 25 confirmed invisible text objects to be removed; removed $removed"
                    }
                }

                val font = context.assets.open(FONT_ASSET).use { PDType0Font.load(document, it, true) }
                val h = page.cropBox.upperRightY
                val left = page.cropBox.lowerLeftX
                PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true).use { s ->
                    s.setNonStrokingColor(0, 0, 0)
                    for (line in plan.lines) {
                        s.beginText()
                        s.setFont(font, line.size)
                        s.newLineAtOffset(left + line.x, h - line.baseline)
                        s.showText(line.text)
                        s.endText()
                    }
                    s.setStrokingColor(0, 0, 0)
                    s.setLineWidth(1.2f)
                    for (b in plan.ticks) {
                        s.moveTo(left + b.x0 + 1.5f, h - (b.y0 + 4.5f))
                        s.lineTo(left + b.x0 + 3.3f, h - (b.y1 - 1.5f))
                        s.lineTo(left + b.x1 - 1.2f, h - (b.y0 + 1.3f))
                        s.stroke()
                    }
                    plan.whiteOut?.let {
                        s.setNonStrokingColor(255, 255, 255)
                        s.addRect(left + it.x0, h - it.y1, it.width, it.height)
                        s.fill()
                    }
                    plan.photo?.let {
                        val bitmap = samplePhoto()
                        val image = JPEGFactory.createFromImage(document, bitmap, 0.92f)
                        s.drawImage(image, left + it.x0, h - it.y1, it.width, it.height)
                        bitmap.recycle()
                    }
                }
                document.save(out)
            }
        }
    }

    /** All text a PDF reader can select or search on the page. */
    fun extractText(context: Context, pdf: File, pageIndex: Int = 0): String? {
        PDFBoxResourceLoader.init(context.applicationContext)
        return PDDocument.load(pdf).use { document ->
            PDFTextStripper().apply {
                startPage = pageIndex + 1
                endPage = pageIndex + 1
            }.getText(document)
        }
    }
}
