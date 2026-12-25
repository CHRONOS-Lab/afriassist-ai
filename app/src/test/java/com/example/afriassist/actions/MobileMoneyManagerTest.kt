package com.example.afriassist.actions

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MobileMoneyManagerTest {
    @Test
    fun normalizesCameroonNumbers() {
        assertTrue(MobileMoneyManager.isValidCameroonNumber("237650123456"))
        assertTrue(MobileMoneyManager.isValidCameroonNumber("650123456"))
        assertTrue(MobileMoneyManager.isValidCameroonNumber("+237 650 123 456"))
    }

    @Test
    fun rejectsInvalidCameroonNumbers() {
        assertFalse(MobileMoneyManager.isValidCameroonNumber("65012345"))
        assertFalse(MobileMoneyManager.isValidCameroonNumber("123456789"))
        assertFalse(MobileMoneyManager.isValidCameroonNumber("6501234567"))
    }

    @Test
    fun validatesTransferAmountLimits() {
        assertTrue(MobileMoneyManager.isValidTransferAmount(100))
        assertTrue(MobileMoneyManager.isValidTransferAmount(1_000_000))
        assertFalse(MobileMoneyManager.isValidTransferAmount(99))
        assertFalse(MobileMoneyManager.isValidTransferAmount(1_000_001))
        assertFalse(MobileMoneyManager.isValidTransferAmount(0))
    }
}
