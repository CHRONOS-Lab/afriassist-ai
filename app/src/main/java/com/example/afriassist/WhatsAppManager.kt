package com.example.afriassist

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

private const val LOG_TAG = "AfriAssist"
private const val LOCAL_NUMBER_LENGTH = 9
private const val LOCAL_MOBILE_PREFIX = '6'
private const val COUNTRY_CODE = "237"

object WhatsAppManager {

    private const val WHATSAPP =
        "com.whatsapp"

    private const val WHATSAPP_BUSINESS =
        "com.whatsapp.w4b"

    fun openWhatsApp(context: Context, phoneNumber: String, message: String = ""): String =
        openChat(
            context,
            phoneNumber,
            message,
            WHATSAPP,
            "WhatsApp"
        )

    fun openWhatsAppBusiness(context: Context, phoneNumber: String, message: String = ""): String =
        openChat(
            context,
            phoneNumber,
            message,
            WHATSAPP_BUSINESS,
            "WhatsApp Business"
        )

    /**
     * WhatsApp needs the country code. A local number of 9 digits that starts with 6
     * (for example 6XXXXXXXX) gets 237 in front. Other numbers are kept as they are.
     */
    private fun internationalNumber(rawNumber: String): String {
        val digits = rawNumber.filter { it.isDigit() }.removePrefix("00")
        val isLocalNumber = digits.length == LOCAL_NUMBER_LENGTH &&
            digits.startsWith(LOCAL_MOBILE_PREFIX)
        return if (isLocalNumber) COUNTRY_CODE + digits else digits
    }

    private fun openChat(
        context: Context,
        phoneNumber: String,
        message: String,
        packageName: String,
        appName: String
    ): String {
        val number = internationalNumber(phoneNumber)

        if (number.isEmpty()) {
            return "Phone number is missing"
        }

        return try {
            val text = if (message.isNotBlank()) {
                "?text=${Uri.encode(message)}"
            } else {
                ""
            }

            val uri = Uri.parse(
                "https://wa.me/$number$text"
            )

            val intent = Intent(
                Intent.ACTION_VIEW,
                uri
            ).apply {
                setPackage(packageName)
            }

            context.startActivity(intent)

            "Opening $appName chat with $number"
        } catch (error: ActivityNotFoundException) {
            Log.w(LOG_TAG, "$appName is not installed", error)
            "$appName is not installed"
        } catch (error: SecurityException) {
            Log.w(LOG_TAG, "Not allowed to open $appName", error)
            "Unable to open $appName"
        }
    }
}
