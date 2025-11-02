package com.viwath.oauth.domain.manager

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.viwath.oauth.common.ktor_result.DataError
import com.viwath.oauth.common.ktor_result.Result
import javax.inject.Inject

class FacebookSignInManager @Inject constructor(

){
    private val callbackManager = CallbackManager.Factory.create()

    private var launcher: ActivityResultLauncher<Intent>? = null

    fun setActivityResultLauncher(launcher: ActivityResultLauncher<Intent>) {
        this.launcher = launcher
    }

    fun signIn(
        activity: ComponentActivity,
        onResult: (Result<String, DataError.FacebookSignInError>) -> Unit
    ){
        val loginManager = LoginManager.getInstance()

        loginManager.registerCallback(
            callbackManager = callbackManager,
            callback = object : FacebookCallback<LoginResult>{
                override fun onCancel() {
                    Log.d("FacebookSignInManager", "Login cancelled")
                    onResult(Result.Error(DataError.FacebookSignInError.CANCELLED))
                }

                override fun onError(error: FacebookException) {
                    Log.e("FacebookSignInManager", "Login failed", error)
                    onResult(Result.Error(DataError.FacebookSignInError.UNKNOWN))
                }

                override fun onSuccess(result: LoginResult) {
                    Log.d("FacebookSignInManager", "Login success")
                    Log.d("FacebookSignInManager", "Access Token: ${result.accessToken.token}")
                    val request = GraphRequest.newMeRequest(result.accessToken) { jsonObj, graphRes ->
                        Log.d("FacebookSignInManager", "Graph API Response: $jsonObj")
                        val email = jsonObj?.optString("email")

                        Log.d("FacebookSignInManager", "Email from Facebook: $email")

                        if (email.isNullOrEmpty()){
                            Log.e("FacebookSignInManager", "No email provided by Facebook!")
                            onResult(Result.Error(DataError.FacebookSignInError.NO_EMAIL))
                        }else{
                            val accessToken = result.accessToken.token
                            onResult(Result.Success(accessToken))
                        }
                    }
                    val parameters = Bundle()
                    parameters.putString("fields", "id,name,email,picture")
                    request.parameters = parameters
                    request.executeAsync()
                }
            } // end anonymous class
        )//

        // Request permissions
        loginManager.logInWithReadPermissions(
            activityResultRegistryOwner = activity,
            callbackManager = callbackManager,
            permissions = listOf( "email", "public_profile")
        )
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        return callbackManager.onActivityResult(
            requestCode,
            resultCode,
            data
        )
    }
}