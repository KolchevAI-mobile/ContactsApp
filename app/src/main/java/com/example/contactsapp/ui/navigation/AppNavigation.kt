package com.example.contactsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.contactsapp.ui.contacts.ContactsRoute

object Routes {
    const val CONTACTS = "contacts"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.CONTACTS
    ) {
        composable(Routes.CONTACTS) {
            ContactsRoute()
        }
    }
}