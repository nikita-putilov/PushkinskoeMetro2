package ru.pushelectrotrans.pushkinskoemetro.ui

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    /**
     * Returns a context whose resources use the language selected in the app,
     * independent of the system locale. Compose stringResource() reads from
     * LocalContext, so overriding it switches all strings at once.
     */
    fun localized(context: Context, english: Boolean): Context {
        val locale = if (english) Locale.ENGLISH else Locale("ru", "RU")
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)

        return context.createConfigurationContext(configuration)
    }
}
