package com.example.afriassist.commands

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CommandSuggesterTest {
    private val suggester = CommandSuggester(CommandParser())

    @Test
    fun fixesATypoInTheCommand() {
        val found = suggester.suggest("turn on flaslight")
        assertEquals(CommandType.FLASHLIGHT_ON, found?.command?.type)
        assertEquals("turn on flashlight", found?.sentence)
    }

    @Test
    fun fixesATypoInTheVerb() {
        val found = suggester.suggest("opn whatsapp")
        assertEquals(Command(CommandType.OPEN_APP, "whatsapp"), found?.command)
    }

    @Test
    fun fixesSeveralTypos() {
        val found = suggester.suggest("reduse the brigtness")
        assertEquals(CommandType.BRIGHTNESS_DOWN, found?.command?.type)
        assertEquals(CommandType.VOLUME_UP, suggester.suggest("volum up")?.command?.type)
        assertEquals(CommandType.FLASHLIGHT_ON, suggester.suggest("allume la lmpe")?.command?.type)
    }

    @Test
    fun findsTheClosestKnownPhrase() {
        val found = suggester.suggest("tell time me")
        assertEquals(CommandType.CHECK_TIME, found?.command?.type)
        assertEquals("Tell me the time", found?.sentence)
    }

    @Test
    fun doesNotGuessWhenTwoCommandsAreEquallyClose() {
        assertNull(suggester.suggest("flashlight turn"))
    }

    @Test
    fun saysNothingForUnrelatedSentences() {
        assertNull(suggester.suggest("hello there my friend"))
        assertNull(suggester.suggest("blah blah"))
        assertNull(suggester.suggest(""))
    }
}
