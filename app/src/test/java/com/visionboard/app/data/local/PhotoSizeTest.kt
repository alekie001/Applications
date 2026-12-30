package com.visionboard.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoSizeTest {

    @Test
    fun smallPhotoIsNotEnlarged() {
        assertEquals(1f, photoScale(800, 600), 0f)
        assertEquals(1, photoSampleSize(800, 600))
    }

    @Test
    fun longestSideIsLimitedInEitherDirection() {
        assertEquals(0.4f, photoScale(4000, 3000), 0.0001f)
        assertEquals(0.4f, photoScale(3000, 4000), 0.0001f)
    }

    @Test
    fun largePhotoIsDecodedSmallerButNeverBelowTheLimit() {
        assertEquals(2, photoSampleSize(4000, 3000))
        assertEquals(4, photoSampleSize(8000, 6000))
        assertEquals(1, photoSampleSize(3000, 2000))
    }
}
