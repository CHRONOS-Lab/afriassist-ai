package com.example.afriassist

import androidx.activity.ComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sentinel for the CI: proves that JVM unit tests run and see the app's main source set.
 */
class CiSentinelTest {

    @Test
    fun mainActivity_isOnTheTestClasspath() {
        val activity = Class.forName("com.example.afriassist.MainActivity")

        assertEquals("com.example.afriassist", activity.packageName)
    }

    @Test
    fun mainActivity_isAComponentActivity() {
        assertTrue(ComponentActivity::class.java.isAssignableFrom(MainActivity::class.java))
    }
}
