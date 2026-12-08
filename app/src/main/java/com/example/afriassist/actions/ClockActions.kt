package com.example.afriassist.actions

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import com.example.afriassist.commands.parseClockTime
import com.example.afriassist.commands.parseSeconds
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TWO_DIGITS = 2

/** Commands about time: the time, the date, alarms and timers. */
class ClockActions(private val context: Context) {

    fun time(): ActionResult {
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        return ActionResult(true, "It is $now.")
    }

    fun date(): ActionResult {
        val today = DateFormat.getDateInstance(DateFormat.FULL).format(Date())
        return ActionResult(true, "Today is $today.")
    }

    /** Opens the clock app with the alarm ready. The user presses OK in the clock app. */
    fun setAlarm(sentence: String): ActionResult {
        val time = parseClockTime(sentence)
        val intent = Intent(AlarmClock.ACTION_SET_ALARM)
        if (time != null) {
            intent.putExtra(AlarmClock.EXTRA_HOUR, time.hour)
            intent.putExtra(AlarmClock.EXTRA_MINUTES, time.minute)
        }
        val message = if (time == null) {
            "Opening the alarm. Please choose the time."
        } else {
            "Alarm for ${pad(time.hour)}:${pad(time.minute)}. Please check it in the clock app."
        }
        return context.startScreen(intent, message)
    }

    /** Alarms cannot be cancelled by other apps, so we open the list. */
    fun showAlarms(): ActionResult {
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS)
        return context.startScreen(intent, "Opening your alarms. Please switch it off.")
    }

    fun setTimer(sentence: String): ActionResult {
        val seconds = parseSeconds(sentence)
        val intent = Intent(AlarmClock.ACTION_SET_TIMER)
        if (seconds != null) intent.putExtra(AlarmClock.EXTRA_LENGTH, seconds)
        val message = if (seconds == null) "Opening the timer." else "Timer ready. Please check it."
        return context.startScreen(intent, message)
    }

    private fun pad(number: Int): String = number.toString().padStart(TWO_DIGITS, '0')
}
