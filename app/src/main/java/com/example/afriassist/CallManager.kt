package com.example.afriassist

import android.content.Context
import android.content.Intent
import android.net.Uri

object CallManager {

    fun openDialer(
        context: Context,
        phoneNumber: String
    ): String {

        val number = phoneNumber.trim()

        if (number.isEmpty()) {
            return "Phone number is missing"
        }

        return try {

            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.fromParts("tel", number, null)
            }

            context.startActivity(intent)

            "Opening dialer for $number"

        } catch (e: Exception) {

            "Unable to open phone dialer"
        }
    }
}


