package com.visionboard.app.data.local

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Works only in its own cache folder, so the app's data is not touched. */
class ImageStorePhotoTest {

    private val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
    private val work = File(cache, "photo_test").apply { mkdirs() }

    @After
    fun cleanUp() {
        work.deleteRecursively()
    }

    private fun jpeg(width: Int, height: Int, orientation: Int? = null): File {
        val file = File(work, "source.jpg")
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        if (orientation != null) {
            ExifInterface(file.path).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
                saveAttributes()
            }
        }
        return file
    }

    private fun sizeOfCopy(source: File): Pair<Int, Int> {
        val copy = source.inputStream().use { ImageStore.copyPhoto(it, File(work, "out")) }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(copy.path, bounds)
        return bounds.outWidth to bounds.outHeight
    }

    @Test
    fun largePhotoIsShrunk() {
        assertEquals(1600 to 1200, sizeOfCopy(jpeg(4000, 3000)))
    }

    @Test
    fun rotatedPhotoIsSavedUpright() {
        assertEquals(1200 to 1600, sizeOfCopy(jpeg(4000, 3000, ExifInterface.ORIENTATION_ROTATE_90)))
    }

    @Test
    fun smallPhotoIsKeptByteForByte() {
        val source = jpeg(400, 300)

        val copy = source.inputStream().use { ImageStore.copyPhoto(it, File(work, "out")) }

        assertArrayEquals(source.readBytes(), copy.readBytes())
    }

    @Test
    fun fileThatIsNotAnImageIsKept() {
        val source = File(work, "notes.txt").apply { writeText("not a picture") }

        val copy = source.inputStream().use { ImageStore.copyPhoto(it, File(work, "out")) }

        assertTrue(copy.readBytes().contentEquals(source.readBytes()))
    }
}
