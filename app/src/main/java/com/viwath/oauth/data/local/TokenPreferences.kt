package com.viwath.oauth.data.local

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import com.viwath.oauth.domain.model.AuthResponse
import kotlinx.coroutines.flow.firstOrNull

class TokenPreferences(
    context: Context
) {
    private val dataStoreHelper = DataStoreHelper.getInstance(context)

    suspend fun saveToken(authResponse: AuthResponse){
        saveAccessToken(authResponse.accessToken)
        saveRefreshToken(authResponse.refreshToken)
    }

    private suspend fun saveAccessToken(accessToken: String): Unit = dataStoreHelper.save(ACCESS_TOKEN, accessToken)
    private suspend fun saveRefreshToken(refreshToken: String): Unit = dataStoreHelper.save(REFRESH_TOKEN, refreshToken)

    suspend fun getAccessToken(): String? = dataStoreHelper.read(ACCESS_TOKEN).firstOrNull()

    suspend fun getRefreshToken(): String? = dataStoreHelper.read(REFRESH_TOKEN).firstOrNull()

    suspend fun deleteToken(){
        dataStoreHelper.remove(ACCESS_TOKEN)
        dataStoreHelper.remove(REFRESH_TOKEN)
    }

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}