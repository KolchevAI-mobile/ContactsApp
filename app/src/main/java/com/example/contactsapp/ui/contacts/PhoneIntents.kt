package com.example.contactsapp.ui.contacts

import android.content.Context
import android.content.Intent
import android.net.Uri

internal fun phoneUri(number: String): Uri {
    val digits = number.filter { it.isDigit() || it == '+' }
    return Uri.parse("tel:$digits")
}

internal fun placePhoneCall(context: Context, phone: String): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_CALL, phoneUri(phone))
        context.startActivity(intent)
        true
    } catch (_: SecurityException) {
        false
    }
}

internal fun openDialer(context: Context, phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, phoneUri(phone))
    context.startActivity(intent)
}