package com.viwath.oauth.di

import android.util.Log
import com.viwath.oauth.common.Constants
import com.viwath.oauth.data.dto.ApiResponse
import com.viwath.oauth.data.dto.AuthResponseDto
import com.viwath.oauth.data.dto.toAuthResponse
import com.viwath.oauth.data.local.TokenPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import jakarta.inject.Singleton
import kotlinx.serialization.json.Json

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(tokenPreferences: TokenPreferences): HttpClient {
        val publicPaths = listOf("/auth/login", "/auth/google", "/auth/refresh", "/auth/register")
        return HttpClient(OkHttp){
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
            install(Logging){
                level = LogLevel.ALL
                
                logger = object : Logger{
                    override fun log(message: String) {
                        Log.v("HTTP_CLIENT", message)
                    }
                }
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 5000
            }
            defaultRequest {
                url(Constants.BASE_URL)
            }
            install(Auth){
                bearer {
                    loadTokens {
                        val accessToken = tokenPreferences.getAccessToken()
                        val refreshToken = tokenPreferences.getRefreshToken()

                        BearerTokens(
                            accessToken = accessToken.orEmpty(),
                            refreshToken = refreshToken.orEmpty()
                        )
                    } // end load token
                    refreshTokens {
                        val refreshToken = tokenPreferences.getRefreshToken()
                            ?: return@refreshTokens null

                        try {
                            val response = client.post("/auth/refresh") {
                                markAsRefreshTokenRequest()
                                parameter("refreshToken", refreshToken)
                            }

                            Log.d("RefreshToken","Refresh response: ${response.status}")

                            val newTokens = response.body<ApiResponse<AuthResponseDto>>().data
                            val newAccessToken = newTokens?.accessToken
                                ?: throw IllegalStateException("New access token is null")

                            val newRefreshToken = newTokens.refreshToken

                            Log.d("RefreshToken", "New Access Token: ${newAccessToken.take(10)}")
                            Log.d("RefreshToken", "New Refresh Token: ${newRefreshToken.take(10)}")

                            tokenPreferences.saveToken(
                                newTokens.toAuthResponse()
                            )

                            BearerTokens(
                                newAccessToken,
                                newRefreshToken
                            )
                        } catch (e: Exception){
                            Log.e("RefreshToken","Error refreshing token: ${e.message}")
                            null
                        }
                    } // end refresh token

                    sendWithoutRequest { request ->
                        val shouldSend = !publicPaths.any { publicPath ->
                            request.url.encodedPath.contains(publicPath)
                        }
                        Log.d("HTTP_CLIENT", "Path: ${request.url.encodedPath}, SendAuth: $shouldSend")
                        shouldSend
                    }
                }
            }
        }
    }

}