package com.viwath.oauth.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T> (
    val success: Boolean,
    val message: String,
    val code: Int,
    val data: T? = null,
    val timestamp: Long
)