package com.example.contactsapp.data.repository

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import com.example.contactsapp.data.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactsRepository @Inject constructor(
    private val contentResolver: ContentResolver,
) {

    suspend fun getContactList(): List<Contact> = withContext(Dispatchers.IO) {
        val cursor = contentResolver.query(
            Phone.CONTENT_URI,
            ContactsQuery.projection,
            null,
            null,
            ContactsQuery.SORT_ORDER,
        ) ?: return@withContext emptyList()

        cursor.use { readContactsFromCursor(it) }
    }

    private fun readContactsFromCursor(cursor: Cursor): List<Contact> {
        val contactById = mutableMapOf<Long, Contact>()
        val phoneTypeById = mutableMapOf<Long, Int>()

        val idColumn = cursor.getColumnIndexOrThrow(Phone.CONTACT_ID)
        val nameColumn = cursor.getColumnIndexOrThrow(Phone.DISPLAY_NAME)
        val numberColumn = cursor.getColumnIndexOrThrow(Phone.NUMBER)
        val typeColumn = cursor.getColumnIndexOrThrow(Phone.TYPE)
        val photoColumn = cursor.getColumnIndexOrThrow(Phone.PHOTO_URI)

        while (cursor.moveToNext()) {
            val contactId = cursor.getLong(idColumn)
            val name = cursor.getString(nameColumn)?.trim().orEmpty()
            if (name.isEmpty()) continue

            val phoneNumber = cursor.getString(numberColumn)?.trim().orEmpty()
            if (phoneNumber.isEmpty()) continue

            val phoneType = cursor.getInt(typeColumn)
            val photoUri = cursor.getString(photoColumn)?.let(Uri::parse)
            val contact = Contact(contactId, name, phoneNumber, photoUri)

            if (shouldReplacePhone(contactId, phoneType, phoneTypeById)) {
                contactById[contactId] = contact
                phoneTypeById[contactId] = phoneType
            }
        }

        return contactById.values.sortedBy { it.name.lowercase() }
    }

    private fun shouldReplacePhone(
        contactId: Long,
        newType: Int,
        phoneTypeById: Map<Long, Int>,
    ): Boolean {
        val oldType = phoneTypeById[contactId] ?: return true
        return newType == Phone.TYPE_MOBILE && oldType != Phone.TYPE_MOBILE
    }
}