package com.example.blooddonorfinder3

import com.example.blooddonorfinder3.utils.GreetingUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingUtilsTest {

    @Test
    fun testGreetingTimeBandsWithName() {
        // 05:00 to 11:59 -> Good morning
        assertEquals("Good morning, Pavi", GreetingUtils.getGreeting("Pavi", 5))
        assertEquals("Good morning, Pavi", GreetingUtils.getGreeting("Pavi", 11))

        // 12:00 to 16:59 -> Good afternoon
        assertEquals("Good afternoon, Pavi", GreetingUtils.getGreeting("Pavi", 12))
        assertEquals("Good afternoon, Pavi", GreetingUtils.getGreeting("Pavi", 16))

        // 17:00 to 20:59 -> Good evening
        assertEquals("Good evening, Pavi", GreetingUtils.getGreeting("Pavi", 17))
        assertEquals("Good evening, Pavi", GreetingUtils.getGreeting("Pavi", 20))

        // 21:00 to 04:59 -> Good night
        assertEquals("Good night, Pavi", GreetingUtils.getGreeting("Pavi", 21))
        assertEquals("Good night, Pavi", GreetingUtils.getGreeting("Pavi", 23))
        assertEquals("Good night, Pavi", GreetingUtils.getGreeting("Pavi", 0))
        assertEquals("Good night, Pavi", GreetingUtils.getGreeting("Pavi", 4))
    }

    @Test
    fun testGreetingWithoutName() {
        assertEquals("Good morning", GreetingUtils.getGreeting("", 9))
        assertEquals("Good afternoon", GreetingUtils.getGreeting(null, 14))
        assertEquals("Good evening", GreetingUtils.getGreeting("  ", 18))
        assertEquals("Good night", GreetingUtils.getGreeting(null, 22))
    }
}

