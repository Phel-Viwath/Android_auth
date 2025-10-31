package com.viwath.oauth.ui.state

data class AuthState(
    val isLoading: Boolean = true,
    val error: String? = null,

    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isCheckingAuth: Boolean = false,
    val isAuthenticated: Boolean = false,
    val greetString: String = "",

    val githubUserCode: String? = null,
    val githubVerificationUri: String? = null
)