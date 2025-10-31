package com.viwath.oauth.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.viwath.oauth.ui.event.AuthEvent
import com.viwath.oauth.ui.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    when  {
        state.isCheckingAuth -> {
            SplashScreen()
        }
        state.isAuthenticated -> {
            HomeScreen(
                onLogout = { viewModel.onEvent(AuthEvent.Logout) }
            )
        }
        else -> {
            LoginScreen(
                state = state,
                onEvent = viewModel::onEvent
            )
        }
    }
}