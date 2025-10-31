package com.viwath.oauth.domain.manager

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.viwath.oauth.R
import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject

class GoogleSignInManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val credentialManager= CredentialManager.create(context)

    suspend fun signIn(activity: ComponentActivity): Result<String, DataError.GoogleSignInError> {

        return try {
            Log.d("GoogleSignInManager", "Starting Google Sign-In")
            Log.d("GoogleSignInManager", "Activity: ${activity.javaClass.simpleName}")
            // Create Google ID option
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .build()

            Log.d("GoogleSignInManager", "Google ID option created")

            // build credential request
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            Log.d("GoogleSignInManager", "Credential request built")
            Log.d("GoogleSignInManager", "Requesting credentials from Credential Manager")

            // Get credential
            val result = credentialManager.getCredential(
                activity,
                request
            )

            Log.d("GoogleSignInManager", "Credential received: ${result.credential.type}")

            when (val credential = result.credential){
                is CustomCredential -> {
                    if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                        Log.d("GoogleSignInManager", "Successfully got Google ID token")
                        // Log the token payload to debug
                        Result.Success(googleIdTokenCredential.idToken)
                    } else {
                        Log.e("GoogleSignInManager", "Unknown credential type: ${credential.type}")
                        Result.Error(DataError.GoogleSignInError.UNKNOWN)
                    }
                }
                else -> Result.Error(DataError.GoogleSignInError.UNKNOWN)
            }

        }catch (e: GetCredentialException){
            Log.e("GoogleSignInManager", "signIn fail", e)
            when(e){
                is NoCredentialException -> Result.Error(DataError.GoogleSignInError.NO_ACCOUNT)
                is GetCredentialCancellationException -> Result.Error(DataError.GoogleSignInError.CANCELLED)
                else -> Result.Error(DataError.GoogleSignInError.UNKNOWN)
            }
        }catch (e: Exception){
            Log.e("GoogleSignInManager", "signIn: ${e.message}")
            Result.Error(DataError.GoogleSignInError.UNKNOWN)
        }
    }
}