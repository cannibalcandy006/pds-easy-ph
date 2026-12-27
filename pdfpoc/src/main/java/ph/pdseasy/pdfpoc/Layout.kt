package ph.pdseasy.pdfpoc

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface

/** All numbers are PDF points from the top-left corner of the 595 x 841 page. */
data class Box(val x0: Float, val y0: Float, val x1: Float, val y1: Float) {
    val width get() = x1 - x0
    val height get() = y1 - y0
}

data class Field(val name: String, val box: Box, val maxLines: Int = 1)

object Page4 {
    const val INDEX = 3
    const val WIDTH = 595
    const val HEIGHT = 841

    val questions = listOf("34a", "34b", "35a", "35b", "36", "37", "38a", "38b", "39", "40a", "40b", "40c")

    private fun square(x: Float, y: Float) = Box(x, y, x + 8f, y + 8f)
    private fun pair(yesX: Float, yesY: Float, noX: Float, noY: Float = yesY) = square(yesX, yesY) to square(noX, noY)

    /** YES box to NO box, measured on the template's own checkbox pictures. */
    val boxes: Map<String, Pair<Box, Box>> = questions.zip(
        listOf(
            pair(375.5f, 38.3f, 431.9f), pair(375.5f, 81.5f, 431.8f), pair(374.2f, 122.4f, 433.1f),
            pair(374.2f, 166.3f, 435.7f), pair(373.4f, 220.9f, 438.5f), pair(373.5f, 263.0f, 438.5f),
            pair(374.6f, 299.3f, 443.2f), pair(375.5f, 325.4f, 444.4f, 326.0f), pair(374.2f, 356.8f, 443.2f),
            pair(374.8f, 427.9f, 444.4f), pair(374.8f, 449.6f, 443.5f), pair(374.8f, 473.5f, 443.5f),
        ),
    ).toMap()

    private fun line(name: String, x0: Float, y0: Float, y1: Float) = Field(name, Box(x0, y0, 552f, y1))

    val fields: List<Field> = listOf(
        line("34a", 387f, 65f, 75.5f), line("34b", 387f, 102f, 112.8f), line("35a", 387f, 144f, 155f),
        line("35b", 442f, 177f, 186.7f), line("35b date filed", 442f, 188.8f, 198.4f),
        line("35b status", 442f, 200f, 210f), line("36", 387f, 242f, 253.3f), line("37", 387f, 280.5f, 288.8f),
        line("38a", 442f, 308f, 317.8f), line("38b", 442f, 336f, 346.5f), line("39", 387f, 375f, 386f),
        line("40a", 476f, 435.5f, 446f), line("40b", 476f, 458.8f, 469.3f), line("40c", 476f, 479.5f, 490f),
    ) + listOf(529.8f to 548.6f, 549.4f to 568.1f, 568.9f to 587.3f).flatMapIndexed { i, (top, bottom) ->
        listOf(
            Field("reference ${i + 1} name", Box(46f, top, 237f, bottom), 2),
            Field("reference ${i + 1} address", Box(240f, top, 362f, bottom), 2),
            Field("reference ${i + 1} contact", Box(365f, top, 427.5f, bottom), 2),
        )
    } + listOf(
        Field("government ID", Box(120f, 682.5f, 216f, 697.6f)),
        Field("ID number", Box(120f, 698.8f, 216f, 714.5f)),
        Field("ID date and place", Box(120f, 715.6f, 216f, 733f)),
    )

    val photoFrame = Box(455.3f, 517.2f, 540.4f, 614.2f)

    /** The official 3.5 x 4.5 cm, centred on the printed frame. It does not fit inside the frame. */
    val photoTrueSize: Box = run {
        val w = 35f * 72f / 25.4f
        val h = 45f * 72f / 25.4f
        val cx = (photoFrame.x0 + photoFrame.x1) / 2
        val cy = (photoFrame.y0 + photoFrame.y1) / 2
        Box(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)
    }

    /** Same shape as the official photo, shrunk to fit inside the printed frame. */
    val photoFit: Box = run {
        val w = photoFrame.height * 35f / 45f
        val x = (photoFrame.x0 + photoFrame.x1 - w) / 2
        Box(x, photoFrame.y0, x + w, photoFrame.y1)
    }
}

enum class Photo { FIT, TRUE_SIZE, NONE }
enum class Dataset { TYPICAL, LONGEST, TOO_LONG, ALL_BOXES }

data class Line(val x: Float, val baseline: Float, val size: Float, val text: String)

/** What both methods draw. They differ only in how the background and these items are written. */
data class Plan(val lines: List<Line>, val ticks: List<Box>, val photo: Box?, val whiteOut: Box?)

class TooLong(val field: String) : Exception("Text does not fit: $field")
class MissingGlyph(val field: String) : Exception("The trial font cannot write a character in: $field")

const val FONT_ASSET = "DejaVuSansCondensed.ttf"

class Fitter(context: Context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.LINEAR_TEXT_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = Typeface.createFromAsset(context.assets, FONT_ASSET)
        textSize = 1000f
    }

    fun width(text: String, size: Float) = paint.measureText(text) * size / 1000f

    /** Tries 8 pt down to 6 pt. Never cuts text: it returns every word or throws. */
    fun fit(field: Field, text: String): List<Line> {
        if (text.codePoints().anyMatch { !paint.hasGlyph(String(Character.toChars(it))) }) throw MissingGlyph(field.name)
        var size = 8f
        while (size >= 6f) {
            val rows = wrap(text, size, field.box.width)
            val leading = size * 1.15f
            if (rows != null && rows.size <= field.maxLines && rows.size * leading <= field.box.height) {
                val last = field.box.y1 - size * 0.25f
                return rows.mapIndexed { i, row -> Line(field.box.x0, last - (rows.size - 1 - i) * leading, size, row) }
            }
            size -= 0.5f
        }
        throw TooLong(field.name)
    }

    private fun wrap(text: String, size: Float, max: Float): List<String>? {
        val rows = mutableListOf<String>()
        var row = ""
        for (word in text.split(' ').filter { it.isNotEmpty() }) {
            val next = if (row.isEmpty()) word else "$row $word"
            if (width(next, size) <= max) {
                row = next
            } else {
                if (row.isEmpty() || width(word, size) > max) return null
                rows += row
                row = word
            }
        }
        if (row.isNotEmpty()) rows += row
        return rows
    }
}

/** Fictional data only. No real person, ID number, address or phone number. */
object Sample {
    val typical: Map<String, String> = mapOf(
        "34a" to "Fictional: cousin in Sample Office", "34b" to "Fictional: aunt, Halimbawa LGU",
        "35a" to "Sample offense, fictional", "35b" to "Sample charge", "35b date filed" to "15/03/2019",
        "35b status" to "Dismissed (fictional)", "36" to "Sample ordinance violation", "37" to "End of contract, 2021",
        "38a" to "Sample candidate", "38b" to "Resigned 01/2022", "39" to "Japan",
        "40a" to "Sample group", "40b" to "PWD-0000-000", "40c" to "SP-0000-000",
        "reference 1 name" to "Ma. Niña Peñaflor-Dela Cruz", "reference 1 address" to "123 Mabini St., Brgy. Halimbawa, Quezon City",
        "reference 1 contact" to "0900 000 0001 nina@example.com",
        "reference 2 name" to "José Ibañez Jr.", "reference 2 address" to "Sample Building, Cebu City",
        "reference 2 contact" to "0900 000 0002",
        "reference 3 name" to "Liza Santos-Reyes", "reference 3 address" to "45 Rizal Ave., Davao City",
        "reference 3 contact" to "liza@example.com",
        "government ID" to "Sample National ID", "ID number" to "0000-0000-0000", "ID date and place" to "01/02/2020, Manila",
    )

    private val filler = "Fictional sample words ñ Dela-Cruz".split(' ')

    /** The longest text of ordinary words that each field accepts. */
    fun longest(fitter: Fitter): Map<String, String> = Page4.fields.associate { field ->
        var text = filler.first()
        var i = 1
        while (true) {
            val next = text + " " + filler[i++ % filler.size]
            if (runCatching { fitter.fit(field, next) }.isFailure) break
            text = next
        }
        field.name to text
    }

    fun plan(fitter: Fitter, dataset: Dataset, photo: Photo): Plan {
        val text = when (dataset) {
            Dataset.TYPICAL -> typical
            Dataset.LONGEST -> longest(fitter)
            Dataset.TOO_LONG -> typical + ("35a" to "This fictional explanation is far too long for one short line. ".repeat(4))
            Dataset.ALL_BOXES -> emptyMap()
        }
        val lines = Page4.fields.flatMap { f -> text[f.name]?.let { fitter.fit(f, it) }.orEmpty() }
        // Typical ticks YES for every question so each detail line has a reason to be filled.
        val ticks = when (dataset) {
            Dataset.ALL_BOXES -> Page4.boxes.values.flatMap { listOf(it.first, it.second) }
            Dataset.LONGEST -> Page4.boxes.values.map { it.second }
            else -> Page4.boxes.values.map { it.first }
        }
        val box = when (photo) {
            Photo.FIT -> Page4.photoFit
            Photo.TRUE_SIZE -> Page4.photoTrueSize
            Photo.NONE -> null
        }
        return Plan(lines, ticks, box, if (photo == Photo.FIT) Page4.photoFrame else null)
    }
}
