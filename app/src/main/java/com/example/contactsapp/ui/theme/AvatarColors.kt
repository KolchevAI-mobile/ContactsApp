package com.example.contactsapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.contactsapp.R

@Composable
fun avatarColorForContact(contactId: Long): Color {
    val palette = listOf(
        colorResource(R.color.avatar_blue),
        colorResource(R.color.avatar_teal),
        colorResource(R.color.avatar_orange),
        colorResource(R.color.avatar_purple),
        colorResource(R.color.avatar_green),
    )
    return palette[(contactId % palette.size).toInt()]
}