package ph.pdseasy.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import java.io.File
import java.util.UUID

/** Profile photos, kept in app-private storage. The profile stores only the file name. */
object Photos {
    private fun folder(context: Context) = File(context.filesDir, "photos").apply { mkdirs() }

    fun file(context: Context, name: String) = File(folder(context), name)

    fun import(context: Context, profileId: String, source: Uri): String {
        val name = "$profileId-${UUID.randomUUID()}"
        val input = checkNotNull(context.contentResolver.openInputStream(source))
        input.use { from -> file(context, name).outputStream().use { from.copyTo(it) } }
        return name
    }

    /** A small preview. Returns null if the file is missing or not an image. */
    fun preview(context: Context, name: String): Bitmap? = runCatching {
        val file = file(context, name)
        if (Build.VERSION.SDK_INT >= 28) {
            // ImageDecoder also applies the photo's rotation.
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
                decoder.setTargetSampleSize(maxOf(1, info.size.width / 600))
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            val options = BitmapFactory.Options().apply { inSampleSize = maxOf(1, bounds.outWidth / 600) }
            BitmapFactory.decodeFile(file.path, options)
        }
    }.getOrNull()

    fun deleteAll(context: Context, profileId: String) {
        folder(context).listFiles()?.filter { it.name.startsWith("$profileId-") }?.forEach { it.delete() }
    }
}
