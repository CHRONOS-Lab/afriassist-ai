package com.example.afriassist.commands

import org.junit.Assert.assertEquals
import org.junit.Test

/** Every English and French phrase written by the Language/Test team is understood. */
class SheetPhrasesTest {
    private val parser = CommandParser()

    private val sheet: Map<CommandType, List<String>> = mapOf(
        CommandType.CALL_CONTACT to listOf(
            "Call my mother",
            "Call Mum",
            "Please call my mother",
            "Appelle ma mère",
            "Appelle maman",
            "S'il te plaît, appelle ma mère"
        ),
        CommandType.ANSWER_CALL to listOf(
            "Answer the call",
            "Pick up",
            "Accept the call",
            "Réponds à l'appel",
            "Décroche",
            "Accepte l'appel"
        ),
        CommandType.REJECT_CALL to listOf(
            "Reject the call",
            "Decline",
            "Don't answer",
            "Rejette l'appel",
            "Refuse l'appel",
            "Ne réponds pas"
        ),
        CommandType.END_CALL to listOf(
            "Hang up",
            "End the call",
            "Disconnect",
            "Raccroche",
            "Termine l'appel",
            "Mets fin à l'appel"
        ),
        CommandType.OPEN_APP to listOf(
            "Open WhatsApp",
            "Launch WhatsApp",
            "Go to WhatsApp",
            "Ouvre WhatsApp",
            "Lance WhatsApp",
            "Va sur WhatsApp"
        ),
        CommandType.SEND_TEXT to listOf(
            "Send a text",
            "Text my brother",
            "Send a message",
            "Envoie un SMS",
            "Écris à mon frère",
            "Envoie un message"
        ),
        CommandType.READ_MESSAGE to listOf(
            "Read my message",
            "Read the last message",
            "Read it to me",
            "Lis mon message",
            "Lis le dernier message",
            "Lis-le-moi"
        ),
        CommandType.VOLUME_UP to listOf(
            "Increase the volume",
            "Turn it up",
            "Make it louder",
            "Augmente le volume",
            "Monte le son",
            "Mets plus fort"
        ),
        CommandType.VOLUME_DOWN to listOf(
            "Decrease the volume",
            "Turn it down",
            "Make it quieter",
            "Baisse le volume",
            "Diminue le son",
            "Mets moins fort"
        ),
        CommandType.MUTE to listOf(
            "Mute the sound",
            "Silence the phone",
            "Turn sound off",
            "Coupe le son",
            "Mets le téléphone en silencieux",
            "Désactive le son"
        ),
        CommandType.WIFI_ON to listOf(
            "Turn on Wi-Fi",
            "Enable Wi-Fi",
            "Connect Wi-Fi",
            "Active le Wi-Fi",
            "Allume le Wi-Fi",
            "Mets le Wi-Fi"
        ),
        CommandType.WIFI_OFF to listOf(
            "Turn off Wi-Fi",
            "Disable Wi-Fi",
            "Switch Wi-Fi off",
            "Désactive le Wi-Fi",
            "Éteins le Wi-Fi",
            "Coupe le Wi-Fi"
        ),
        CommandType.BLUETOOTH_ON to listOf(
            "Turn on Bluetooth",
            "Enable Bluetooth",
            "Switch Bluetooth on",
            "Active le Bluetooth",
            "Allume le Bluetooth",
            "Mets le Bluetooth"
        ),
        CommandType.BLUETOOTH_OFF to listOf(
            "Turn off Bluetooth",
            "Disable Bluetooth",
            "Switch Bluetooth off",
            "Désactive le Bluetooth",
            "Éteins le Bluetooth",
            "Coupe le Bluetooth"
        ),
        CommandType.SET_ALARM to listOf(
            "Set an alarm for 6 AM",
            "Wake me at 6",
            "Create an alarm",
            "Mets une alarme à 6 h",
            "Réveille-moi à 6 h",
            "Crée une alarme"
        ),
        CommandType.CANCEL_ALARM to listOf(
            "Cancel my alarm",
            "Delete the alarm",
            "Turn off the alarm",
            "Annule mon alarme",
            "Supprime l'alarme",
            "Désactive l'alarme"
        ),
        CommandType.SET_TIMER to listOf(
            "Set a timer for 5 minutes",
            "Start a 5-minute timer",
            "Count down 5 minutes",
            "Mets un minuteur de 5 minutes",
            "Lance un minuteur de 5 minutes",
            "Fais un compte à rebours de 5 minutes"
        ),
        CommandType.CHECK_TIME to listOf(
            "What time is it?",
            "Tell me the time",
            "Check the time",
            "Quelle heure est-il ?",
            "Donne-moi l'heure",
            "Vérifie l'heure"
        ),
        CommandType.CHECK_DATE to listOf(
            "What is today's date?",
            "Tell me the date",
            "What's the date today?",
            "Quelle est la date aujourd'hui ?",
            "Donne-moi la date",
            "On est quel jour ?"
        ),
        CommandType.OPEN_CAMERA to listOf(
            "Open the camera",
            "Launch camera",
            "Start the camera",
            "Ouvre l'appareil photo",
            "Lance la caméra",
            "Démarre l'appareil photo"
        ),
        CommandType.TAKE_PHOTO to listOf(
            "Take a picture",
            "Capture a photo",
            "Take a photo now",
            "Prends une photo",
            "Capture une image",
            "Fais une photo maintenant"
        ),
        CommandType.OPEN_GALLERY to listOf(
            "Open my gallery",
            "Show my photos",
            "Open photos",
            "Ouvre ma galerie",
            "Montre mes photos",
            "Ouvre les photos"
        ),
        CommandType.PLAY_MUSIC to listOf(
            "Play music",
            "Play a song",
            "Start music",
            "Mets de la musique",
            "Joue une chanson",
            "Lance la musique"
        ),
        CommandType.PAUSE_MUSIC to listOf(
            "Pause the music",
            "Stop the song",
            "Pause playback",
            "Mets la musique en pause",
            "Arrête la chanson",
            "Fais une pause"
        ),
        CommandType.RESUME_MUSIC to listOf(
            "Continue the music",
            "Resume playback",
            "Play again",
            "Reprends la musique",
            "Continue la lecture",
            "Relance la musique"
        ),
        CommandType.OPEN_SETTINGS to listOf(
            "Open settings",
            "Go to settings",
            "Show phone settings",
            "Ouvre les paramètres",
            "Va dans les paramètres",
            "Affiche les paramètres du téléphone"
        ),
        CommandType.FLASHLIGHT_ON to listOf(
            "Turn on the flashlight",
            "Switch on torch",
            "Light up",
            "Allume la lampe torche",
            "Active la lampe",
            "Éclaire"
        ),
        CommandType.FLASHLIGHT_OFF to listOf(
            "Turn off the flashlight",
            "Switch off torch",
            "Turn the light off",
            "Éteins la lampe torche",
            "Désactive la lampe",
            "Coupe la lumière"
        ),
        CommandType.OPEN_CONTACTS to listOf(
            "Open my contacts",
            "Show contacts",
            "Go to contacts",
            "Ouvre mes contacts",
            "Affiche les contacts",
            "Va dans les contacts"
        ),
        CommandType.SEARCH_WEB to listOf(
            "Search the internet for…",
            "Look up…",
            "Find information about…",
            "Recherche sur Internet…",
            "Cherche…",
            "Trouve des informations sur…"
        )
    )

    @Test
    fun everyPhraseInTheSheetIsUnderstood() {
        val wrong = sheet.flatMap { (type, phrases) ->
            phrases.filter { parser.parse(it).type != type }.map { "$it should be $type" }
        }
        assertEquals(emptyList<String>(), wrong)
    }
}
