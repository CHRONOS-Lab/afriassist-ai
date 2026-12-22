package com.example.afriassist.actions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.core.content.ContextCompat
import com.example.afriassist.commands.ContactAliases
import com.example.afriassist.commands.normalizeText
import java.text.Normalizer

private const val NAME_COLUMN = 0
private const val NUMBER_COLUMN = 1
private const val MAX_FUZZY_DISTANCE = 2
private const val MIN_FUZZY_LENGTH = 4

data class MatchedContact(val displayName: String, val phoneNumber: String)

/** Finds the phone number of a contact using aliases, accent folding, and fuzzy matching. */
class ContactFinder(private val context: Context) {

    fun hasPermission(): Boolean {
        val result = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
        return result == PackageManager.PERMISSION_GRANTED
    }

    /** Returns the number of the best matching contact, or null when nobody matches. */
    fun findNumber(name: String): String? = findContact(name)?.phoneNumber

    /** Returns the matched contact's display name and phone number, or null when nobody matches. */
    fun findContact(name: String): MatchedContact? {
        val wanted = ContactAliases.namesFor(name).map(::foldAfricanDiacritics).toSet()
        val contacts = loadDeviceContacts()
        val exact = contacts.firstOrNull { foldAfricanDiacritics(it.displayName) in wanted }
        val partial = contacts.firstOrNull { contact ->
            val folded = foldAfricanDiacritics(contact.displayName)
            wanted.any { alias -> folded.contains(alias) }
        }
        val fuzzy = contacts.firstOrNull { contact ->
            isFuzzyMatch(foldAfricanDiacritics(contact.displayName), wanted)
        }
        return exact ?: partial ?: fuzzy
    }

    private fun loadDeviceContacts(): List<MatchedContact> {
        val results = mutableListOf<MatchedContact>()
        val projection = arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER)
        val cursor = context.contentResolver.query(Phone.CONTENT_URI, projection, null, null, null)
        cursor?.use {
            while (it.moveToNext()) {
                val rawName = it.getString(NAME_COLUMN).orEmpty().trim()
                val number = it.getString(NUMBER_COLUMN).orEmpty().trim()
                if (rawName.isNotEmpty() && number.isNotEmpty()) {
                    results.add(MatchedContact(displayName = rawName, phoneNumber = number))
                }
            }
        }
        return results
    }

    private fun isFuzzyMatch(contactName: String, wantedAliases: Set<String>): Boolean {
        val words = contactName.split(" ").filter { it.length >= MIN_FUZZY_LENGTH }
        return wantedAliases.any { alias ->
            alias.length >= MIN_FUZZY_LENGTH && words.any { word ->
                editDistance(word, alias) <= MAX_FUZZY_DISTANCE
            }
        }
    }

    private fun foldAfricanDiacritics(input: String): String {
        val normalized = normalizeText(input)
            .replace('ɓ', 'b')
            .replace('ɗ', 'd')
            .replace('ŋ', 'n')
            .replace('ɲ', 'n')
            .replace('ƴ', 'y')
        val decomposed = Normalizer.normalize(normalized, Normalizer.Form.NFD)
        return decomposed.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
    }

    private fun editDistance(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val curr = IntArray(b.length + 1)
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(curr[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            prev = curr
        }
        return prev[b.length]
    }
}
