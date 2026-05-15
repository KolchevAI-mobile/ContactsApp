package com.example.contactsapp.ui.contacts

import com.example.contactsapp.core.AppConstants
import com.example.contactsapp.data.model.Contact

fun groupContactsByLetter(contacts: List<Contact>): List<Pair<Char, List<Contact>>> {
    return contacts
        .groupBy { contact ->
            contact.name.firstOrNull()?.uppercaseChar() ?: AppConstants.CONTACTS_GROUP_OTHER
        }
        .toList()
        .sortedWith(
            compareBy<Pair<Char, List<Contact>>> { (letter, _) ->
                if (letter == AppConstants.CONTACTS_GROUP_OTHER) 1 else 0
            }.thenBy { it.first },
        )
        .map { (letter, group) ->
            letter to group.sortedBy { it.name.lowercase() }
        }
}
