package com.visionboard.app.data.local

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.io.InputStream

class ImageStoreTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun copiedFileHoldsTheSourceBytes() {
        val bytes = byteArrayOf(1, 2, 3, 4)

        val file = ImageStore.copyInto(bytes.inputStream(), File(temp.root, "images"))

        assertArrayEquals(bytes, file.readBytes())
    }

    @Test
    fun twoCopiesDoNotOverwriteEachOther() {
        val first = ImageStore.copyInto(byteArrayOf(1).inputStream(), temp.root)
        val second = ImageStore.copyInto(byteArrayOf(2).inputStream(), temp.root)

        assertNotEquals(first.name, second.name)
    }

    @Test
    fun failedCopyLeavesNoFileBehind() {
        val broken = object : InputStream() {
            override fun read(): Int = throw IOException("unreadable")
        }

        assertThrows(IOException::class.java) { ImageStore.copyInto(broken, temp.root) }

        assertEquals(0, temp.root.listFiles()!!.size)
    }
}
