package com.example.contactsapp.core

fun normalizePhoneNumber(rawNumber: String): String {
    return rawNumber.filter { character -> character.isDigit() || character == '+' }
}
