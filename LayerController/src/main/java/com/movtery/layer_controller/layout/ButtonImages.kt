package com.movtery.layer_controller.layout

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.mutableIntStateOf
import java.io.File

/** User-chosen pictures for control buttons, stored per button uuid. */
object ButtonImages {
    private val version = mutableIntStateOf(0)
    val revision: Int get() = version.intValue
    private const val MAX_SIZE = 256

    private fun file(context: Context, uuid: String) = File(context.filesDir, "button_images/$uuid.png")

    fun load(context: Context, uuid: String): Bitmap? {
        val file = file(context, uuid)
        return if (file.isFile) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    fun save(context: Context, uuid: String, uri: Uri) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_SIZE * 2) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return
            val target = file(context, uuid)
            target.parentFile?.mkdirs()
            target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            version.intValue++
        }
    }

    fun remove(context: Context, uuid: String) {
        file(context, uuid).delete()
        version.intValue++
    }
}
