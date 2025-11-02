package com.viwath.oauth.common.ktor_result

sealed interface DataError : Error {
    enum class Remote: DataError {
        UNAUTHORIZED,
        REQUEST_TIMEOUT,
        TOO_MANY_REQUESTS,
        NO_INTERNET,
        SERVER,
        SERIALIZATION,
        FORBIDDEN,
        UNKNOWN,
        TOKEN_EXPIRED,
        NOT_FOUND
    }
    enum class Local: DataError {
        UNKNOWN,
        STORAGE_FULL
    }

    enum class GoogleSignInError : Error {
        NO_ACCOUNT,
        CANCELLED,
        UNKNOWN
    }

    enum class GitHubSignInError : Error {
        NO_ACCOUNT,
        CANCELLED,
        TIMEOUT,
        UNKNOWN
    }

    enum class FacebookSignInError : Error {
        CANCELLED,
        NO_EMAIL,
        UNKNOWN
    }
}