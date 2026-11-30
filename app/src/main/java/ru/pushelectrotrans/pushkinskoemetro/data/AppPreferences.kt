package ru.pushelectrotrans.pushkinskoemetro.data

import android.content.Context
import ru.pushelectrotrans.pushkinskoemetro.model.ThemeMode

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("metro_preferences", Context.MODE_PRIVATE)

    var english: Boolean
        get() = prefs.getBoolean(KEY_ENGLISH, false)
        set(value) = prefs.edit().putBoolean(KEY_ENGLISH, value).apply()

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var favorites: Set<String>
        get() = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_FAVORITES, value).apply()

    var visited: Set<String>
        get() = prefs.getStringSet(KEY_VISITED, emptySet())?.toSet() ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_VISITED, value).apply()

    private companion object {
        const val KEY_ENGLISH = "english"
        const val KEY_THEME = "theme"
        const val KEY_FAVORITES = "favorites"
        const val KEY_VISITED = "visited"
    }
}
