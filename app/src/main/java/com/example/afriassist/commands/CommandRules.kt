package com.example.afriassist.commands

/** A command that is recognized when one of its phrases appears in the sentence. */
internal class SimpleRule(
    val type: CommandType,
    english: List<String>,
    french: List<String>,
    fulfulde: List<String> = emptyList(),
    val keepText: Boolean = false
) {
    /** Every phrase as it was written, to show it in a suggestion. */
    val displayPhrases: List<String> = english + french + fulfulde

    /** Every phrase, cleaned the same way as the sentence. */
    val phrases: List<String> = displayPhrases.map { compactText(normalizeText(it)) }
}

/** A command that starts with a verb and is followed by what it is about, like an app name. */
internal class ArgumentRule(
    val type: CommandType,
    prefixes: List<String>,
    suffixes: List<String> = emptyList(),
    val requireSuffix: Boolean = false,
    val keepArticles: Boolean = false
) {
    // Longest prefix first, so "search for" is tried before "search".
    val prefixes: List<String> =
        prefixes.map { normalizeText(it) }.sortedByDescending { it.length }
    val suffixes: List<String> = suffixes.map { normalizeText(it) }
}

/**
 * A command made of a thing (wifi, flashlight, volume...) and a direction (on or off, up or down).
 * It catches sentences the fixed phrases miss, like "put the flashlight on".
 */
internal class AxisRule(
    objects: List<String>,
    val positive: CommandType,
    val negative: CommandType,
    positiveWords: List<String>,
    negativeWords: List<String>
) {
    val objects: Set<String> = objects.map { normalizeText(it) }.toSet()
    val positiveWords: Set<String> = positiveWords.map { normalizeText(it) }.toSet()
    val negativeWords: Set<String> = negativeWords.map { normalizeText(it) }.toSet()
}

// Tried first: searching and WhatsApp chats ("message John on WhatsApp").
internal val firstArgumentRules = listOf(
    ArgumentRule(
        type = CommandType.SEARCH_WEB,
        prefixes = listOf(
            "search the internet for", "search the web for", "search for", "search", "look up",
            "find information about", "find info about", "google",
            "recherche sur internet", "cherche sur internet", "recherche", "rechercher",
            "cherche", "trouve des informations sur", "trouve des infos sur"
        ),
        keepArticles = true
    ),
    ArgumentRule(
        type = CommandType.WHATSAPP_CHAT,
        prefixes = listOf(
            "envoie un message a",
            "write to",
            "message",
            "ecris a",
            "ecrire a",
            "text"
        ),
        suffixes = listOf("on whatsapp", "sur whatsapp"),
        requireSuffix = true
    )
)

// Tried before contactRules: Mobile Money transfers ("send money 3000 to mum", "momo 3000 mum").
internal val moneyRules = listOf(
    ArgumentRule(
        type = CommandType.SEND_MONEY,
        prefixes = listOf(
            "send money",
            "transfer money",
            "momo",
            "orange money",
            "envoie de l argent",
            "envoyer de l argent",
            "transfere",
            "transferer",
            "neldu"
        ),
        keepArticles = true
    )
)

// Tried after the fixed phrases: calling and texting a person.
internal val contactRules = listOf(
    ArgumentRule(
        type = CommandType.CALL_CONTACT,
        prefixes = listOf(
            "call",
            "phone",
            "ring",
            "appelle",
            "appeler",
            "telephone a",
            "telephoner a"
        )
    ),
    ArgumentRule(
        type = CommandType.SEND_TEXT,
        prefixes = listOf(
            "send a text to", "send a text", "send text", "send a message to", "send a message",
            "send message", "text", "envoie un sms a", "envoie un sms", "envoie un message a",
            "envoie un message", "ecris a", "ecrire a"
        )
    )
)

// Tried last, when nothing else matched: opening an app by its name.
internal val openRules = listOf(
    ArgumentRule(
        type = CommandType.OPEN_APP,
        prefixes = listOf(
            "open", "launch", "start", "go to", "ouvre", "ouvrir", "lance", "lancer", "demarre",
            "va sur"
        )
    )
)

// The order matters: the first rule that matches wins.
// Fulfulde phrases are added to the third list of each rule when the native speakers send them.
internal val simpleRules = listOf(
    SimpleRule(
        CommandType.MOBILE_MONEY,
        english = listOf(
            "Open MoMo",
            "Open Mobile Money",
            "Open Orange Money",
            "Check balance",
            "Check airtime",
            "Check MoMo balance"
        ),
        french = listOf(
            "Ouvre MoMo",
            "Ouvre Mobile Money",
            "Ouvre Orange Money",
            "Vérifie le solde",
            "Mon solde",
            "Solde MTN",
            "Solde Orange"
        ),
        fulfulde = listOf("Ndaar ceede", "Mabit MoMo"),
        keepText = true
    ),
    SimpleRule(
        CommandType.PAUSE_MUSIC,
        english = listOf(
            "Pause the music",
            "Stop the song",
            "Pause playback",
            "Pause",
            "Stop the music"
        ),
        french = listOf(
            "Mets la musique en pause",
            "Arrête la chanson",
            "Fais une pause",
            "Arrête la musique"
        )
    ),
    SimpleRule(
        CommandType.RESUME_MUSIC,
        english = listOf(
            "Continue the music",
            "Resume playback",
            "Play again",
            "Resume",
            "Resume the music"
        ),
        french = listOf(
            "Reprends la musique",
            "Continue la lecture",
            "Relance la musique",
            "Reprends la lecture"
        )
    ),
    SimpleRule(
        CommandType.PLAY_MUSIC,
        english = listOf("Play music", "Play a song", "Start music", "Play some music"),
        french = listOf(
            "Mets de la musique",
            "Joue une chanson",
            "Lance la musique",
            "Joue de la musique"
        )
    ),
    SimpleRule(
        CommandType.REJECT_CALL,
        english = listOf("Reject the call", "Decline", "Don't answer", "Decline the call"),
        french = listOf("Rejette l'appel", "Refuse l'appel", "Ne réponds pas")
    ),
    SimpleRule(
        CommandType.ANSWER_CALL,
        english = listOf("Answer the call", "Pick up", "Accept the call", "Answer the phone"),
        french = listOf("Réponds à l'appel", "Décroche", "Accepte l'appel")
    ),
    SimpleRule(
        CommandType.END_CALL,
        english = listOf("Hang up", "End the call", "Disconnect", "End call"),
        french = listOf("Raccroche", "Termine l'appel", "Mets fin à l'appel")
    ),
    SimpleRule(
        CommandType.CANCEL_ALARM,
        english = listOf(
            "Cancel my alarm",
            "Delete the alarm",
            "Turn off the alarm",
            "Cancel the alarm"
        ),
        french = listOf("Annule mon alarme", "Supprime l'alarme", "Désactive l'alarme")
    ),
    SimpleRule(
        CommandType.SET_ALARM,
        english = listOf("Set an alarm", "Wake me", "Create an alarm", "Set the alarm"),
        french = listOf("Mets une alarme", "Réveille-moi", "Crée une alarme", "Mets l'alarme"),
        keepText = true
    ),
    SimpleRule(
        CommandType.SET_TIMER,
        english = listOf("Timer", "Count down"),
        french = listOf("Minuteur", "Compte à rebours"),
        keepText = true
    ),
    SimpleRule(
        CommandType.WIFI_OFF,
        english = listOf(
            "Turn off Wi-Fi",
            "Disable Wi-Fi",
            "Switch Wi-Fi off",
            "Wi-Fi off",
            "Turn Wi-Fi off"
        ),
        french = listOf("Désactive le Wi-Fi", "Éteins le Wi-Fi", "Coupe le Wi-Fi")
    ),
    SimpleRule(
        CommandType.WIFI_ON,
        english = listOf(
            "Turn on Wi-Fi",
            "Enable Wi-Fi",
            "Connect Wi-Fi",
            "Switch Wi-Fi on",
            "Wi-Fi on"
        ),
        french = listOf("Active le Wi-Fi", "Allume le Wi-Fi", "Mets le Wi-Fi")
    ),
    SimpleRule(
        CommandType.BLUETOOTH_OFF,
        english = listOf(
            "Turn off Bluetooth",
            "Disable Bluetooth",
            "Switch Bluetooth off",
            "Bluetooth off",
            "Turn Bluetooth off"
        ),
        french = listOf("Désactive le Bluetooth", "Éteins le Bluetooth", "Coupe le Bluetooth")
    ),
    SimpleRule(
        CommandType.BLUETOOTH_ON,
        english = listOf(
            "Turn on Bluetooth",
            "Enable Bluetooth",
            "Switch Bluetooth on",
            "Bluetooth on",
            "Turn Bluetooth on"
        ),
        french = listOf("Active le Bluetooth", "Allume le Bluetooth", "Mets le Bluetooth")
    ),
    SimpleRule(
        CommandType.FLASHLIGHT_OFF,
        english = listOf(
            "Turn off the flash", "Switch off the flashlight", "Switch off the light",
            "Turn flashlight off", "Flash off", "Disable the flashlight", "Close the flashlight",
            "Turn off the flashlight", "Switch off torch", "Turn the light off", "Flashlight off",
            "Torch off", "Turn off the torch", "Turn off the light"
        ),
        french = listOf(
            "Éteins la lampe torche",
            "Désactive la lampe",
            "Coupe la lumière",
            "Éteins la lampe",
            "Éteins la lampe de poche",
            "Éteins le flash",
            "Éteins la lumière"
        )
    ),
    SimpleRule(
        CommandType.FLASHLIGHT_ON,
        english = listOf(
            "Turn on the flashlight", "Switch on torch", "Light up", "Flashlight on", "Torch on",
            "Turn on the torch", "Turn on the light", "Turn on the flash",
            "Switch on the flashlight", "Switch on the light", "Turn flashlight on", "Flash on",
            "Enable the flashlight", "Open the flashlight"
        ),
        french = listOf(
            "Allume la lampe torche",
            "Active la lampe",
            "Éclaire",
            "Allume la lampe",
            "Allume la lampe de poche",
            "Allume le flash",
            "Allume la lumière",
            "Active la torche"
        )
    ),
    SimpleRule(
        CommandType.VOLUME_UP,
        english = listOf(
            "Increase the volume",
            "Turn it up",
            "Make it louder",
            "Volume up",
            "Louder",
            "Turn up the volume"
        ),
        french = listOf(
            "Augmente le volume",
            "Monte le son",
            "Mets plus fort",
            "Plus fort",
            "Monte le volume"
        )
    ),
    SimpleRule(
        CommandType.VOLUME_DOWN,
        english = listOf(
            "Decrease the volume",
            "Turn it down",
            "Make it quieter",
            "Volume down",
            "Quieter",
            "Turn down the volume",
            "Lower the volume",
            "Reduce the volume"
        ),
        french = listOf(
            "Baisse le volume",
            "Diminue le son",
            "Mets moins fort",
            "Moins fort",
            "Baisse le son"
        )
    ),
    SimpleRule(
        CommandType.MUTE,
        english = listOf(
            "Mute the sound",
            "Silence the phone",
            "Turn sound off",
            "Mute",
            "Silence"
        ),
        french = listOf(
            "Coupe le son",
            "Mets le téléphone en silencieux",
            "Désactive le son",
            "Silencieux"
        )
    ),
    SimpleRule(
        CommandType.BRIGHTNESS_UP,
        english = listOf("Increase brightness", "Brightness up", "More brightness", "Brighter"),
        french = listOf("Augmente la luminosité", "Plus de luminosité", "Plus lumineux")
    ),
    SimpleRule(
        CommandType.BRIGHTNESS_DOWN,
        english = listOf(
            "Reduce brightness",
            "Decrease brightness",
            "Lower brightness",
            "Brightness down",
            "Dim the screen"
        ),
        french = listOf(
            "Baisse la luminosité",
            "Diminue la luminosité",
            "Réduis la luminosité",
            "Moins lumineux"
        )
    ),
    SimpleRule(
        CommandType.CHECK_TIME,
        english = listOf(
            "What time is it",
            "Tell me the time",
            "Check the time",
            "What is the time"
        ),
        french = listOf("Quelle heure est-il", "Donne-moi l'heure", "Vérifie l'heure")
    ),
    SimpleRule(
        CommandType.CHECK_DATE,
        english = listOf(
            "What is today's date",
            "Tell me the date",
            "What's the date today",
            "What is the date",
            "Check the date"
        ),
        french = listOf("Quelle est la date", "Donne-moi la date", "On est quel jour")
    ),
    SimpleRule(
        CommandType.OPEN_CAMERA,
        english = listOf("Open the camera", "Launch camera", "Start the camera"),
        french = listOf(
            "Ouvre l'appareil photo",
            "Lance la caméra",
            "Démarre l'appareil photo",
            "Ouvre la caméra"
        )
    ),
    SimpleRule(
        CommandType.TAKE_PHOTO,
        english = listOf("Take a picture", "Capture a photo", "Take a photo", "Take a selfie"),
        french = listOf("Prends une photo", "Capture une image", "Fais une photo")
    ),
    SimpleRule(
        CommandType.OPEN_GALLERY,
        english = listOf("Open my gallery", "Show my photos", "Open photos", "Open gallery"),
        french = listOf("Ouvre ma galerie", "Montre mes photos", "Ouvre les photos")
    ),
    SimpleRule(
        CommandType.OPEN_CONTACTS,
        english = listOf("Open my contacts", "Show contacts", "Go to contacts", "Open contacts"),
        french = listOf("Ouvre mes contacts", "Affiche les contacts", "Va dans les contacts")
    ),
    SimpleRule(
        CommandType.OPEN_SETTINGS,
        english = listOf(
            "Open settings",
            "Go to settings",
            "Show phone settings",
            "Phone settings"
        ),
        french = listOf(
            "Ouvre les paramètres",
            "Va dans les paramètres",
            "Affiche les paramètres du téléphone"
        )
    ),
    SimpleRule(
        CommandType.READ_MESSAGE,
        english = listOf(
            "Read my message",
            "Read the last message",
            "Read it to me",
            "Read my messages"
        ),
        french = listOf(
            "Lis mon message",
            "Lis le dernier message",
            "Lis-le-moi",
            "Lis mes messages"
        )
    ),
    SimpleRule(
        CommandType.HELP,
        english = listOf("Help", "What can I say"),
        french = listOf("Aide", "Que puis-je dire")
    )
)

private val turnOn = listOf(
    "on", "enable", "start", "connect", "allume", "active", "activer", "mets", "demarre"
)
private val turnOff = listOf(
    "off", "disable", "stop", "disconnect", "eteins", "eteindre", "desactive", "desactiver",
    "coupe", "couper", "arrete"
)
private val raise = listOf(
    "up", "increase", "raise", "higher", "more", "brighter", "louder", "augmente", "augmenter",
    "monte", "monter", "plus"
)
private val lower = listOf(
    "down", "decrease", "lower", "reduce", "less", "dim", "dimmer", "quieter", "baisse", "baisser",
    "diminue", "diminuer", "reduis", "moins"
)

// Tried after the contact rules: a thing and a direction, in any order.
internal val axisRules = listOf(
    AxisRule(listOf("wifi"), CommandType.WIFI_ON, CommandType.WIFI_OFF, turnOn, turnOff),
    AxisRule(
        listOf("bluetooth"),
        CommandType.BLUETOOTH_ON,
        CommandType.BLUETOOTH_OFF,
        turnOn,
        turnOff
    ),
    AxisRule(
        listOf("flashlight", "flash", "torch", "torche", "lampe", "lumiere", "light"),
        CommandType.FLASHLIGHT_ON,
        CommandType.FLASHLIGHT_OFF,
        turnOn,
        turnOff
    ),
    AxisRule(
        listOf("brightness", "luminosite", "lumineux", "bright"),
        CommandType.BRIGHTNESS_UP,
        CommandType.BRIGHTNESS_DOWN,
        raise,
        lower
    ),
    AxisRule(
        listOf("volume", "sound", "son", "audio"),
        CommandType.VOLUME_UP,
        CommandType.VOLUME_DOWN,
        raise,
        lower
    )
)
