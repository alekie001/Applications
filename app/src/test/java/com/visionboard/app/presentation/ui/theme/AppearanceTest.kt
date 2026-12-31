package com.visionboard.app.presentation.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceTest {

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    private fun check(name: String, text: Color, background: Color, least: Float = 4.5f) =
        assertTrue("$name is ${contrast(text, background)}", contrast(text, background) >= least)

    @Test
    fun textIsReadableInEveryAppearance() {
        for ((name, c) in mapOf("light" to LightColors, "dark" to DarkColors, "reading" to ReadingColors)) {
            for ((place, background) in mapOf("page" to c.page, "card" to c.card, "popup" to c.popup)) {
                check("$name ink on $place", c.ink, background)
                check("$name muted on $place", c.inkMuted, background)
                check("$name accent on $place", c.accent, background)
                check("$name error on $place", c.error, background)
            }
            check("$name ink on highlight", c.ink, c.highlight)
            check("$name on accent", c.onAccent, c.accent)
            check("$name login text on page", c.loginText, c.page)
            check("$name login text on field", c.loginText, c.loginField)
            check("$name ink on field", c.ink, c.loginField)
        }
    }

    @Test
    fun fixedColoursAreReadable() {
        for (tab in listOf(GreenPale, GreenSoft, BrandGreen, White)) check("note tab", InkOnLight, tab)
        for (ribbon in listOf(GreenDeep, GreenDark, InkOnLight)) check("ribbon", White, ribbon)
    }

    @Test
    fun headingsAreReadableOnAnyBoardColour() {
        for (r in 0..10) for (g in 0..10) for (b in 0..10) {
            val background = Color(r / 10f, g / 10f, b / 10f)
            check("$background", readableOn(background), background, least = 3f)
        }
    }

    @Test
    fun followsThePhoneOnlyWhenAsked() {
        assertEquals(DarkColors, Appearance.SYSTEM.colors(phoneIsDark = true))
        assertEquals(LightColors, Appearance.SYSTEM.colors(phoneIsDark = false))
        assertEquals(LightColors, Appearance.LIGHT.colors(phoneIsDark = true))
        assertEquals(ReadingColors, Appearance.READING.colors(phoneIsDark = true))
    }

    @Test
    fun anUnknownChoiceFollowsThePhone() {
        assertEquals(Appearance.READING, Appearance.from("READING"))
        assertEquals(Appearance.SYSTEM, Appearance.from(null))
        assertEquals(Appearance.SYSTEM, Appearance.from("OTHER"))
    }
}
