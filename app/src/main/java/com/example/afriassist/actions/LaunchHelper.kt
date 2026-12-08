package com.example.afriassist.actions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log

private const val LOG_TAG = "AfriAssist"

/** Starts another screen or app. Tells the user when the phone has no app for it. */
internal fun Context.startScreen(intent: Intent, doneMessage: String): ActionResult = try {
    startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    ActionResult(true, doneMessage)
} catch (error: ActivityNotFoundException) {
    Log.w(LOG_TAG, "No app found for $intent", error)
    ActionResult(false, "No app on this phone can do that.")
}
