package ph.pdseasy.pdfpoc

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import kotlin.math.roundToInt

/** A made-up silhouette, 35 x 45 mm at 300 dpi. */
fun samplePhoto(): Bitmap {
    val bitmap = Bitmap.createBitmap(413, 531, Bitmap.Config.ARGB_8888)
    val c = Canvas(bitmap)
    c.drawColor(Color.rgb(200, 215, 235))
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(90, 100, 120) }
    c.drawCircle(206f, 200f, 105f, p)
    c.drawOval(RectF(60f, 320f, 353f, 640f), p)
    p.color = Color.BLACK
    p.style = Paint.Style.STROKE
    p.strokeWidth = 8f
    c.drawRect(4f, 4f, 409f, 527f, p)
    p.style = Paint.Style.FILL
    p.textAlign = Paint.Align.CENTER
    p.textSize = 56f
    c.drawText("SAMPLE", 206f, 60f, p)
    p.color = Color.WHITE
    c.drawText("NOT REAL", 206f, 490f, p)
    return bitmap
}

/** Renders one page onto a white bitmap at the given resolution. */
fun renderPage(pdf: File, index: Int, dpi: Int): Bitmap =
    ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
        PdfRenderer(fd).use { renderer ->
            renderer.openPage(index).use { page ->
                val bitmap = Bitmap.createBitmap(
                    (page.width * dpi / 72f).roundToInt(), (page.height * dpi / 72f).roundToInt(), Bitmap.Config.ARGB_8888,
                )
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                bitmap
            }
        }
    }

/** Method C: a picture of the template page with the data drawn over it. No library. */
fun writeMethodC(context: Context, template: File, pageIndex: Int, plan: Plan, dpi: Int, out: File) {
    val background = renderPage(template, pageIndex, dpi)
    val document = PdfDocument()
    try {
        val page = document.startPage(PdfDocument.PageInfo.Builder(Page4.WIDTH, Page4.HEIGHT, 1).create())
        val canvas = page.canvas
        val smooth = Paint(Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(background, null, RectF(0f, 0f, Page4.WIDTH.toFloat(), Page4.HEIGHT.toFloat()), smooth)
        val text = Paint(Paint.ANTI_ALIAS_FLAG or Paint.LINEAR_TEXT_FLAG or Paint.SUBPIXEL_TEXT_FLAG)
        text.typeface = Typeface.createFromAsset(context.assets, FONT_ASSET)
        for (line in plan.lines) {
            text.textSize = line.size
            canvas.drawText(line.text, line.x, line.baseline, text)
        }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 1.2f }
        for (b in plan.ticks) {
            canvas.drawLine(b.x0 + 1.5f, b.y0 + 4.5f, b.x0 + 3.3f, b.y1 - 1.5f, pen)
            canvas.drawLine(b.x0 + 3.3f, b.y1 - 1.5f, b.x1 - 1.2f, b.y0 + 1.3f, pen)
        }
        plan.whiteOut?.let { canvas.drawRect(it.x0, it.y0, it.x1, it.y1, Paint().apply { color = Color.WHITE }) }
        plan.photo?.let { canvas.drawBitmap(samplePhoto(), null, RectF(it.x0, it.y0, it.x1, it.y1), smooth) }
        document.finishPage(page)
        out.outputStream().use { document.writeTo(it) }
    } finally {
        document.close()
        background.recycle()
    }
}
