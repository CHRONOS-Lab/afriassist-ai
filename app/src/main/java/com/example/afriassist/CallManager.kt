
package com.example.afriassist

import android.content.Context
import android.content.Intent
import android.net.Uri

class CallManager(context: Context) {

    private val appContext = context.applicationContext

    // Open phone dialer with a number
    fun openDialer(phoneNumber: String) {

        val intent = Intent(
            Intent.ACTION_DIAL,
            Uri.parse("tel:$phoneNumber")
        )

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        appContext.startActivity(intent)
    }

    // Open phone dialer without a number
    fun openDialer() {

        val intent = Intent(Intent.ACTION_DIAL)

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        appContext.startActivity(intent)
    }
}

