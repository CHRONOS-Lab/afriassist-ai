package com.example.afriassist.commands

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactAliasesTest {
    @Test
    fun motherIsAlsoMumAndMaman() {
        val names = ContactAliases.namesFor("mother")
        assertTrue("maman" in names && "mum" in names)
        assertEquals(names, ContactAliases.namesFor("maman"))
    }

    @Test
    fun unknownNamesStayAsTheyAre() {
        assertEquals(listOf("john"), ContactAliases.namesFor("John"))
    }
}
