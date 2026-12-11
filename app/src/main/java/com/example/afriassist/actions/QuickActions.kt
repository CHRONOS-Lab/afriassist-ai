package com.example.afriassist.actions

import android.content.Context
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandType

/**
 * The simple commands that only open a screen, show the time, or control music and the flashlight.
 * Returns null for every other command, so ActionExecutor handles it.
 */
class QuickActions(context: Context) {
    private val screens = SystemScreens(context)
    private val clock = ClockActions(context)
    private val media = MediaActions(context)

    private val handlers: Map<CommandType, (Command) -> ActionResult> = mapOf(
        CommandType.OPEN_SETTINGS to { _ -> screens.settings() },
        CommandType.WIFI_ON to { _ -> screens.wifi() },
        CommandType.WIFI_OFF to { _ -> screens.wifi() },
        CommandType.BLUETOOTH_ON to { _ -> screens.bluetooth() },
        CommandType.BLUETOOTH_OFF to { _ -> screens.bluetooth() },
        CommandType.OPEN_CAMERA to { _ -> screens.camera() },
        CommandType.TAKE_PHOTO to { _ -> screens.takePhoto() },
        CommandType.OPEN_GALLERY to { _ -> screens.gallery() },
        CommandType.OPEN_CONTACTS to { _ -> screens.contacts() },
        CommandType.PLAY_MUSIC to { _ -> screens.musicApp() },
        CommandType.PAUSE_MUSIC to { _ -> media.pauseMusic() },
        CommandType.RESUME_MUSIC to { _ -> media.resumeMusic() },
        CommandType.VOLUME_UP to { _ -> media.volumeUp() },
        CommandType.VOLUME_DOWN to { _ -> media.volumeDown() },
        CommandType.MUTE to { _ -> media.mute() },
        CommandType.FLASHLIGHT_ON to { _ -> media.flashlight(on = true) },
        CommandType.FLASHLIGHT_OFF to { _ -> media.flashlight(on = false) },
        CommandType.CHECK_TIME to { _ -> clock.time() },
        CommandType.CHECK_DATE to { _ -> clock.date() },
        CommandType.SET_ALARM to { command -> clock.setAlarm(command.argument) },
        CommandType.CANCEL_ALARM to { _ -> clock.showAlarms() },
        CommandType.SET_TIMER to { command -> clock.setTimer(command.argument) }
    )

    fun run(command: Command): ActionResult? = handlers[command.type]?.invoke(command)
}
