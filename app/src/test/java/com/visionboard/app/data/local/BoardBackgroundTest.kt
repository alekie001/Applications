package com.visionboard.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class BoardBackgroundTest {

    @Test
    fun coloursSurviveSaving() {
        val chosen = BoardBackground.Colors(0xFF112233, 0xFF445566)

        assertEquals(chosen, BoardBackground.decode(chosen.encode()))
    }

    @Test
    fun imagePathSurvivesSaving() {
        val chosen = BoardBackground.Image("file:///data/a|b.img")

        assertEquals(chosen, BoardBackground.decode(chosen.encode()))
    }

    @Test
    fun missingOrDamagedChoiceFallsBackToTheDefault() {
        assertEquals(BoardBackground.Default, BoardBackground.decode(null))
        assertEquals(BoardBackground.Default, BoardBackground.decode("colors|zz"))
        assertEquals(BoardBackground.Default, BoardBackground.decode("image|"))
    }
}
