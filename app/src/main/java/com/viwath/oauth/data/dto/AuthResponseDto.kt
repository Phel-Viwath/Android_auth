package com.viwath.oauth.data.dto

import com.viwath.oauth.domain.model.AuthResponse
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
)

fun AuthResponseDto.toAuthResponse(): AuthResponse {
    return AuthResponse(
        accessToken = accessToken,
        refreshToken = refreshToken
    )
}