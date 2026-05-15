package com.example.contactsapp.ui.contacts

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.contactsapp.R
import com.example.contactsapp.data.model.Contact
import kotlinx.coroutines.launch

private enum class ContactsPermission {
    Checking,
    Granted,
    Denied,
}

@Composable
fun ContactsRoute(
    viewModel: ContactsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var contactsPermission by remember { mutableStateOf(ContactsPermission.Checking) }
    var pendingCallContact by remember { mutableStateOf<Contact?>(null) }

    fun hasReadContacts(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    val readContactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            contactsPermission = ContactsPermission.Granted
            viewModel.loadContacts()
        } else {
            contactsPermission = ContactsPermission.Denied
        }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val contact = pendingCallContact
        pendingCallContact = null

        if (contact == null) return@rememberLauncherForActivityResult

        if (granted && !placePhoneCall(context, contact.phone)) {
            openDialer(context, contact.phone)
        } else if (!granted) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.call_permission_denied),
                )
            }
            openDialer(context, contact.phone)
        }
    }

    fun requestReadContacts() {
        readContactsLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    fun openAppSettings() {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            ),
        )
    }

    fun onContactClick(contact: Contact) {
        val canCall = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE,
        ) == PackageManager.PERMISSION_GRANTED

        if (canCall) {
            if (!placePhoneCall(context, contact.phone)) {
                openDialer(context, contact.phone)
            }
        } else {
            pendingCallContact = contact
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_RESUME) return@LifecycleEventObserver

            if (!hasReadContacts()) return@LifecycleEventObserver

            if (contactsPermission == ContactsPermission.Denied) {
                contactsPermission = ContactsPermission.Granted
                viewModel.loadContacts()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (hasReadContacts()) {
            contactsPermission = ContactsPermission.Granted
            viewModel.loadContacts()
        } else {
            requestReadContacts()
        }
    }

    ContactsScaffold(
        modifier = Modifier,
        snackbarHostState = snackbarHostState,
    ) { padding ->
        when (contactsPermission) {
            ContactsPermission.Checking -> ContactsLoadingContent(padding)

            ContactsPermission.Denied -> ContactsMessageContent(
                message = context.getString(R.string.contacts_permission_denied),
                padding = padding,
                primaryAction = context.getString(R.string.action_retry),
                onPrimaryAction = { requestReadContacts() },
                secondaryAction = context.getString(R.string.action_settings),
                onSecondaryAction = { openAppSettings() },
            )

            ContactsPermission.Granted -> when (val uiState = state) {
                ContactsUiState.Loading -> ContactsLoadingContent(padding)

                is ContactsUiState.Success -> {
                    if (uiState.contacts.isEmpty()) {
                        ContactsMessageContent(
                            message = context.getString(R.string.contacts_empty),
                            padding = padding,
                            primaryAction = context.getString(R.string.action_retry),
                            onPrimaryAction = { viewModel.loadContacts() },
                        )
                    } else {
                        ContactsScreen(
                            contacts = uiState.contacts,
                            onContactClick = ::onContactClick,
                            padding = padding,
                            showTopBar = false,
                        )
                    }
                }

                is ContactsUiState.Error -> ContactsMessageContent(
                    message = uiState.message,
                    padding = padding,
                    primaryAction = context.getString(R.string.action_retry),
                    onPrimaryAction = { viewModel.loadContacts() },
                )
            }
        }
    }
}
