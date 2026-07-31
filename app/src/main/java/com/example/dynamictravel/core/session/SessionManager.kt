package com.example.dynamictravel.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(
    name = "travel_session"
)

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val threadIdKey =
        stringPreferencesKey("thread_id")

    val threadId: Flow<String> =
        context.dataStore.data.map { preferences ->
            preferences[threadIdKey]
                ?: UUID.randomUUID().toString()
        }

    suspend fun saveThreadId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[threadIdKey] = id
        }
    }

    suspend fun resetSession() {
        context.dataStore.edit { preferences ->
            preferences[threadIdKey] =
                UUID.randomUUID().toString()
        }
    }
}