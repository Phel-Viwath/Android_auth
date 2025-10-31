package com.viwath.oauth.common.ktor_result

import android.util.Log
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.ensureActive
import java.nio.channels.UnresolvedAddressException
import kotlin.coroutines.coroutineContext

suspend inline fun <reified T> safeCall(
    execute: () -> HttpResponse
): Result<T, DataError.Remote> {
    val response = try {
        execute()
    } catch(e: SocketTimeoutException) {
        Log.e("Http Client", "safeCall, SocketTimeoutException: ${e.message}")
        coroutineContext.ensureActive()
        return Result.Error(DataError.Remote.REQUEST_TIMEOUT)
    } catch(e: UnresolvedAddressException) {
        Log.e("Http Client", "safeCall, UnresolvedAddressException: ${e.message}")
        return Result.Error(DataError.Remote.NO_INTERNET)
    } catch (e: Exception) {
        Log.e("Http Client", "safeCall, Exception: ${e.message}")
        coroutineContext.ensureActive()
        return Result.Error(DataError.Remote.UNKNOWN)
    }

    return responseToResult(response)
}

suspend inline fun <reified T> responseToResult(
    response: HttpResponse
): Result<T, DataError.Remote> {
    return when(response.status.value) {
        in 200..299 -> {
            try {
                val body = response.body<T>()
                if (body != null) {
                    Result.Success(body)
                } else {
                    Result.Error(DataError.Remote.UNKNOWN)
                }
            } catch(e: NoTransformationFoundException) {
                Log.e("Http Client", "responseToResult: ${e.message}")
                Result.Error(DataError.Remote.SERIALIZATION)
            }
        }
        401 -> Result.Error(DataError.Remote.UNAUTHORIZED)
        403 -> Result.Error(DataError.Remote.FORBIDDEN)
        404 -> Result.Error(DataError.Remote.NOT_FOUND)
        408 -> Result.Error(DataError.Remote.REQUEST_TIMEOUT)
        429 -> Result.Error(DataError.Remote.TOO_MANY_REQUESTS)
        in 500..599 -> Result.Error(DataError.Remote.SERVER)
        else -> {
            Log.e("Http Client", "code: ${response.status.value} responseToResult: ${response.status.description}")
            Result.Error(DataError.Remote.UNKNOWN)
        }
    }
}