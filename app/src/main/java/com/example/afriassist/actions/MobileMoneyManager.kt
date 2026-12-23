package com.example.afriassist.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

enum class CameroonOperator(val label: String) {
    MTN("MTN MoMo"),
    ORANGE("Orange Money"),
    UNKNOWN("Mobile Money")
}

data class MoneyTransferRequest(
    val recipientName: String,
    val phoneNumber: String,
    val amountFcfa: Int,
    val operator: CameroonOperator,
    val ussdCode: String
)

/** Resolves Cameroon telecom operators (MTN vs Orange) and builds offline USSD transfer codes. */
class MobileMoneyManager(private val context: Context) {

    fun detectOperator(phoneNumber: String): CameroonOperator {
        val localNumber = normalizeCameroonNumber(phoneNumber)
        val prefix3 = if (localNumber.length >= LOCAL_NUMBER_LENGTH) {
            localNumber.take(PREFIX_LENGTH).toIntOrNull()
        } else {
            null
        }
        return when (prefix3) {
            in MTN_PREFIX_RANGE_1, in MTN_PREFIX_RANGE_2, in MTN_PREFIX_RANGE_3 ->
                CameroonOperator.MTN

            in ORANGE_PREFIX_RANGE_1, in ORANGE_PREFIX_RANGE_2 ->
                CameroonOperator.ORANGE

            else -> CameroonOperator.UNKNOWN
        }
    }

    fun buildTransferRequest(
        recipientName: String,
        phoneNumber: String,
        amountFcfa: Int,
        forcedOperator: CameroonOperator? = null
    ): MoneyTransferRequest {
        val localNumber = normalizeCameroonNumber(phoneNumber)
        require(isValidTransferAmount(amountFcfa)) {
            "Transfer amount must be between $MIN_TRANSFER_AMOUNT and $MAX_TRANSFER_AMOUNT FCFA"
        }
        require(isValidCameroonNumber(localNumber)) {
            "Recipient phone number must be a valid 9-digit Cameroon mobile number"
        }
        val operator = forcedOperator ?: detectOperator(localNumber)
        val ussdCode = when (operator) {
            CameroonOperator.ORANGE -> "#150*1*1*$localNumber*$amountFcfa#"
            CameroonOperator.MTN, CameroonOperator.UNKNOWN -> "*126*1*1*$localNumber*$amountFcfa#"
        }
        return MoneyTransferRequest(
            recipientName = recipientName,
            phoneNumber = localNumber,
            amountFcfa = amountFcfa,
            operator = operator,
            ussdCode = ussdCode
        )
    }

    fun launchUssd(ussdCode: String, description: String): ActionResult = try {
        val encodedUri = "tel:${Uri.encode(ussdCode)}".toUri()
        val intent = Intent(Intent.ACTION_DIAL, encodedUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        ActionResult(
            success = true,
            message = "$description ($ussdCode). Tap Call and enter your PIN."
        )
    } catch (_: Exception) {
        ActionResult(
            success = false,
            message = "Unable to open USSD dialer on this phone."
        )
    }

    fun normalizeCameroonNumber(raw: String): String {
        return normalizeCameroonNumberDigits(raw)
    }

    fun isValidCameroonNumber(phoneNumber: String): Boolean {
        val localNumber = normalizeCameroonNumber(phoneNumber)
        return localNumber.length == LOCAL_NUMBER_LENGTH &&
            localNumber.firstOrNull()?.digitToIntOrNull() == CAMEROON_MOBILE_PREFIX
    }

    companion object {
        private const val COUNTRY_CODE_LENGTH = 3
        private const val LOCAL_NUMBER_LENGTH = 9
        private const val FULL_INTL_LENGTH = 12
        private const val PREFIX_LENGTH = 3
        private const val CAMEROON_MOBILE_PREFIX = 6
        const val MIN_TRANSFER_AMOUNT = 100
        const val MAX_TRANSFER_AMOUNT = 1_000_000
        private val MTN_PREFIX_RANGE_1 = 650..654
        private val MTN_PREFIX_RANGE_2 = 670..679
        private val MTN_PREFIX_RANGE_3 = 680..685
        private val ORANGE_PREFIX_RANGE_1 = 655..659
        private val ORANGE_PREFIX_RANGE_2 = 690..699

        fun normalizeCameroonNumberDigits(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            return if (digits.startsWith("237") && digits.length == FULL_INTL_LENGTH) {
                digits.drop(COUNTRY_CODE_LENGTH)
            } else {
                digits
            }
        }

        fun isValidCameroonNumber(phoneNumber: String): Boolean {
            val localNumber = normalizeCameroonNumberDigits(phoneNumber)
            return localNumber.length == LOCAL_NUMBER_LENGTH &&
                localNumber.firstOrNull()?.digitToIntOrNull() == CAMEROON_MOBILE_PREFIX
        }

        fun isValidTransferAmount(amount: Int): Boolean =
            amount in MIN_TRANSFER_AMOUNT..MAX_TRANSFER_AMOUNT
    }
}
