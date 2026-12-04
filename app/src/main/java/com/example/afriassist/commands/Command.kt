package com.example.afriassist.commands

/** The 10 command names agreed by the whole team, plus UNKNOWN for sentences we do not understand. */
enum class CommandType {
    OPEN_APP,
    SEARCH_WEB,
    CALL_CONTACT,
    WHATSAPP_CHAT,
    BRIGHTNESS_UP,
    BRIGHTNESS_DOWN,
    VOLUME_UP,
    VOLUME_DOWN,
    MUTE,
    HELP,
    UNKNOWN
}

/** What the user wants (type) and what it is about (argument), such as an app name. */
data class Command(val type: CommandType, val argument: String = "")
