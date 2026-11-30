package ru.pushelectrotrans.pushkinskoemetro.ui

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    /**
     * Applies the selected language to the Activity's Resources themselves.
     *
     * Overriding Compose's LocalContext is not enough: dialogs (AlertDialog / Dialog)
     * create their own AndroidComposeView and restore LocalContext from the window,
     * so their strings stayed in the system language. Updating Resources globally
     * makes every composable — including dialogs — resolve the right strings.
     */
    fun apply(context: Context, english: Boolean) {
        val locale = if (english) Locale.ENGLISH else Locale("ru", "RU")
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)

        @Suppress("DEPRECATION")
        context.resources.updateConfiguration(
            configuration,
            context.resources.displayMetrics
        )
    }
}
