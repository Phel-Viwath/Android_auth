package com.viwath.oauth.domain.use_case.auth_usecase

import android.util.Log
import com.viwath.oauth.common.ktor_result.AuthStatus
import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Error
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.data.local.TokenPreferences
import com.viwath.oauth.domain.repository.AuthRepository
import jakarta.inject.Inject

class CheckAuthStateUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val tokenPreferences: TokenPreferences
) {

    suspend operator fun invoke(): Result<AuthStatus, DataError.Remote> {
        try {
            val accessToken = tokenPreferences.getAccessToken()
            return when {
                accessToken.isNullOrEmpty() -> {
                    Result.Success(AuthStatus.Unauthenticated)
                }
                else -> {
                    validateToken()
                }
            }
        }catch (e: Exception){
            Log.e("CheckAuthStateUseCase", "invoke: ${e.message}")
            return Result.Error(DataError.Remote.UNAUTHORIZED)
        }

    }

    private suspend fun validateToken(): Result<AuthStatus, DataError.Remote>{
        val result = repository.checkAuthState()
        return when(result){
            is Result.Success -> {
                Result.Success(AuthStatus.Authenticated(result.data))
            }
            is Result.Error -> {
                Result.Success(AuthStatus.Unauthenticated)
            }
        }
    }
}