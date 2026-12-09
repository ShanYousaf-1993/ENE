package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.eneDataStore: DataStore<Preferences> by preferencesDataStore(name = "ene_pos_settings")

class SettingsStore(private val context: Context) {

    private val apiUrlKey = stringPreferencesKey("google_sheets_api_url")

    val activeApiUrlFlow: Flow<String> = context.eneDataStore.data.map { prefs ->
        val customUrl = prefs[apiUrlKey]?.trim().orEmpty()
        customUrl.ifBlank { API_URL }
    }

    suspend fun saveApiUrl(url: String) {
        context.eneDataStore.edit { prefs ->
            val trimmed = url.trim()
            if (trimmed.isBlank()) {
                prefs.remove(apiUrlKey)
            } else {
                prefs[apiUrlKey] = trimmed
            }
        }
    }

    suspend fun resetToDefaultConstant() {
        context.eneDataStore.edit { prefs ->
            prefs.remove(apiUrlKey)
        }
    }
}
