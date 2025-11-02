package com.viwath.oauth.data.remote.repository

import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.common.ktor_result.safeCall
import com.viwath.oauth.data.dto.ApiResponse
import com.viwath.oauth.data.dto.AuthRequestDto
import com.viwath.oauth.data.dto.AuthResponseDto
import com.viwath.oauth.data.dto.FacebookAuthRequestDto
import com.viwath.oauth.data.dto.GitHubAuthRequestDto
import com.viwath.oauth.data.dto.GoogleAuthRequestDto
import com.viwath.oauth.domain.repository.AuthRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthRepositoryImpl(
    private val httpClient: HttpClient
): AuthRepository {
    override suspend fun googleSignIn(
        googleAuthRequestDto: GoogleAuthRequestDto
    ): Result<ApiResponse<AuthResponseDto>, DataError.Remote> {
        return safeCall<ApiResponse<AuthResponseDto>> {
            httpClient.post("auth/google") {
                contentType(ContentType.Application.Json)
                setBody(googleAuthRequestDto)
            }
        }
    }

    override suspend fun facebookSignIn(
        facebookAuthRequestDto: FacebookAuthRequestDto
    ): Result<ApiResponse<AuthResponseDto>, DataError.Remote> {
        return safeCall<ApiResponse<AuthResponseDto>> {
            httpClient.post("auth/facebook") {
                contentType(ContentType.Application.Json)
                setBody(facebookAuthRequestDto)
            }
        }
    }

    override suspend fun githubSignIn(
        gitHubAuthRequestDto: GitHubAuthRequestDto
    ): Result<ApiResponse<AuthResponseDto>, DataError.Remote> {
        return safeCall<ApiResponse<AuthResponseDto>> {
            httpClient.post("auth/github") {
                contentType(ContentType.Application.Json)
                setBody(gitHubAuthRequestDto)
            }
        }
    }

    override suspend fun register(authRequestDto: AuthRequestDto): Result<AuthResponseDto, DataError.Remote> {
        return safeCall<AuthResponseDto> {
            httpClient.post("auth/register"){
                contentType(ContentType.Application.Json)
                setBody(authRequestDto)
            }
        }
    }

    override suspend fun login(authRequestDto: AuthRequestDto): Result<ApiResponse<AuthResponseDto>, DataError.Remote> {
        return safeCall<ApiResponse<AuthResponseDto>> {
            httpClient.post("auth/login"){
                contentType(ContentType.Application.Json)
                setBody(authRequestDto)
            }
        }
    }

    override suspend fun checkAuthState(): Result<String, DataError.Remote> {
        return safeCall<String> {
            httpClient.get("auth/me") {
                contentType(ContentType.Application.Json)
            }
        }
    }
}