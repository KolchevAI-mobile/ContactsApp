package com.example.contactsapp.ui.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.contactsapp.R
import com.example.contactsapp.core.AppConstants
import com.example.contactsapp.data.model.Contact
import com.example.contactsapp.ui.theme.avatarColorForContact

@Composable
fun ContactsScreen(
    contacts: List<Contact>,
    onContactClick: (Contact) -> Unit,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val groupedContacts = remember(contacts) { groupContactsByLetter(contacts) }

    if (contacts.isEmpty()) {
        EmptyPlaceholder(
            message = stringResource(R.string.contacts_empty_short),
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(
            bottom = dimensionResource(R.dimen.list_bottom_padding),
        ),
    ) {
        groupedContacts.forEach { (letter, groupItems) ->
            item(key = "header_$letter") {
                SectionHeader(letter = letter)
            }
            items(
                items = groupItems,
                key = { contact -> contact.id },
            ) { contact ->
                ContactListItem(
                    contact = contact,
                    onClick = { onContactClick(contact) },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(
                        start = dimensionResource(R.dimen.divider_start_padding),
                    ),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(letter: Char) {
    Text(
        text = letter.toString(),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                horizontal = dimensionResource(R.dimen.section_header_padding_horizontal),
                vertical = dimensionResource(R.dimen.section_header_padding_vertical),
            ),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ContactListItem(
    contact: Contact,
    onClick: () -> Unit,
) {
    val rowPaddingH = dimensionResource(R.dimen.contact_row_padding_horizontal)
    val rowPaddingV = dimensionResource(R.dimen.contact_row_padding_vertical)
    val rowGap = dimensionResource(R.dimen.contact_row_gap)
    val namePhoneGap = dimensionResource(R.dimen.contact_name_phone_gap)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = rowPaddingH, vertical = rowPaddingV),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContactAvatar(contact = contact)
        Spacer(Modifier.width(rowGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = contact.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(namePhoneGap))
            Text(
                text = contact.phone,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ContactAvatar(contact: Contact) {
    val avatarSize = dimensionResource(R.dimen.contact_avatar_size)
    val fallbackLetter = contact.name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.avatar_fallback)

    if (contact.photo != null) {
        AsyncImage(
            model = contact.photo,
            contentDescription = contact.name,
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(avatarColorForContact(contact.id)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = fallbackLetter,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun EmptyPlaceholder(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun groupContactsByLetter(contacts: List<Contact>): List<Pair<Char, List<Contact>>> {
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