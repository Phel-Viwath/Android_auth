package com.viwath.oauth.domain.repository

import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.data.dto.ApiResponse
import com.viwath.oauth.data.dto.AuthRequestDto
import com.viwath.oauth.data.dto.AuthResponseDto
import com.viwath.oauth.data.dto.FacebookAuthRequestDto
import com.viwath.oauth.data.dto.GitHubAuthRequestDto
import com.viwath.oauth.data.dto.GoogleAuthRequestDto

interface AuthRepository {
    suspend fun facebookSignIn(facebookAuthRequestDto: FacebookAuthRequestDto): Result<ApiResponse<AuthResponseDto>, DataError.Remote>
    suspend fun githubSignIn(gitHubAuthRequestDto: GitHubAuthRequestDto): Result<ApiResponse<AuthResponseDto>, DataError.Remote>
    suspend fun googleSignIn(googleAuthRequestDto: GoogleAuthRequestDto): Result<ApiResponse<AuthResponseDto>, DataError.Remote>
    suspend fun register(authRequestDto: AuthRequestDto): Result<AuthResponseDto, DataError.Remote>
    suspend fun login(authRequestDto: AuthRequestDto): Result<ApiResponse<AuthResponseDto>, DataError.Remote>
    suspend fun checkAuthState(): Result<String, DataError.Remote>
}