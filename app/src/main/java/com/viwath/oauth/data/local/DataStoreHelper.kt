package com.viwath.oauth.data.local

import android.content.Context
import android.security.keystore.KeyStoreManager
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "app_preferences")

class DataStoreHelper(
    context: Context
) {
    val dataStore = context.dataStore

    // check instant
    companion object {
        @Volatile
        private var INSTANCE: DataStoreHelper? = null
        fun getInstance(context: Context): DataStoreHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DataStoreHelper(context.applicationContext).also { INSTANCE = it }
            }
        }

    }

    suspend fun <T> save(key: Preferences.Key<T>, value: T){
        dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    fun <T> read(key: Preferences.Key<T>): Flow <T?> {
        return dataStore.data.map { preferences ->
            preferences[key]
        }
    }

    suspend fun <T> remove(key: Preferences.Key<T>) {
        dataStore.edit { preferences ->
            preferences.remove(key)
        }
    }

}