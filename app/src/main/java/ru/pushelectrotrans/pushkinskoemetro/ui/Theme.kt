package ru.pushelectrotrans.pushkinskoemetro.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF173B64)
val MetroRed = Color(0xFFD71920)
val NightBackground = Color(0xFF101820)

fun metroColorScheme(darkTheme: Boolean): ColorScheme = if (darkTheme) {
    darkColorScheme(
        primary = Color(0xFF82B6ED),
        onPrimary = NightBackground,
        background = NightBackground,
        surface = Color(0xFF1B2733),
        onSurface = Color(0xFFF1F3F5),
        onBackground = Color(0xFFF1F3F5)
    )
} else {
    lightColorScheme(
        primary = Navy,
        background = Color(0xFFF4F6F8),
        surface = Color.White,
        onSurface = Color(0xFF17212B),
        onBackground = Color(0xFF17212B)
    )
}
