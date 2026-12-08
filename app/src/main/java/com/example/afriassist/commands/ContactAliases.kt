package com.example.afriassist.commands

/** Names people use for the same relative, so "call my mother" can find a contact "Maman". */
object ContactAliases {
    private val groups = listOf(
        listOf("mother", "mum", "mom", "mummy", "mommy", "mama", "mere", "maman"),
        listOf("father", "dad", "daddy", "papa", "pere"),
        listOf("brother", "bro", "frere"),
        listOf("sister", "sis", "soeur")
    )

    /** Every name a contact might be saved under for this word ("mother": mum, mom, maman...). */
    fun namesFor(word: String): List<String> {
        val clean = normalizeText(word)
        return groups.firstOrNull { clean in it } ?: listOf(clean)
    }
}
