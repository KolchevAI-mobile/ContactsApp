package com.example.contactsapp.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactsapp.R
import com.example.contactsapp.data.repository.ContactsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val repository: ContactsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<ContactsUiState>(ContactsUiState.Loading)
    val state: StateFlow<ContactsUiState> = _state.asStateFlow()

    fun loadContacts() {
        viewModelScope.launch {
            _state.value = ContactsUiState.Loading
            try {
                val contacts = repository.getContacts()
                _state.value = ContactsUiState.Success(contacts)
            } catch (e: Exception) {
                _state.value = ContactsUiState.Error(
                    e.message ?: "${R.string.error_message_standart}"
                )
            }
        }
    }
}