package com.example.afriassist.actions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.core.content.ContextCompat
import com.example.afriassist.commands.ContactAliases
import com.example.afriassist.commands.normalizeText

private const val NAME_COLUMN = 0
private const val NUMBER_COLUMN = 1

/** Finds the phone number of a contact from a name such as "maman" or "mother". */
class ContactFinder(private val context: Context) {

    fun hasPermission(): Boolean {
        val result = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
        return result == PackageManager.PERMISSION_GRANTED
    }

    /** Returns the number of the best matching contact, or null when nobody matches. */
    fun findNumber(name: String): String? {
        val wanted = ContactAliases.namesFor(name)
        val matches = mutableListOf<Pair<String, String>>()
        val projection = arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER)
        val cursor = context.contentResolver.query(Phone.CONTENT_URI, projection, null, null, null)
        cursor?.use {
            while (it.moveToNext()) {
                val contactName = normalizeText(it.getString(NAME_COLUMN).orEmpty())
                val number = it.getString(NUMBER_COLUMN).orEmpty()
                if (number.isNotEmpty() && wanted.any { alias -> contactName.contains(alias) }) {
                    matches.add(contactName to number)
                }
            }
        }
        val exact = matches.firstOrNull { (contactName, _) -> contactName in wanted }
        return (exact ?: matches.firstOrNull())?.second
    }
}
