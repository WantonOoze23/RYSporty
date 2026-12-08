package com.tyshko.data.device

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.validation.ValidationRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Reads an image picked by the user (gallery / camera Uri) into [ImageFile].
 * Large or unsupported images are downscaled and re-encoded as JPEG to fit the server limit.
 */
class ImageFileReader(context: Context) {

    private val resolver = context.applicationContext.contentResolver

    suspend fun read(uri: Uri): ImageFile? = withContext(Dispatchers.IO) {
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
        val mimeType = resolver.getType(uri) ?: "image/jpeg"
        val name = queryDisplayName(uri) ?: "image.jpg"

        val isSupported = mimeType in ValidationRules.IMAGE_MIME_TYPES
        if (isSupported && bytes.size <= ValidationRules.IMAGE_MAX_BYTES) {
            return@withContext ImageFile(name, mimeType, bytes)
        }
        compressToJpeg(bytes)?.let { ImageFile(name.substringBeforeLast('.') + ".jpg", "image/jpeg", it) }
    }

    private fun queryDisplayName(uri: Uri): String? =
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }

    private fun compressToJpeg(bytes: ByteArray): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_DIMENSION_PX) sampleSize *= 2

        val bitmap = BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        ) ?: return null

        return ByteArrayOutputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            bitmap.recycle()
            output.toByteArray()
        }
    }

    private companion object {
        const val MAX_DIMENSION_PX = 1920
        const val JPEG_QUALITY = 85
    }
}
