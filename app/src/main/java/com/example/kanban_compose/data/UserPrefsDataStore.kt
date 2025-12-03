package com.example.kanban_compose.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.userPrefs by preferencesDataStore("user_prefs")

class UserPrefsDataStore(private val context: Context) {

    private val LAST_COLUMN = stringPreferencesKey("last_column")

    suspend fun setLastColumn(id: String) {
        context.userPrefs.edit { it[LAST_COLUMN] = id }
    }

    suspend fun getLastColumn(): String =
        context.userPrefs.data.map { it[LAST_COLUMN] ?: "" }.first()
}
