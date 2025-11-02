package com.viwath.oauth.domain.manager

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.net.toUri
import com.viwath.oauth.R
import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.headers
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Parameters
import io.ktor.http.contentType
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class GitHubSignInManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val httpClient: HttpClient
) {
    companion object {
        private const val DEVICE_CODE_URL = "https://github.com/login/device/code"
        private const val ACCESS_TOKEN_URL = "https://github.com/login/oauth/access_token"
    }

    suspend fun signIn(
        context: ComponentActivity,
        onCodeReceived: (userCode: String, verificationUri: String) -> Unit
    ): Result<String, DataError.GitHubSignInError>{
        return try {
            // Step 1: Request device code
            val deviceCodeResponse = requestDeviceCode(context)
                ?: return Result.Error(DataError.GitHubSignInError.UNKNOWN)

            onCodeReceived(deviceCodeResponse.userCode, deviceCodeResponse.verificationUri)

            // Step 2: Show user the verification URI and code
            openBrowser(deviceCodeResponse.verificationUri)

            // Step 3: Poll for access token
            val accessToken = pollForAccessToken(
                deviceCodeResponse.deviceCode,
                deviceCodeResponse.interval
            )

            if (accessToken != null) {
                Result.Success(accessToken)
            } else {
                Result.Error(DataError.GitHubSignInError.TIMEOUT)
            }
        }catch (e: Exception){
            Log.e("GitHubSignInManager", "GitHub sign-in failed", e)
            Result.Error(DataError.GitHubSignInError.UNKNOWN)
        }
    }

    private suspend fun requestDeviceCode(context: ComponentActivity): DeviceCodeResponse? {
        return try {
            httpClient.post(DEVICE_CODE_URL) {
                contentType(ContentType.Application.Json)
                parameter("client_id", context.getString(R.string.github_client_id))
                parameter("scope", "user:email")
            }.body()
        } catch (e: Exception) {
            Log.e("GitHubSignInManager", "Failed to request device code", e)
            null
        }
    }
    private fun openBrowser(uri: String) {
        // Open browser with verification URI
        val intent = Intent(Intent.ACTION_VIEW, uri.toUri())
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private suspend fun pollForAccessToken(
        deviceCode: String,
        interval: Int
    ): String? {
        val maxAttempts = 40

        repeat(maxAttempts) { attempt ->
            delay((interval * 1000L))

            try {
                Log.d("GitHubSignInManager", "Polling attempt ${attempt + 1}/$maxAttempts")

                val response = httpClient.post(ACCESS_TOKEN_URL) {
                    headers {
                        append("Accept", "application/json")
                    }
                    setBody(FormDataContent(Parameters.build {
                        append("client_id", context.getString(R.string.github_client_id))
                        append("device_code", deviceCode)
                        append("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                    }))
                }

                val body = response.bodyAsText()
                Log.d("GitHubSignInManager", "Poll response body: $body")

                val tokenResponse = response.body<AccessTokenResponse>()

                Log.d("GitHubSignInManager", "Parsed response - access_token: ${tokenResponse.accessToken}, error: ${tokenResponse.error}")

                if (tokenResponse.accessToken != null) {
                    Log.d("GitHubSignInManager", "✅ Access token received successfully!")
                    return tokenResponse.accessToken
                } else if (tokenResponse.error == "authorization_pending") {
                    Log.d("GitHubSignInManager", "⏳ Still waiting for authorization...")
                } else if (tokenResponse.error != null) {
                    Log.e("GitHubSignInManager", "Error from GitHub: ${tokenResponse.error} - ${tokenResponse.errorDescription}")
                    return null
                }
            } catch (e: Exception) {
                Log.e("GitHubSignInManager", "Polling error at attempt ${attempt + 1}", e)
            }
        }

        Log.e("GitHubSignInManager", "Timeout: max attempts reached")
        return null
    }
}

@Serializable
data class DeviceCodeResponse(
    @SerialName("device_code") val deviceCode: String,
    @SerialName("user_code") val userCode: String,
    @SerialName("verification_uri") val verificationUri: String,
    @SerialName("expires_in") val expiresIn: Int,
    val interval: Int
)

@Serializable
data class AccessTokenResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("token_type") val tokenType: String? = null,
    @SerialName("scope") val scope: String? = null,
    val error: String? = null,
    @SerialName("error_description") val errorDescription: String? = null,
    @SerialName("error_uri") val errorUri: String? = null
)