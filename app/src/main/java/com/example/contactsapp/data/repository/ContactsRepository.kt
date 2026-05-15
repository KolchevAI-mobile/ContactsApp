package com.example.contactsapp.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import com.example.contactsapp.data.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactsRepository @Inject constructor(
    private val resolver: ContentResolver
) {

    suspend fun getContacts(): List<Contact> = withContext(Dispatchers.IO) {
        val cursor = resolver.query(
            Phone.CONTENT_URI,
            PROJECTION,
            null,
            null,
            "${Phone.DISPLAY_NAME} ASC"
        ) ?: return@withContext emptyList()

        val contacts = mutableMapOf<Long, Contact>()
        val types = mutableMapOf<Long, Int>()

        cursor.use { c ->
            val idCol = c.getColumnIndexOrThrow(Phone.CONTACT_ID)
            val nameCol = c.getColumnIndexOrThrow(Phone.DISPLAY_NAME)
            val numberCol = c.getColumnIndexOrThrow(Phone.NUMBER)
            val typeCol = c.getColumnIndexOrThrow(Phone.TYPE)
            val photoCol = c.getColumnIndexOrThrow(Phone.PHOTO_URI)

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val name = c.getString(nameCol)?.trim().orEmpty()
                if (name.isEmpty()) continue

                val number = c.getString(numberCol)?.trim().orEmpty()
                if (number.isEmpty()) continue

                val type = c.getInt(typeCol)
                val photo = c.getString(photoCol)?.let(Uri::parse)

                val contact = Contact(id, name, number, photo)

                if (!contacts.containsKey(id)) {
                    contacts[id] = contact
                    types[id] = type
                    continue
                }

                val oldType = types[id]!!
                if (type == Phone.TYPE_MOBILE && oldType != Phone.TYPE_MOBILE) {
                    contacts[id] = contact
                    types[id] = type
                }
            }
        }

        contacts.values.sortedBy { it.name.lowercase() }
    }

    companion object {
        private val PROJECTION = arrayOf(
            Phone.CONTACT_ID,
            Phone.DISPLAY_NAME,
            Phone.NUMBER,
            Phone.TYPE,
            Phone.PHOTO_URI,
        )
    }
}