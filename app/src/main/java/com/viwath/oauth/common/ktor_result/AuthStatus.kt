package com.viwath.oauth.common.ktor_result

sealed class AuthStatus {
    data class Authenticated(val str: String) : AuthStatus()
    data object Unauthenticated : AuthStatus()
}