package com.viwath.oauth.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.R

fun DataError.toUiText(): UiText {
    val stringRes = when(this) {
        DataError.Remote.UNKNOWN -> R.string.error_remote_unknown
        DataError.Remote.REQUEST_TIMEOUT -> R.string.error_remote_request_timeout
        DataError.Remote.TOO_MANY_REQUESTS -> R.string.error_remote_too_many_requests
        DataError.Remote.NO_INTERNET -> R.string.error_remote_no_internet
        DataError.Remote.SERVER -> R.string.error_remote_server
        DataError.Remote.SERIALIZATION -> R.string.error_remote_serialization
        DataError.Remote.FORBIDDEN -> R.string.error_remote_forbidden
        DataError.Remote.UNAUTHORIZED -> R.string.error_remote_unauthorized
        DataError.Remote.TOKEN_EXPIRED -> R.string.error_remote_token_expired
        DataError.Remote.NOT_FOUND -> R.string.error_remote_not_found

        // local
        DataError.Local.UNKNOWN -> R.string.error_remote_unknown
        DataError.Local.STORAGE_FULL -> R.string.error_remote_unknown

    }

    return UiText.StringResourceId(stringRes)
}

sealed class UiText{
    data class DynamicString(val value: String): UiText()
    class StringResourceId(
        val resId: Int,
        vararg val args: Any
    ): UiText()

    @Composable
    fun asString(): String {
        return when(this) {
            is DynamicString -> value
            is StringResourceId -> stringResource(resId, *args)
        }
    }
}