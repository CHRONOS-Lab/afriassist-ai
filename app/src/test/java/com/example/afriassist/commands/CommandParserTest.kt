package com.example.afriassist.commands

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandParserTest {
    private val parser = CommandParser()

    @Test
    fun opensAppsInEnglishAndFrench() {
        assertEquals(Command(CommandType.OPEN_APP, "whatsapp"), parser.parse("Open WhatsApp"))
        assertEquals(Command(CommandType.OPEN_APP, "whatsapp"), parser.parse("ouvre WhatsApp"))
        assertEquals(Command(CommandType.OPEN_APP, "camera"), parser.parse("launch the camera"))
    }

    @Test
    fun searchesTheWeb() {
        assertEquals(
            Command(CommandType.SEARCH_WEB, "computer engineering courses"),
            parser.parse("search for computer engineering courses")
        )
        assertEquals(
            Command(CommandType.SEARCH_WEB, "des recettes de poulet"),
            parser.parse("cherche des recettes de poulet")
        )
    }

    @Test
    fun callsAContactAndIgnoresFillerWords() {
        assertEquals(Command(CommandType.CALL_CONTACT, "maman"), parser.parse("appelle vite maman"))
        assertEquals(Command(CommandType.CALL_CONTACT, "maman"), parser.parse("Call Maman please"))
        assertEquals(
            Command(CommandType.CALL_CONTACT, "maman"),
            parser.parse("appelle maman s'il te plaît")
        )
    }

    @Test
    fun opensAWhatsAppChat() {
        assertEquals(
            Command(CommandType.WHATSAPP_CHAT, "john"),
            parser.parse("message John on WhatsApp")
        )
        assertEquals(
            Command(CommandType.WHATSAPP_CHAT, "elisabeth"),
            parser.parse("écris à Elisabeth sur WhatsApp")
        )
    }

    @Test
    fun changesBrightnessAndVolume() {
        assertEquals(CommandType.BRIGHTNESS_DOWN, parser.parse("Reduce the brightness").type)
        assertEquals(CommandType.BRIGHTNESS_UP, parser.parse("augmente la luminosité").type)
        assertEquals(CommandType.VOLUME_UP, parser.parse("volume up").type)
        assertEquals(CommandType.VOLUME_UP, parser.parse("plus fort").type)
        assertEquals(CommandType.VOLUME_DOWN, parser.parse("baisse le son").type)
        assertEquals(CommandType.MUTE, parser.parse("mute").type)
        assertEquals(CommandType.HELP, parser.parse("help").type)
    }

    @Test
    fun doesNotGuessWhenItDoesNotUnderstand() {
        assertEquals(CommandType.UNKNOWN, parser.parse("blah blah").type)
        assertEquals(CommandType.UNKNOWN, parser.parse("   ").type)
    }

    @Test
    fun keepsFulfuldeLetters() {
        assertEquals("ɓe ɗum", normalizeText("Ɓe, ɗum!"))
    }
}
