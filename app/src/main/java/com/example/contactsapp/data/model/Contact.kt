package com.example.contactsapp.data.model

import android.net.Uri

data class Contact(
    val id: Long,
    val name: String,
    val phone: String,
    val photo: Uri?
)