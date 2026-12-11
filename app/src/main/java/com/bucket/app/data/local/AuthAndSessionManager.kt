package com.bucket.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bucket_preferences")

@Suppress("unused")
open class AuthAndSessionManager(private val context: Context? = null) {

    companion object {
        val KEY_AUTH_TOKEN: Preferences.Key<String> = stringPreferencesKey("key_auth_token")
        val KEY_THEME_PREFERENCE: Preferences.Key<String> = stringPreferencesKey("key_theme_preference") // LIGHT, DARK, CURATED
        val KEY_LAST_VIEWED_IDS: Preferences.Key<String> = stringPreferencesKey("key_last_viewed_ids")   // Comma-separated IDs
    }

    open val authTokenFlow: Flow<String>
        get() = context?.dataStore?.data?.map { prefs ->
            prefs[KEY_AUTH_TOKEN] ?: "token_harshil_demo_2026"
        } ?: emptyFlow()

    open val themePreferenceFlow: Flow<String>
        get() = context?.dataStore?.data?.map { prefs ->
            prefs[KEY_THEME_PREFERENCE] ?: "LIGHT"
        } ?: emptyFlow()

    open val lastViewedIdsFlow: Flow<List<String>>
        get() = context?.dataStore?.data?.map { prefs ->
            val rawIds = prefs[KEY_LAST_VIEWED_IDS] ?: "e1,e2,e3"
            if (rawIds.isEmpty()) emptyList()
            else rawIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } ?: emptyFlow()

    open suspend fun saveAuthToken(token: String) {
        context?.dataStore?.edit { prefs ->
            prefs[KEY_AUTH_TOKEN] = token
        }
    }

    open suspend fun saveThemePreference(theme: String) {
        context?.dataStore?.edit { prefs ->
            prefs[KEY_THEME_PREFERENCE] = theme
        }
    }

    open suspend fun recordLastViewedExperience(experienceId: String) {
        context?.dataStore?.edit { prefs ->
            val currentRaw = prefs[KEY_LAST_VIEWED_IDS] ?: "e1,e2,e3"
            val currentList = if (currentRaw.isEmpty()) mutableListOf()
            else currentRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()

            // Move experienceId to the top of history and deduplicate
            currentList.remove(experienceId)
            currentList.add(0, experienceId)

            // Keep top 10
            val updatedList = currentList.take(10)
            prefs[KEY_LAST_VIEWED_IDS] = updatedList.joinToString(",")
        }
    }
}
