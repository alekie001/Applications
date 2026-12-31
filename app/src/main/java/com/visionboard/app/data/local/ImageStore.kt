package com.visionboard.app.data.local

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File
import java.io.InputStream
import java.net.URI
import java.util.UUID

/** Longest side kept. Enough for a phone screen, and small enough for Google's 25 MB backup limit. */
private const val MAX_SIDE = 1600
private const val QUALITY = 85
private const val SMALL_ENOUGH_BYTES = 1_000_000L

fun photoScale(width: Int, height: Int): Float = minOf(1f, MAX_SIDE.toFloat() / maxOf(width, height))

/** Largest power of two the decoder can divide by without going under [MAX_SIDE]. */
fun photoSampleSize(width: Int, height: Int): Int {
    var sample = 1
    while (maxOf(width, height) / (sample * 2) >= MAX_SIDE) sample *= 2
    return sample
}

/**
 * Keeps a private copy of picked images. The picker's URI permission is temporary,
 * so saving the URI itself would lose the image after a restart.
 */
object ImageStore {

    /** Copies a picked photo and shrinks it. */
    fun copyPhoto(input: InputStream, dir: File): File = copyInto(input, dir).also(::shrink)

    fun copyInto(input: InputStream, dir: File): File {
        dir.mkdirs()
        val file = File(dir, "${UUID.randomUUID()}.img")
        try {
            file.outputStream().use { input.copyTo(it) }
        } catch (e: Exception) {
            file.delete()
            throw e
        }
        return file
    }

    /** Deletes a photo saved here, given its file address. Anything else is ignored. */
    fun delete(address: String?) {
        val file = address?.takeIf { it.startsWith("file:") }?.let { runCatching { File(URI(it)) }.getOrNull() }
        if (file?.extension == "img") file.delete()
    }

    /**
     * Rewrites a large or rotated photo as an upright, smaller WebP (which keeps transparency).
     * Anything that cannot be processed is left as it was.
     */
    private fun shrink(file: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width <= 0 || height <= 0) return

        val orientation = runCatching {
            ExifInterface(file.path)
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val upright = orientation == ExifInterface.ORIENTATION_NORMAL ||
            orientation == ExifInterface.ORIENTATION_UNDEFINED
        if (upright && photoScale(width, height) == 1f && file.length() <= SMALL_ENOUGH_BYTES) return

        val options = BitmapFactory.Options().apply { inSampleSize = photoSampleSize(width, height) }
        val decoded = BitmapFactory.decodeFile(file.path, options) ?: return
        val scale = photoScale(decoded.width, decoded.height)
        val matrix = orientationMatrix(orientation).apply { postScale(scale, scale) }
        val result = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

        val smaller = File(file.path + ".tmp")
        @Suppress("DEPRECATION") // WEBP_LOSSY needs API 30; this is the same format on 26+.
        val written = runCatching {
            smaller.outputStream().use { result.compress(Bitmap.CompressFormat.WEBP, QUALITY, it) }
        }.getOrDefault(false)
        if (!written || !smaller.renameTo(file)) smaller.delete()
    }

    private fun orientationMatrix(orientation: Int) = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { postRotate(90f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { postRotate(270f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
        }
    }
}
