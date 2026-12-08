package com.example.afriassist.commands

/** An hour (0 to 23) and a minute (0 to 59). */
data class ClockTime(val hour: Int, val minute: Int)

private const val HALF_DAY = 12
private const val HOUR_GROUP = 1
private const val MINUTE_GROUP = 2
private const val PERIOD_GROUP = 3
private const val MAX_HOUR = 23
private const val MAX_MINUTE = 59
private const val SECONDS_PER_MINUTE = 60
private const val SECONDS_PER_HOUR = 3600

private val timeWithAmPm = Regex("""\b(\d{1,2})(?:\s(\d{2}))?\s?(am|pm)\b""")
private val timeWithH = Regex("""\b(\d{1,2})\s?h\s?(\d{2})?\b""")
private val timeAfterAt = Regex("""\b(?:at|a|pour|vers)\s(\d{1,2})(?:\s(\d{2}))?\b""")
private val hoursPattern = Regex("""\b(\d{1,3})\s?(?:hours?|heures?|hrs?)\b""")
private val minutesPattern = Regex("""\b(\d{1,3})\s?(?:minutes?|mins?)\b""")
private val secondsPattern = Regex("""\b(\d{1,3})\s?(?:seconds?|secondes?|secs?)\b""")

/** Finds a time in a normalized sentence: "6 am", "6 h", "18h30" or "at 6". Null if none. */
fun parseClockTime(text: String): ClockTime? {
    val time = timeWithAmPm.find(text)?.let { fromAmPm(it) }
        ?: timeWithH.find(text)?.let { fromHourAndMinute(it) }
        ?: timeAfterAt.find(text)?.let { fromHourAndMinute(it) }
    return time?.takeIf { it.hour <= MAX_HOUR && it.minute <= MAX_MINUTE }
}

/** Finds a length of time in a normalized sentence, in seconds: "5 minutes", "1 hour". */
fun parseSeconds(text: String): Int? {
    val hours = numberIn(hoursPattern, text)
    val minutes = numberIn(minutesPattern, text)
    val seconds = numberIn(secondsPattern, text)
    val total = hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE + seconds
    return total.takeIf { it > 0 }
}

private fun numberIn(pattern: Regex, text: String): Int =
    pattern.find(text)?.groupValues?.get(HOUR_GROUP)?.toIntOrNull() ?: 0

private fun fromHourAndMinute(match: MatchResult): ClockTime {
    val hour = match.groupValues[HOUR_GROUP].toInt()
    val minute = match.groupValues[MINUTE_GROUP].ifEmpty { "0" }.toInt()
    return ClockTime(hour, minute)
}

private fun fromAmPm(match: MatchResult): ClockTime? {
    val hour = match.groupValues[HOUR_GROUP].toInt()
    val minute = match.groupValues[MINUTE_GROUP].ifEmpty { "0" }.toInt()
    val isPm = match.groupValues[PERIOD_GROUP] == "pm"
    return when {
        hour > HALF_DAY -> null
        isPm && hour < HALF_DAY -> ClockTime(hour + HALF_DAY, minute)
        !isPm && hour == HALF_DAY -> ClockTime(0, minute)
        else -> ClockTime(hour, minute)
    }
}
