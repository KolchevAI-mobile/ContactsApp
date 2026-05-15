package com.example.contactsapp.data.repository

import android.content.ContentResolver
import com.example.contactsapp.data.model.Contact
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactsRepository @Inject constructor(
    private val resolver: ContentResolver
) {
    suspend fun getContacts(): List<Contact> {
        return emptyList()
    }
}