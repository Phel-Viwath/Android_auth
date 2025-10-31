package com.viwath.oauth.domain.use_case.auth_usecase

import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.data.local.TokenPreferences
import com.viwath.oauth.domain.model.AuthResponse
import com.viwath.oauth.domain.repository.AuthRepository
import jakarta.inject.Inject
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.common.ktor_result.map
import com.viwath.oauth.data.dto.GitHubAuthRequestDto
import com.viwath.oauth.data.dto.toAuthResponse

class GitHubSignInUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val tokenPreferences: TokenPreferences
) {
    suspend operator fun invoke(
        accessToken: String
    ): Result<AuthResponse, DataError.Remote>{
        val request = GitHubAuthRequestDto(accessToken)

        return repository.githubSignIn(request).map { response ->
            val dto = response.data
                ?: throw IllegalStateException("Login response data is null")
            val authResponse = dto.toAuthResponse()

            // save token
            tokenPreferences.saveToken(authResponse)

            authResponse
        }

    }
    
}