package com.viwath.oauth.common.ktor_result

object HandleDataError {
    fun DataError.Remote.handleRemoteError(): String {
        return when (this) {
            DataError.Remote.UNAUTHORIZED -> "You are not authorized to perform this action."
            DataError.Remote.REQUEST_TIMEOUT -> "Request timed out, please try again."
            DataError.Remote.TOO_MANY_REQUESTS -> "Too many requests, slow down."
            DataError.Remote.NO_INTERNET -> "No internet connection, check your network."
            DataError.Remote.SERVER -> "Server error, try again later."
            DataError.Remote.SERIALIZATION -> "Data serialization error."
            DataError.Remote.FORBIDDEN -> "You don't have permission to perform this action."
            DataError.Remote.UNKNOWN -> "An unknown error occurred."
            DataError.Remote.TOKEN_EXPIRED -> "Token expired, please login again."
            DataError.Remote.NOT_FOUND -> "Resource not found."
        }
    }

    fun DataError.GoogleSignInError.handleGoogleSignInError(): String {
        return when (this) {
            DataError.GoogleSignInError.NO_ACCOUNT -> "No Google account found."
            DataError.GoogleSignInError.CANCELLED -> "Sign-in cancelled."
            DataError.GoogleSignInError.UNKNOWN -> "An unknown error occurred during Google sign-in."
        }
    }

    fun DataError.GitHubSignInError.handleGitHubSignInError(): String {
        return when (this) {
            DataError.GitHubSignInError.NO_ACCOUNT -> "No GitHub account found."
            DataError.GitHubSignInError.CANCELLED -> "Sign-in cancelled."
            DataError.GitHubSignInError.UNKNOWN -> "An unknown error occurred during GitHub sign-in."
            DataError.GitHubSignInError.TIMEOUT -> "Request timed out, please try again."
        }
    }

    fun DataError.FacebookSignInError.handleFacebookSignInError(): String {
        return when (this) {
            DataError.FacebookSignInError.NO_EMAIL -> "No Facebook email found."
            DataError.FacebookSignInError.CANCELLED -> "Sign-in cancelled."
            DataError.FacebookSignInError.UNKNOWN -> "An unknown error occurred during Facebook sign-in."

        }
    }


    fun DataError.Local.handleLocalError(): String{
        return when (this) {
            DataError.Local.UNKNOWN -> "An unknown error occurred."
            DataError.Local.STORAGE_FULL -> "Storage is full, please try again later."
        }
    }


}