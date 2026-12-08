package com.example.afriassist.commands

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeParsingTest {
    @Test
    fun findsAClockTime() {
        assertEquals(ClockTime(6, 0), parseClockTime(normalizeText("Set an alarm for 6 AM")))
        assertEquals(ClockTime(6, 0), parseClockTime(normalizeText("Wake me at 6")))
        assertEquals(ClockTime(6, 0), parseClockTime(normalizeText("Mets une alarme à 6 h")))
        assertEquals(ClockTime(18, 30), parseClockTime(normalizeText("Réveille-moi à 18h30")))
        assertEquals(ClockTime(18, 30), parseClockTime(normalizeText("alarm at 6:30 pm")))
        assertEquals(ClockTime(0, 15), parseClockTime(normalizeText("alarm 12:15 am")))
    }

    @Test
    fun givesNothingWhenThereIsNoValidTime() {
        assertNull(parseClockTime(normalizeText("Create an alarm")))
        assertNull(parseClockTime(normalizeText("alarm at 27")))
    }

    @Test
    fun findsALengthOfTime() {
        assertEquals(300, parseSeconds(normalizeText("Set a timer for 5 minutes")))
        assertEquals(300, parseSeconds(normalizeText("Start a 5-minute timer")))
        assertEquals(300, parseSeconds(normalizeText("Fais un compte à rebours de 5 minutes")))
        assertEquals(5400, parseSeconds(normalizeText("timer 1 hour 30 minutes")))
        assertNull(parseSeconds(normalizeText("Set a timer")))
    }
}
