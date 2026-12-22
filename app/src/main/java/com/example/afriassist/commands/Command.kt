package com.example.afriassist.commands

/** Every command the app knows, plus UNKNOWN for sentences we do not understand. */
enum class CommandType {
    OPEN_APP,
    SEARCH_WEB,
    CALL_CONTACT,
    WHATSAPP_CHAT,
    SEND_MONEY,
    MOBILE_MONEY,
    BRIGHTNESS_UP,
    BRIGHTNESS_DOWN,
    VOLUME_UP,
    VOLUME_DOWN,
    MUTE,
    HELP,
    ANSWER_CALL,
    REJECT_CALL,
    END_CALL,
    SEND_TEXT,
    READ_MESSAGE,
    WIFI_ON,
    WIFI_OFF,
    BLUETOOTH_ON,
    BLUETOOTH_OFF,
    SET_ALARM,
    CANCEL_ALARM,
    SET_TIMER,
    CHECK_TIME,
    CHECK_DATE,
    OPEN_CAMERA,
    TAKE_PHOTO,
    OPEN_GALLERY,
    PLAY_MUSIC,
    PAUSE_MUSIC,
    RESUME_MUSIC,
    OPEN_SETTINGS,
    FLASHLIGHT_ON,
    FLASHLIGHT_OFF,
    OPEN_CONTACTS,
    UNKNOWN
}

/** What the user wants (type) and what it is about (argument), such as an app name. */
data class Command(val type: CommandType, val argument: String = "")
