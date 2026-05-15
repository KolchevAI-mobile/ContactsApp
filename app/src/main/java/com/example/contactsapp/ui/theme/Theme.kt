package com.example.contactsapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.core.view.WindowCompat
import com.example.contactsapp.R

@Composable
fun ContactsAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colorResource(R.color.primary_blue),
            onPrimary = colorResource(R.color.on_primary),
            background = colorResource(R.color.background_light),
            onBackground = colorResource(R.color.text_primary),
            surface = colorResource(R.color.surface_light),
            onSurface = colorResource(R.color.text_primary),
            onSurfaceVariant = colorResource(R.color.text_secondary),
            outlineVariant = colorResource(R.color.divider_light),
        )
    } else {
        lightColorScheme(
            primary = colorResource(R.color.primary_blue),
            onPrimary = colorResource(R.color.on_primary),
            background = colorResource(R.color.background_light),
            onBackground = colorResource(R.color.text_primary),
            surface = colorResource(R.color.surface_light),
            onSurface = colorResource(R.color.text_primary),
            onSurfaceVariant = colorResource(R.color.text_secondary),
            outlineVariant = colorResource(R.color.divider_light),
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}