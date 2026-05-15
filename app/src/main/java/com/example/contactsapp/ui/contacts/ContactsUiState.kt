package com.example.contactsapp.ui.contacts

import com.example.contactsapp.data.model.Contact

sealed interface ContactsUiState {
    data object Loading : ContactsUiState
    data class Success(val contacts: List<Contact>) : ContactsUiState
    data class Error(val message: String) : ContactsUiState
}