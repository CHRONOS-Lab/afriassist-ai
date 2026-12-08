package com.example.afriassist.actions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandType
import com.example.afriassist.commands.normalizeText

private const val LOG_TAG = "AfriAssist"
private const val HELP_TEXT =
    "You can say: open WhatsApp, search for pizza, call Maman, reduce the brightness, volume up, mute."

/** The answer after a command: did it work, and what to tell the user. */
data class ActionResult(val success: Boolean, val message: String)

/** Runs a command on the phone. Dev 2 plugs the other actions in here. */
class ActionExecutor(private val context: Context) {
    private val quick = QuickActions(context)

    fun execute(command: Command): ActionResult = quick.run(command) ?: when (command.type) {
        CommandType.OPEN_APP -> openApp(command.argument)
        CommandType.SEARCH_WEB -> searchWeb(command.argument)
        CommandType.HELP -> ActionResult(true, HELP_TEXT)
        CommandType.UNKNOWN -> ActionResult(false, "I did not understand. Try: open WhatsApp")
        else -> ActionResult(false, "This command is not connected yet.")
    }

    private fun openApp(name: String): ActionResult {
        if (name.isBlank()) return ActionResult(false, "Which app? Try: open WhatsApp")

        val packageManager = context.packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        @Suppress("DEPRECATION")
        val apps = packageManager.queryIntentActivities(launcher, 0)

        val wanted = normalizeText(name)
        val labeled = apps.map { normalizeText(it.loadLabel(packageManager).toString()) to it }
        val match = labeled.firstOrNull { it.first == wanted }
            ?: labeled.firstOrNull { it.first.contains(wanted) }
        val launchIntent = match?.let {
            packageManager.getLaunchIntentForPackage(it.second.activityInfo.packageName)
        }

        return if (launchIntent == null) {
            ActionResult(false, "I could not find the app $name.")
        } else {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            ActionResult(true, "Opening $name.")
        }
    }

    private fun searchWeb(query: String): ActionResult {
        if (query.isBlank()) return ActionResult(false, "What should I search for?")

        val uri = Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            ActionResult(true, "Searching for $query.")
        } catch (error: ActivityNotFoundException) {
            Log.w(LOG_TAG, "No browser found", error)
            ActionResult(false, "No browser was found on this phone.")
        }
    }
}
