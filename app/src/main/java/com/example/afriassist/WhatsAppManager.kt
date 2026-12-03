
package com.example.afriassist

import android.content.Context
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri

object WhatsAppManager {

    private const val WHATSAPP =
        "com.whatsapp"

    private const val WHATSAPP_BUSINESS =
        "com.whatsapp.w4b"

    fun openWhatsApp(
        context: Context,
        phoneNumber: String,
        message: String = ""
    ): String {

        return openChat(
            context,
            phoneNumber,
            message,
            WHATSAPP,
            "WhatsApp"
        )
    }

    fun openWhatsAppBusiness(
        context: Context,
        phoneNumber: String,
        message: String = ""
    ): String {

        return openChat(
            context,
            phoneNumber,
            message,
            WHATSAPP_BUSINESS,
            "WhatsApp Business"
        )
    }

    private fun openChat(
        context: Context,
        phoneNumber: String,
        message: String,
        packageName: String,
        appName: String
    ): String {

        val number = phoneNumber.filter { it.isDigit() }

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

        } catch (e: ActivityNotFoundException) {

            "$appName is not installed"

        } catch (e: Exception) {

            "Unable to open $appName"
        }
    }
}

