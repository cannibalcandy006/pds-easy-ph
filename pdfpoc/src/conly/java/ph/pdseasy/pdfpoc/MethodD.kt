package ph.pdseasy.pdfpoc

import android.content.Context
import java.io.File

/** Stand-in for the size comparison build, which has no PDF library. */
object MethodD {
    const val AVAILABLE = false

    fun write(context: Context, template: File, pageIndex: Int, plan: Plan, out: File): Unit =
        error("Method D is not part of this build")

    fun extractText(context: Context, pdf: File, pageIndex: Int = 0): String? = null
}
