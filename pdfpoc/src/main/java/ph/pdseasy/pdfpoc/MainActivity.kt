package ph.pdseasy.pdfpoc

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.view.View
import android.view.WindowManager
import android.widget.*
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var column: LinearLayout
    private lateinit var status: TextView
    private var template: Uri? = null
    private var outcome: Outcome? = null
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        val scroll = ScrollView(this).apply {
            addView(column)
            setBackgroundColor(Color.WHITE)
            // Keep content clear of the status and navigation bars.
            setOnApplyWindowInsetsListener { v, insets ->
                @Suppress("DEPRECATION")
                v.setPadding(0, insets.systemWindowInsetTop, 0, insets.systemWindowInsetBottom)
                insets
            }
        }
        setContentView(scroll)
        show()
    }

    private fun button(text: String, enabled: Boolean = true, action: () -> Unit) = column.addView(
        Button(this).apply {
            this.text = text
            isAllCaps = false
            isEnabled = enabled && !busy
            setOnClickListener { action() }
        },
    )

    private fun text(value: String) = TextView(this).apply {
        text = value
        textSize = 14f
        setTextColor(Color.BLACK)
        setTextIsSelectable(true)
        column.addView(this)
    }

    private fun show(message: String = "") {
        column.removeAllViews()
        text("PDF Trial (not PDS Easy PH)\nFictional data only. Your real app and its data are not touched.")
        button("1. Choose the Excel template PDF") {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE)
            startActivityForResult(pick, PICK)
        }
        button("2. Run the trial (a few minutes)", template != null) { runTrial() }
        button("3. Save all results (ZIP)", outcome != null) {
            val save = Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/zip")
                .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE, "pdf-trial-results.zip")
            startActivityForResult(save, SAVE)
        }
        status = text(message)
        outcome?.let { result ->
            text("\nPrint at 100% on A4 (no \"fit to page\"):")
            result.files.filter { it.name.contains("typical") }.forEach { file ->
                button("Print ${file.nameWithoutExtension}") { print(file) }
            }
            text("\n" + result.report)
            result.files.filter { it.name.contains("typical-photo-fit") }.forEach { file ->
                text("\n${file.name}")
                column.addView(ImageView(this).apply {
                    setImageBitmap(renderPage(file, 0, 110))
                    adjustViewBounds = true
                })
            }
        }
    }

    private fun hashOf(uri: Uri) = sha256(contentResolver.openInputStream(uri) ?: error("Cannot read the chosen file"))

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK) return
        try {
            if (requestCode == PICK) {
                val hash = hashOf(uri)
                template = null
                outcome = null
                if (hash != TEMPLATE_SHA256) {
                    show("Refused: this is not the approved template.\nIts SHA-256 is $hash")
                    return
                }
                contentResolver.openInputStream(uri)!!.use { input ->
                    File(cacheDir, "template.pdf").outputStream().use { input.copyTo(it) }
                }
                template = uri
                show("Template accepted. SHA-256 matches. It is only read, never written.")
            } else if (requestCode == SAVE) {
                val result = outcome ?: return show("Results were lost. Run the trial again.")
                ZipOutputStream(contentResolver.openOutputStream(uri, "wt")!!).use { zip ->
                    for (file in result.files + File(cacheDir, "results/report.txt")) {
                        zip.putNextEntry(ZipEntry(file.name))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
                show("Saved.")
            }
        } catch (e: Exception) {
            show("Failed: ${e.message}")
        }
    }

    private fun runTrial() {
        val uri = template ?: return
        busy = true
        outcome = null
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        show("Starting. Keep this screen open.")
        thread {
            val result = runCatching {
                Trial(applicationContext, File(cacheDir, "template.pdf")) { hashOf(uri) }
                    .run({ step -> runOnUiThread { status.text = step } })
            }
            runOnUiThread {
                busy = false
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                outcome = result.getOrNull()
                show(result.exceptionOrNull()?.let { "Stopped: ${it.message}" } ?: "Done. Save the results, then print.")
            }
        }
    }

    private fun print(file: File) {
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                old: PrintAttributes?, new: PrintAttributes, cancel: CancellationSignal,
                callback: LayoutResultCallback, extras: Bundle?,
            ) {
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build()
                callback.onLayoutFinished(info, old != new)
            }

            override fun onWrite(
                pages: Array<out PageRange>, destination: ParcelFileDescriptor,
                cancel: CancellationSignal, callback: WriteResultCallback,
            ) {
                try {
                    file.inputStream().use { input ->
                        java.io.FileOutputStream(destination.fileDescriptor).use { input.copyTo(it) }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: java.io.IOException) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        val a4 = PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build()
        getSystemService(PrintManager::class.java).print(file.nameWithoutExtension, adapter, a4)
    }

    private companion object {
        const val PICK = 1
        const val SAVE = 2
    }
}
