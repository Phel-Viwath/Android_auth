package com.viwath.oauth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class FacebookAuthRequestDto(
    val accessToken: String
)
