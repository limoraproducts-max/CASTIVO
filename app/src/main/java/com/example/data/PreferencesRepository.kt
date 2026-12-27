package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languageDataStore by preferencesDataStore(name = "castivo_prefs")

class PreferencesRepository(private val context: Context) {
    private val langKey = stringPreferencesKey("preferred_language")

    val selectedLanguage: Flow<AppLanguage> = context.languageDataStore.data.map { prefs ->
        val raw = prefs[langKey] ?: "EN"
        AppLanguage.entries.firstOrNull { it.code == raw } ?: AppLanguage.EN
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.languageDataStore.edit { prefs ->
            prefs[langKey] = language.code
        }
    }
}
