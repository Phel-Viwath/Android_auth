package com.viwath.oauth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GitHubAuthRequestDto(
    val accessToken: String
)