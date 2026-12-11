package com.example.afriassist.actions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.afriassist.BrightnessManager
import com.example.afriassist.CallManager
import com.example.afriassist.WhatsAppManager
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandType
import com.example.afriassist.commands.normalizeText

private const val LOG_TAG = "AfriAssist"
private const val BRIGHTNESS_STEP = 20
private const val MAX_PERCENT = 100
private const val HELP_TEXT =
    "You can say: open WhatsApp, search for pizza, call mother, what time is it, " +
        "turn on the flashlight, volume up, set a timer for 5 minutes."

/** The answer after a command: did it work, and what to tell the user. */
data class ActionResult(val success: Boolean, val message: String)

/** Runs a command on the phone. The simple ones are in QuickActions. */
class ActionExecutor(private val context: Context) {
    private val quick = QuickActions(context)
    private val brightness = BrightnessManager(context)
    private val contacts = ContactFinder(context)

    fun execute(command: Command): ActionResult = quick.run(command) ?: when (command.type) {
        CommandType.OPEN_APP -> openApp(command.argument)

        CommandType.SEARCH_WEB -> searchWeb(command.argument)

        CommandType.CALL_CONTACT -> callContact(command.argument)

        CommandType.WHATSAPP_CHAT -> chatWithContact(command.argument)

        CommandType.SEND_TEXT -> textContact(command.argument)

        CommandType.BRIGHTNESS_UP -> changeBrightness(BRIGHTNESS_STEP)

        CommandType.BRIGHTNESS_DOWN -> changeBrightness(-BRIGHTNESS_STEP)

        CommandType.HELP -> ActionResult(true, HELP_TEXT)

        CommandType.UNKNOWN ->
            ActionResult(false, "I did not understand. Type help to see what you can say.")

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

    private fun callContact(name: String): ActionResult = withNumber(name) { number ->
        ActionResult(true, CallManager.openDialer(context, number))
    }

    private fun chatWithContact(name: String): ActionResult = withNumber(name) { number ->
        val message = WhatsAppManager.openWhatsApp(context, number)
        ActionResult(message.startsWith("Opening"), message)
    }

    private fun textContact(name: String): ActionResult =
        if (name.isBlank()) openMessages("") else withNumber(name, ::openMessages)

    private fun openMessages(number: String): ActionResult {
        val clean = number.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$clean"))
        return context.startScreen(intent, "Opening messages.")
    }

    /** Finds the number of the contact, then does the action. Explains what is missing. */
    private fun withNumber(name: String, action: (String) -> ActionResult): ActionResult = when {
        name.isBlank() -> ActionResult(false, "Who? Please say a name.")

        !contacts.hasPermission() ->
            ActionResult(false, "I need the contacts permission. Please allow it and try again.")

        else -> contacts.findNumber(name)?.let(action)
            ?: ActionResult(false, "I could not find a contact called $name.")
    }

    private fun changeBrightness(step: Int): ActionResult {
        if (!brightness.hasPermission()) {
            brightness.requestPermission()
            return ActionResult(false, "Please allow AfriAssist to change settings, then retry.")
        }
        val target = (brightness.getBrightnessPercent() + step).coerceIn(0, MAX_PERCENT)
        return if (brightness.setBrightness(target)) {
            ActionResult(true, "Brightness at $target%.")
        } else {
            ActionResult(false, "I could not change the brightness.")
        }
    }
}
