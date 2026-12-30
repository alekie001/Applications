package com.visionboard.app.presentation.util

import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {

    @Test
    fun followsTheTimeOfDay() {
        assertEquals("Good morning", greeting(hour = 0, name = ""))
        assertEquals("Good morning", greeting(hour = 11, name = ""))
        assertEquals("Good afternoon", greeting(hour = 12, name = ""))
        assertEquals("Good evening", greeting(hour = 17, name = ""))
    }

    @Test
    fun addsOnlyTheFirstName() {
        assertEquals("Good morning, Amina", greeting(hour = 8, name = "  Amina Wanjiru "))
    }

    @Test
    fun initialsUseUpToTwoNames() {
        assertEquals("AW", initials("amina wanjiru otieno"))
        assertEquals("A", initials("Amina"))
        assertEquals("", initials("   "))
    }
}
