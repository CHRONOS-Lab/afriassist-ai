package com.example.afriassist.actions

import org.junit.Assert.assertEquals
import org.junit.Test

class GoogleSearchUrlTest {
    @Test
    fun buildsEncodedGoogleSearchUrl() {
        assertEquals(
            "https://www.google.com/search?q=computer+engineering+courses",
            buildGoogleSearchUrl("computer engineering courses")
        )
        assertEquals(
            "https://www.google.com/search?q=caf%C3%A9+%26+tea",
            buildGoogleSearchUrl("café & tea")
        )
    }
}
