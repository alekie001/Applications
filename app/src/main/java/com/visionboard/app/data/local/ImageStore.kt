package com.visionboard.app.data.local

import java.io.File
import java.io.InputStream
import java.util.UUID

/**
 * Keeps a private copy of picked images. The picker's URI permission is temporary,
 * so saving the URI itself would lose the image after a restart.
 */
object ImageStore {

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
}
