package com.example.contactsapp.ui.contacts

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.contactsapp.core.AppConstants

class PhoneCaller(private val context: Context) {

    fun placeCall(phoneNumber: String): Boolean {
        return try {
            context.startActivity(Intent(Intent.ACTION_CALL, buildTelUri(phoneNumber)))
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun openDialer(phoneNumber: String) {
        context.startActivity(Intent(Intent.ACTION_DIAL, buildTelUri(phoneNumber)))
    }

    private fun buildTelUri(rawNumber: String): Uri {
        val normalized = rawNumber.filter { it.isDigit() || it == '+' }
        return Uri.parse(AppConstants.TEL_SCHEME + normalized)
    }
}