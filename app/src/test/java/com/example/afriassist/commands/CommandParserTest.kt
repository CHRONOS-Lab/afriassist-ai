package com.example.afriassist.commands

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandParserTest {
    private val parser = CommandParser()

    @Test
    fun opensAppsInEnglishAndFrench() {
        assertEquals(Command(CommandType.OPEN_APP, "whatsapp"), parser.parse("Open WhatsApp"))
        assertEquals(Command(CommandType.OPEN_APP, "whatsapp"), parser.parse("ouvre WhatsApp"))
        assertEquals(Command(CommandType.OPEN_APP, "whatsapp"), parser.parse("Go to WhatsApp"))
        assertEquals(CommandType.OPEN_CAMERA, parser.parse("launch the camera").type)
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
        assertEquals(Command(CommandType.CALL_CONTACT, "mother"), parser.parse("Call my mother"))
        assertEquals(
            Command(CommandType.CALL_CONTACT, "mere"),
            parser.parse("S'il te plaît, appelle ma mère")
        )
    }

    @Test
    fun separatesWhatsAppChatsFromTextMessages() {
        assertEquals(
            Command(CommandType.WHATSAPP_CHAT, "john"),
            parser.parse("message John on WhatsApp")
        )
        assertEquals(
            Command(CommandType.WHATSAPP_CHAT, "elisabeth"),
            parser.parse("écris à Elisabeth sur WhatsApp")
        )
        assertEquals(Command(CommandType.SEND_TEXT, "brother"), parser.parse("Text my brother"))
        assertEquals(Command(CommandType.SEND_TEXT, "frere"), parser.parse("Écris à mon frère"))
    }

    @Test
    fun keepsTheTimeForAlarmsAndTimers() {
        assertEquals(CommandType.SET_ALARM, parser.parse("Set an alarm for 6 AM").type)
        assertEquals("set an alarm for 6 am", parser.parse("Set an alarm for 6 AM").argument)
        assertEquals(CommandType.SET_TIMER, parser.parse("Set a timer for 5 minutes").type)
        assertEquals("", parser.parse("Open settings").argument)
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
    fun understandsWifiWithOrWithoutTheDash() {
        assertEquals(CommandType.WIFI_ON, parser.parse("turn on wifi").type)
        assertEquals(CommandType.WIFI_OFF, parser.parse("Coupe le Wi-Fi").type)
    }

    @Test
    fun doesNotGuessWhenItDoesNotUnderstand() {
        assertEquals(CommandType.UNKNOWN, parser.parse("blah blah").type)
        assertEquals(CommandType.UNKNOWN, parser.parse("   ").type)
    }

    @Test
    fun rejectsMalformedTransferAmounts() {
        assertEquals(CommandType.UNKNOWN, parser.parse("send -3000 to mum").type)
        assertEquals(CommandType.UNKNOWN, parser.parse("send 3000.50 to mum").type)
        assertEquals(CommandType.SEND_MONEY, parser.parse("send 3000 to mum").type)
    }

    @Test
    fun keepsFulfuldeLetters() {
        assertEquals("ɓe ɗum", normalizeText("Ɓe, ɗum!"))
    }

    @Test
    fun understandsWordsWrittenInSeveralWays() {
        assertEquals(CommandType.FLASHLIGHT_ON, parser.parse("turn on flash light").type)
        assertEquals(CommandType.FLASHLIGHT_OFF, parser.parse("Turn off flash light").type)
        assertEquals(CommandType.FLASHLIGHT_ON, parser.parse("put the flashlight on").type)
        assertEquals(CommandType.FLASHLIGHT_ON, parser.parse("switch on the torch").type)
        assertEquals(CommandType.FLASHLIGHT_ON, parser.parse("Allume la lampe de poche").type)
        assertEquals(CommandType.BLUETOOTH_ON, parser.parse("enable blue tooth please").type)
        assertEquals(CommandType.WIFI_OFF, parser.parse("wi-fi off").type)
        assertEquals(CommandType.OPEN_APP, parser.parse("open what's app").type)
    }

    @Test
    fun understandsBrightnessAndVolumeInOtherWords() {
        assertEquals(CommandType.BRIGHTNESS_UP, parser.parse("increase the screen brightness").type)
        assertEquals(CommandType.BRIGHTNESS_DOWN, parser.parse("lower the brightness a bit").type)
        assertEquals(CommandType.BRIGHTNESS_DOWN, parser.parse("reduce brightness").type)
        assertEquals(CommandType.VOLUME_DOWN, parser.parse("make the volume lower").type)
        assertEquals(CommandType.VOLUME_UP, parser.parse("turn the volume up").type)
        assertEquals(CommandType.VOLUME_UP, parser.parse("plus de son").type)
    }

    @Test
    fun doesNotConfuseThingsThatNeedAName() {
        assertEquals(Command(CommandType.CALL_CONTACT, "son"), parser.parse("call son"))
        assertEquals(
            Command(CommandType.SEARCH_WEB, "flashlight apps"),
            parser.parse("search flashlight apps")
        )
        assertEquals(CommandType.UNKNOWN, parser.parse("the wifi is slow").type)
    }
}
