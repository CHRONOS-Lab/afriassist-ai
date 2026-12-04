package com.example.afriassist.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class UiTextTest {
    @Test
    fun frenchUsesFrenchWords() {
        assertEquals("OUI", uiTextFor(AppLanguage.FRENCH).yes)
        assertEquals("NON", uiTextFor(AppLanguage.FRENCH).no)
    }

    @Test
    fun fulfuldeShowsEnglishUntilTheTextsAreChecked() {
        assertEquals(uiTextFor(AppLanguage.ENGLISH), uiTextFor(AppLanguage.FULFULDE))
    }

    @Test
    fun questionTemplatesAcceptAName() {
        assertEquals("Call Maman?", uiTextFor(AppLanguage.ENGLISH).askCall.replace("%s", "Maman"))
        assertEquals(
            "Appeler Maman ?",
            uiTextFor(AppLanguage.FRENCH).askCall.replace("%s", "Maman")
        )
    }
}
