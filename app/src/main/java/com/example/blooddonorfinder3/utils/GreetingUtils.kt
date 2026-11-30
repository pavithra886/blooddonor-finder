package com.example.blooddonorfinder3.utils

import java.util.Calendar

/**
 * Reusable utility to compute time-of-day appropriate greetings.
 *
 * Rules:
 *  - 05:00 to 11:59 -> "Good morning"
 *  - 12:00 to 16:59 -> "Good afternoon"
 *  - 17:00 to 20:59 -> "Good evening"
 *  - 21:00 to 04:59 -> "Good night"
 */
object GreetingUtils {

    /**
     * Returns a greeting string based on the local time of day.
     * Appends the user's name if available, e.g. "Good evening, Pavi".
     *
     * @param userName Display name of the user (optional)
     * @param hourOfDay Explicit hour 0..23 (optional, for testing)
     */
    fun getGreeting(userName: String? = null, hourOfDay: Int? = null): String {
        val hour = hourOfDay ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val prefix = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Good night"
        }

        val name = userName?.trim().orEmpty()
        return if (name.isNotEmpty() && !name.equals("User", ignoreCase = true)) {
            "$prefix, $name"
        } else {
            prefix
        }
    }
}

