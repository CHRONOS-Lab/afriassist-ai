package com.example.afriassist.actions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import com.example.afriassist.BrightnessManager
import com.example.afriassist.CallManager
import com.example.afriassist.WhatsAppManager
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandType
import com.example.afriassist.commands.normalizeText
import java.nio.charset.StandardCharsets

private const val LOG_TAG = "AfriAssist"
private const val BRIGHTNESS_STEP = 20
private const val MAX_PERCENT = 100
private const val HEX_NIBBLE_SHIFT = 4
private const val HEX_DIGITS = "0123456789ABCDEF"
private const val HELP_TEXT =
    "You can say: open WhatsApp, search for pizza, call mother, send 3000 to mum, " +
        "open momo, what time is it, turn on the flashlight, volume up."

internal fun buildGoogleSearchUrl(query: String): String =
    "https://www.google.com/search?q=" + encodeFormComponent(query)

private fun encodeFormComponent(value: String): String = buildString {
    value.toByteArray(StandardCharsets.UTF_8).forEach { byte ->
        val code = byte.toInt() and 0xFF
        when {
            code in 'a'.code..'z'.code ||
                code in 'A'.code..'Z'.code ||
                code in '0'.code..'9'.code ||
                code == '-'.code ||
                code == '_'.code ||
                code == '.'.code ||
                code == '*'.code -> append(code.toChar())

            code == ' '.code -> append('+')

            else -> {
                append('%')
                append(HEX_DIGITS[code shr HEX_NIBBLE_SHIFT])
                append(HEX_DIGITS[code and 0x0F])
            }
        }
    }
}

/** The answer after a command: did it work, and what to tell the user. */
data class ActionResult(val success: Boolean, val message: String)

/** Runs a command on the phone. The simple ones are in QuickActions. */
class ActionExecutor(private val context: Context) {
    private val quick = QuickActions(context)
    private val brightness = BrightnessManager(context)
    private val contacts = ContactFinder(context)
    private val mobileMoney = MobileMoneyManager(context)

    fun execute(command: Command): ActionResult = quick.run(command) ?: when (command.type) {
        CommandType.OPEN_APP -> openApp(command.argument)

        CommandType.SEARCH_WEB -> searchWeb(command.argument)

        CommandType.CALL_CONTACT -> callContact(command.argument)

        CommandType.WHATSAPP_CHAT -> chatWithContact(command.argument)

        CommandType.SEND_MONEY -> sendMoney(command.argument)

        CommandType.MOBILE_MONEY -> openMobileMoneyMenu(command.argument)

        CommandType.SEND_TEXT -> textContact(command.argument)

        CommandType.BRIGHTNESS_UP -> changeBrightness(BRIGHTNESS_STEP)

        CommandType.BRIGHTNESS_DOWN -> changeBrightness(-BRIGHTNESS_STEP)

        CommandType.HELP -> ActionResult(true, HELP_TEXT)

        CommandType.UNKNOWN ->
            ActionResult(false, "I did not understand. Type help to see what you can say.")

        else -> ActionResult(false, "This command is not connected yet.")
    }

    private fun sendMoney(rawArgument: String): ActionResult {
        val tokens = normalizeText(rawArgument).split(" ").filter { it.isNotBlank() }
        val amount = tokens.firstNotNullOfOrNull { it.toIntOrNull() }
        return when {
            amount == null ->
                ActionResult(false, "Please include an amount. Example: send 3000 to mum.")

            !MobileMoneyManager.isValidTransferAmount(amount) ->
                ActionResult(
                    false,
                    "Enter an amount between ${MobileMoneyManager.MIN_TRANSFER_AMOUNT} and " +
                        "${MobileMoneyManager.MAX_TRANSFER_AMOUNT} FCFA."
                )

            else -> executeValidatedTransfer(tokens, amount, contacts, mobileMoney)
        }
    }

    private fun openMobileMoneyMenu(rawQuery: String): ActionResult {
        val clean = normalizeText(rawQuery)
        val isBalance =
            "balance" in clean || "solde" in clean || "credit" in clean || "ceede" in clean
        val isOrange = "orange" in clean || "om" in clean
        val ussd = when {
            isOrange && isBalance -> "#123#"
            isBalance -> "*155#"
            isOrange -> "#150#"
            else -> "*126#"
        }
        return mobileMoney.launchUssd(ussd, "Opening Mobile Money")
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

        val uri = buildGoogleSearchUrl(query).toUri()
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            ActionResult(true, "Searching for $query.")
        } catch (error: ActivityNotFoundException) {
            Log.w(LOG_TAG, "No browser found", error)
            ActionResult(false, "No browser was found on this phone.")
        }
    }

    private fun callContact(name: String): ActionResult = withContact(name) { matched ->
        ActionResult(true, CallManager.openDialer(context, matched.phoneNumber))
    }

    private fun chatWithContact(name: String): ActionResult = withContact(name) { matched ->
        val message = WhatsAppManager.openWhatsApp(context, matched.phoneNumber)
        ActionResult(message.startsWith("Opening"), message)
    }

    private fun textContact(name: String): ActionResult = if (name.isBlank()) {
        openMessages("")
    } else {
        withContact(name) { openMessages(it.phoneNumber) }
    }

    private fun openMessages(number: String): ActionResult {
        val clean = number.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_SENDTO, "smsto:$clean".toUri())
        return context.startScreen(intent, "Opening messages.")
    }

    /** Finds the contact, then runs the action. Explains what is missing. */
    private fun withContact(name: String, action: (MatchedContact) -> ActionResult): ActionResult =
        when {
            name.isBlank() -> ActionResult(false, "Who? Please say a name.")

            !contacts.hasPermission() ->
                ActionResult(
                    false,
                    "I need the contacts permission. Please allow it and try again."
                )

            else -> contacts.findContact(name)?.let(action)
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

private fun executeValidatedTransfer(
    tokens: List<String>,
    amount: Int,
    contacts: ContactFinder,
    mobileMoney: MobileMoneyManager
): ActionResult {
    val forcedOperator = when {
        "orange" in tokens || "om" in tokens -> CameroonOperator.ORANGE
        "mtn" in tokens || "momo" in tokens -> CameroonOperator.MTN
        else -> null
    }
    val ignoredWords = setOf(
        amount.toString(), "fcfa", "cfa", "francs", "to", "for", "a", "au", "aux", "haa",
        "on", "via", "par", "with", "avec", "mtn", "momo", "orange", "om", "money"
    )
    val recipientQuery = tokens.filterNot { it in ignoredWords }.joinToString(" ")
    val matched = contacts.findContact(recipientQuery)
    return when {
        recipientQuery.isBlank() -> ActionResult(false, "Who? Please say a name.")

        !contacts.hasPermission() -> ActionResult(
            false,
            "I need the contacts permission. Please allow it and try again."
        )

        matched == null -> ActionResult(false, "I could not find a contact called $recipientQuery.")

        !MobileMoneyManager.isValidCameroonNumber(matched.phoneNumber) -> ActionResult(
            false,
            "${matched.displayName}'s phone number is not a valid 9-digit Cameroon mobile number."
        )

        else -> {
            val request = mobileMoney.buildTransferRequest(
                recipientName = matched.displayName,
                phoneNumber = matched.phoneNumber,
                amountFcfa = amount,
                forcedOperator = forcedOperator
            )
            val label = "${request.operator.label}: ${request.amountFcfa} FCFA " +
                "to ${request.recipientName}"
            mobileMoney.launchUssd(ussdCode = request.ussdCode, description = label)
        }
    }
}
