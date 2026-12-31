package com.visionboard.app.presentation.share

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedImageTest {
    private val app = "com.visionboard.app"

    private fun accepts(scheme: String?, authority: String?, type: String?) =
        isAcceptableShare(scheme, authority, type, app)

    @Test fun `takes a picture another app offers`() {
        assertTrue(accepts("content", "com.canva.editor.fileprovider", "image/png"))
    }

    @Test fun `refuses a file path, which could point at the app's own data`() {
        assertFalse(accepts("file", null, "image/png"))
    }

    @Test fun `refuses the app's own content`() {
        assertFalse(accepts("content", app, "image/png"))
        assertFalse(accepts("content", "$app.provider", "image/png"))
        assertFalse(accepts("content", "0@$app.provider", "image/png"))
    }

    @Test fun `refuses anything that is not a picture`() {
        assertFalse(accepts("content", "com.other", "video/mp4"))
        assertFalse(accepts("content", "com.other", "application/pdf"))
        assertFalse(accepts("content", "com.other", null))
    }
}
