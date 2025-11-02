package com.viwath.oauth.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.viwath.oauth.domain.manager.FacebookSignInManager
import com.viwath.oauth.ui.screen.AppNavigation
import com.viwath.oauth.ui.theme.OauthTheme
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var facebookSignInManager: FacebookSignInManager

    val contract = ActivityResultContracts.StartActivityForResult()

    val facebookSignInLauncher = registerForActivityResult(contract) { result ->
        facebookSignInManager.handleActivityResult(
            result.resultCode,
            result.resultCode,
            result.data
        )
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        facebookSignInManager.setActivityResultLauncher(facebookSignInLauncher)

        setContent {
            OauthTheme {
                AppNavigation()
            }
        }
    }
}
