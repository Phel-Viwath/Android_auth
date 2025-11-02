package com.viwath.oauth.ui.event

import androidx.activity.ComponentActivity

sealed interface AuthEvent {
    data class EmailChanged(val email: String) : AuthEvent
    data class PasswordChanged(val password: String) : AuthEvent
    data object TogglePasswordVisibility : AuthEvent
    data object Register : AuthEvent
    data object Login : AuthEvent

    data class GoogleSignIn(val activity: ComponentActivity) : AuthEvent
    data class GitHubSignIn(val activity: ComponentActivity): AuthEvent
    data class FacebookSignIn(val activity: ComponentActivity): AuthEvent

    data object Logout : AuthEvent
    data object DismissError : AuthEvent
}