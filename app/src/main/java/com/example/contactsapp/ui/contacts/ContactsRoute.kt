package com.example.contactsapp.ui.contacts

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.contactsapp.R
import com.example.contactsapp.core.AppConstants
import com.example.contactsapp.core.PermissionChecker
import com.example.contactsapp.data.model.Contact
import kotlinx.coroutines.launch

@Composable
fun ContactsRoute(
    viewModel: ContactsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val phoneCaller = remember { PhoneCaller(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var readPermission by remember { mutableStateOf(ReadContactsPermission.Checking) }
    var contactWaitingForCallPermission by remember { mutableStateOf<Contact?>(null) }

    val readContactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        readPermission = if (isGranted) {
            ReadContactsPermission.Granted
        } else {
            ReadContactsPermission.Denied
        }
        if (isGranted) {
            viewModel.loadContacts()
        }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        val contact = contactWaitingForCallPermission ?: return@rememberLauncherForActivityResult

        handleCallAfterPermission(
            context = context,
            isCallGranted = isGranted,
            phoneCaller = phoneCaller,
            phoneNumber = contact.phone,
            snackbarHostState = snackbarHostState,
            scope = scope,
        )
    }

    fun requestReadContactsPermission() {
        readContactsLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    fun openApplicationSettings() {
        val settingsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts(AppConstants.PACKAGE_URI_SCHEME, context.packageName, null),
        )
        context.startActivity(settingsIntent)
    }

    fun onContactClicked(contact: Contact) {
        val canCallDirectly = PermissionChecker.isGranted(context, Manifest.permission.CALL_PHONE)
        if (canCallDirectly) {
            startCallOrDialer(phoneCaller, contact.phone)
        } else {
            contactWaitingForCallPermission = contact
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_RESUME) return@LifecycleEventObserver

            val hasReadAccess = PermissionChecker.isGranted(context, Manifest.permission.READ_CONTACTS)
            if (!hasReadAccess) return@LifecycleEventObserver

            if (readPermission == ReadContactsPermission.Denied) {
                readPermission = ReadContactsPermission.Granted
                viewModel.loadContacts()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        val hasReadAccess = PermissionChecker.isGranted(context, Manifest.permission.READ_CONTACTS)
        if (hasReadAccess) {
            readPermission = ReadContactsPermission.Granted
            viewModel.loadContacts()
        } else {
            requestReadContactsPermission()
        }
    }

    ContactsScaffold(
        snackbarHostState = snackbarHostState,
        modifier = Modifier,
    ) { padding ->
        ContactsRouteContent(
            readPermission = readPermission,
            uiState = uiState,
            padding = padding,
            onRetryReadPermission = { requestReadContactsPermission() },
            onOpenSettings = { openApplicationSettings() },
            onRetryLoadContacts = { viewModel.loadContacts() },
            onContactClick = ::onContactClicked,
        )
    }
}

@Composable
private fun ContactsRouteContent(
    readPermission: ReadContactsPermission,
    uiState: ContactsUiState,
    padding: androidx.compose.foundation.layout.PaddingValues,
    onRetryReadPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetryLoadContacts: () -> Unit,
    onContactClick: (Contact) -> Unit,
) {
    val retryLabel = stringResource(R.string.action_retry)
    val settingsLabel = stringResource(R.string.action_settings)

    when (readPermission) {
        ReadContactsPermission.Checking -> ContactsLoadingContent(padding)

        ReadContactsPermission.Denied -> ContactsMessageContent(
            message = stringResource(R.string.contacts_permission_denied),
            padding = padding,
            primaryActionLabel = retryLabel,
            onPrimaryAction = onRetryReadPermission,
            secondaryActionLabel = settingsLabel,
            onSecondaryAction = onOpenSettings,
        )

        ReadContactsPermission.Granted -> ContactsDataContent(
            uiState = uiState,
            padding = padding,
            retryLabel = retryLabel,
            onRetryLoadContacts = onRetryLoadContacts,
            onContactClick = onContactClick,
        )
    }
}

@Composable
private fun ContactsDataContent(
    uiState: ContactsUiState,
    padding: androidx.compose.foundation.layout.PaddingValues,
    retryLabel: String,
    onRetryLoadContacts: () -> Unit,
    onContactClick: (Contact) -> Unit,
) {
    when (uiState) {
        ContactsUiState.Loading -> ContactsLoadingContent(padding)

        is ContactsUiState.Success -> {
            if (uiState.contacts.isEmpty()) {
                ContactsMessageContent(
                    message = stringResource(R.string.contacts_empty),
                    padding = padding,
                    primaryActionLabel = retryLabel,
                    onPrimaryAction = onRetryLoadContacts,
                )
            } else {
                ContactsScreen(
                    contacts = uiState.contacts,
                    onContactClick = onContactClick,
                    padding = padding,
                )
            }
        }

        is ContactsUiState.Error -> ContactsMessageContent(
            message = uiState.message,
            padding = padding,
            primaryActionLabel = retryLabel,
            onPrimaryAction = onRetryLoadContacts,
        )
    }
}

private fun startCallOrDialer(phoneCaller: PhoneCaller, phoneNumber: String) {
    val callStarted = phoneCaller.placeCall(phoneNumber)
    if (!callStarted) {
        phoneCaller.openDialer(phoneNumber)
    }
}

private fun handleCallAfterPermission(
    context: Context,
    isCallGranted: Boolean,
    phoneCaller: PhoneCaller,
    phoneNumber: String,
    snackbarHostState: SnackbarHostState,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    if (isCallGranted) {
        startCallOrDialer(phoneCaller, phoneNumber)
        return
    }

    scope.launch {
        snackbarHostState.showSnackbar(context.getString(R.string.call_permission_denied))
    }
    phoneCaller.openDialer(phoneNumber)
}