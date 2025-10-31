package com.viwath.oauth.domain.use_case.auth_usecase

import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.common.ktor_result.map
import com.viwath.oauth.data.dto.AuthRequestDto
import com.viwath.oauth.data.dto.toAuthResponse
import com.viwath.oauth.data.local.TokenPreferences
import com.viwath.oauth.domain.model.AuthResponse
import com.viwath.oauth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val tokenPreferences: TokenPreferences
)  {
    suspend operator fun invoke(
        request: AuthRequestDto
    ): Result<AuthResponse, DataError.Remote> {
        return repository.register(request).map { dto ->
            dto.toAuthResponse().also { authResponse ->
                tokenPreferences.saveToken(authResponse)
            }
        }
    }
}