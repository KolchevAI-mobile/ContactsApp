package com.example.contactsapp.data.repository

import android.provider.ContactsContract.CommonDataKinds.Phone

internal object ContactsQuery {

    val projection: Array<String> = arrayOf(
        Phone.CONTACT_ID,
        Phone.DISPLAY_NAME,
        Phone.NUMBER,
        Phone.TYPE,
        Phone.PHOTO_URI,
    )

    const val SORT_ORDER: String = "${Phone.DISPLAY_NAME} ASC"
}