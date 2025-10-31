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

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val tokenPreferences: TokenPreferences
) {
    suspend operator fun invoke(
        requestDto: AuthRequestDto
    ):  Result<AuthResponse, DataError.Remote> {
        return repository.login(requestDto).map { apiResponse ->
            // Extract data from ApiResponse
            val authResponseDto = apiResponse.data
                ?: throw IllegalStateException("Login response data is null")

            // Convert DTO to domain model
            val authResponse = authResponseDto.toAuthResponse()

            // Save tokens
            tokenPreferences.saveToken(authResponse)

            // Return domain model
            authResponse
        }
    }
}