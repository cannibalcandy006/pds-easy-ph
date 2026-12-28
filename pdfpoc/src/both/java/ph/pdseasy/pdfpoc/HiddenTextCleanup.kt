package ph.pdseasy.pdfpoc

import com.tom_roush.pdfbox.contentstream.operator.Operator
import com.tom_roush.pdfbox.cos.COSBase
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.cos.COSNumber
import com.tom_roush.pdfbox.pdfparser.PDFStreamParser
import com.tom_roush.pdfbox.pdfwriter.ContentStreamWriter
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDStream
import kotlin.math.abs

/**
 * Removes only the 25 white placeholder text objects confirmed in the fingerprinted
 * CS Form 212 Revised 2026 page 4 template. It does not remove text by string alone.
 *
 * The exact template fingerprint is checked by MethodD before this is called. Coordinates,
 * effective nonstroking colour and text rendering mode are all checked again here.
 */
internal object HiddenTextCleanup {
    private const val COORDINATE_TOLERANCE = 0.03f
    private const val WHITE_TOLERANCE = 0.0001f

    private data class Anchor(val x: Float, val y: Float)

    private val confirmedAnchors = listOf(
        Anchor(365.47f, 793.80f),
        Anchor(414.79f, 794.28f),
        Anchor(365.71f, 767.04f),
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

    private sealed class FillColor {
        data class Gray(val value: Float) : FillColor()
        data class Rgb(val red: Float, val green: Float, val blue: Float) : FillColor()
        data class Cmyk(val cyan: Float, val magenta: Float, val yellow: Float, val black: Float) : FillColor()
        object Unknown : FillColor()

        fun isWhite(): Boolean = when (this) {
            is Gray -> abs(value - 1f) <= WHITE_TOLERANCE
            is Rgb -> abs(red - 1f) <= WHITE_TOLERANCE &&
                abs(green - 1f) <= WHITE_TOLERANCE && abs(blue - 1f) <= WHITE_TOLERANCE
            is Cmyk -> abs(cyan) <= WHITE_TOLERANCE && abs(magenta) <= WHITE_TOLERANCE &&
                abs(yellow) <= WHITE_TOLERANCE && abs(black) <= WHITE_TOLERANCE
            Unknown -> false
        }
    }

    private data class GraphicsState(
        val fill: FillColor = FillColor.Gray(0f),
        val textRenderingMode: Int = 0,
    )

    /** Rewrites the page, dropping only complete BT..ET objects at the audited white-text anchors. */
    fun removeConfirmedObjects(document: PDDocument, page: PDPage): Int {
        val parser = PDFStreamParser(page)
        parser.parse()
        val tokens = parser.tokens

        var state = GraphicsState()
        val graphicsStack = mutableListOf<GraphicsState>()
        val operands = mutableListOf<COSBase>()
        var textObjectStart = -1
        var textMatrixAnchor: Anchor? = null
        var textShowIsWhiteFill = true
        var hasTextShow = false
        val rangesToRemove = mutableListOf<IntRange>()
        val seen = mutableSetOf<Int>()

        fun numberAt(index: Int): Float? = (operands.getOrNull(index) as? COSNumber)?.floatValue()
        fun matchingAnchor(anchor: Anchor): Int = confirmedAnchors.indexOfFirst {
            abs(it.x - anchor.x) <= COORDINATE_TOLERANCE &&
                abs(it.y - anchor.y) <= COORDINATE_TOLERANCE
        }

        tokens.forEachIndexed { index, token ->
            if (token !is Operator) {
                if (token is COSBase) operands += token
                return@forEachIndexed
            }

            when (token.name) {
                "q" -> graphicsStack += state.copy()
                "Q" -> {
                    check(graphicsStack.isNotEmpty()) { "Malformed PDF: unmatched Q operator" }
                    state = graphicsStack.removeAt(graphicsStack.lastIndex)
                }
                "g" -> state = state.copy(fill = numberAt(0)?.let(FillColor::Gray) ?: FillColor.Unknown)
                "rg" -> state = state.copy(
                    fill = if (operands.size >= 3) FillColor.Rgb(
                        numberAt(0) ?: Float.NaN, numberAt(1) ?: Float.NaN, numberAt(2) ?: Float.NaN,
                    ) else FillColor.Unknown,
                )
                "k" -> state = state.copy(
                    fill = if (operands.size >= 4) FillColor.Cmyk(
                        numberAt(0) ?: Float.NaN, numberAt(1) ?: Float.NaN,
                        numberAt(2) ?: Float.NaN, numberAt(3) ?: Float.NaN,
                    ) else FillColor.Unknown,
                )
                "cs", "sc", "scn" -> state = state.copy(fill = FillColor.Unknown)
                "Tr" -> state = state.copy(textRenderingMode = numberAt(0)?.toInt() ?: -1)
                "BT" -> {
                    check(textObjectStart == -1) { "Malformed PDF: nested BT operator" }
                    textObjectStart = index
                    textMatrixAnchor = null
                    textShowIsWhiteFill = true
                    hasTextShow = false
                }
                "Tm" -> if (textObjectStart != -1 && textMatrixAnchor == null && operands.size >= 6) {
                    val x = numberAt(4)
                    val y = numberAt(5)
                    if (x != null && y != null) textMatrixAnchor = Anchor(x, y)
                }
                "Tj", "TJ", "'", "\"" -> if (textObjectStart != -1) {
                    hasTextShow = true
                    if (!state.fill.isWhite() || state.textRenderingMode != 0) {
                        textShowIsWhiteFill = false
                    }
                }
                "ET" -> if (textObjectStart != -1) {
                    val anchorIndex = textMatrixAnchor?.let(::matchingAnchor) ?: -1
                    if (anchorIndex >= 0) {
                        check(seen.add(anchorIndex)) {
                            "Duplicate hidden-text anchor at ${confirmedAnchors[anchorIndex]}"
                        }
                        check(hasTextShow && textShowIsWhiteFill) {
                            "Audited placeholder at ${confirmedAnchors[anchorIndex]} no longer has white fill text"
                        }
                        rangesToRemove += textObjectStart..index
                    }
                    textObjectStart = -1
                    textMatrixAnchor = null
                }
            }
            operands.clear()
        }

        check(textObjectStart == -1) { "Malformed PDF: unterminated BT text object" }
        check(seen.isEmpty() || seen.size == confirmedAnchors.size) {
            "Only ${seen.size} of ${confirmedAnchors.size} audited hidden-text objects were found"
        }
        if (rangesToRemove.isEmpty()) return 0

        val remove = BooleanArray(tokens.size)
        rangesToRemove.forEach { range -> range.forEach { remove[it] = true } }
        val filtered = tokens.filterIndexed { index, _ -> !remove[index] }

        val stream = PDStream(document)
        stream.createOutputStream(COSName.FLATE_DECODE).use { output ->
            ContentStreamWriter(output).writeTokens(filtered)
        }
        page.setContents(stream)
        return rangesToRemove.size
    }
}
