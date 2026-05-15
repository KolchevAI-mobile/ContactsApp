package com.example.contactsapp.ui.contacts

import com.example.contactsapp.core.AppConstants
import com.example.contactsapp.data.model.Contact
import org.junit.Assert.assertEquals
import org.junit.Test

class ContactGroupingTest {

    @Test
    fun WHEN_contacts_have_different_first_letters_THEN_groups_are_sorted_alphabetically() {
        val contacts = listOf(
            contact(id = 1, name = "Борис"),
            contact(id = 2, name = "Анна"),
        )

        val groups = groupContactsByLetter(contacts)

        assertEquals(listOf('А', 'Б'), groups.map { it.first })
        assertEquals("Анна", groups[0].second.first().name)
        assertEquals("Борис", groups[1].second.first().name)
    }

    @Test
    fun WHEN_name_starts_with_digit_THEN_contact_goes_to_hash_group_last() {
        val contacts = listOf(
            contact(id = 1, name = "Анна"),
            contact(id = 2, name = "8-800"),
        )

        val groups = groupContactsByLetter(contacts)

        assertEquals('А', groups.first().first)
        assertEquals(AppConstants.CONTACTS_GROUP_OTHER, groups.last().first)
        assertEquals("8-800", groups.last().second.first().name)
    }

    private fun contact(id: Long, name: String) = Contact(
        id = id,
        name = name,
        phone = "+79990000000",
        photo = null,
    )
}
