package com.viwath.oauth.domain.use_case.auth_usecase

import android.util.Log
import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.common.ktor_result.map
import com.viwath.oauth.data.dto.FacebookAuthRequestDto
import com.viwath.oauth.data.dto.toAuthResponse
import com.viwath.oauth.data.local.TokenPreferences
import com.viwath.oauth.domain.model.AuthResponse
import com.viwath.oauth.domain.repository.AuthRepository
import jakarta.inject.Inject

class FacebookSignInUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val tokenPreferences: TokenPreferences
) {

    suspend operator fun invoke(
        accessToken: String
    ): Result<AuthResponse, DataError.Remote> {

        Log.d("FacebookSignInUseCase","accessToken: $accessToken")

        val request = FacebookAuthRequestDto(accessToken)
        return repository.facebookSignIn(request)
            .map { response ->
                val dto = response.data
                    ?: throw IllegalStateException("Login response data is null")

                val authResponse = dto.toAuthResponse()

                tokenPreferences.saveToken(authResponse)

                authResponse
            }
    }
}