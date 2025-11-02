package com.viwath.oauth.ui.viewmodel

import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viwath.oauth.common.ktor_result.AuthStatus
import com.viwath.oauth.common.ktor_result.HandleDataError.handleFacebookSignInError
import com.viwath.oauth.common.ktor_result.HandleDataError.handleGitHubSignInError
import com.viwath.oauth.common.ktor_result.HandleDataError.handleGoogleSignInError
import com.viwath.oauth.common.ktor_result.HandleDataError.handleRemoteError
import com.viwath.oauth.common.ktor_result.Result
import com.viwath.oauth.data.dto.AuthRequestDto
import com.viwath.oauth.domain.manager.FacebookSignInManager
import com.viwath.oauth.domain.manager.GitHubSignInManager
import com.viwath.oauth.domain.manager.GoogleSignInManager
import com.viwath.oauth.domain.use_case.auth_usecase.AuthUseCase
import com.viwath.oauth.ui.event.AuthEvent
import com.viwath.oauth.ui.state.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authUseCase: AuthUseCase,
    private val googleSignInManager: GoogleSignInManager,
    private val gitHubSignInManager: GitHubSignInManager,
    private val facebookSignInManager: FacebookSignInManager
): ViewModel(){

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> get() = _state.asStateFlow()


    init {
        checkAuthStatus()
    }

    fun onEvent(event: AuthEvent){
        when(event) {
            is AuthEvent.EmailChanged -> {
                _state.update { it.copy(email = event.email) }
            }
            is AuthEvent.PasswordChanged -> {
                _state.update { it.copy(password = event.password) }
            }
            is AuthEvent.TogglePasswordVisibility -> {
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            
            is AuthEvent.Register -> register()
            is AuthEvent.Login -> login()

            is AuthEvent.GoogleSignIn -> googleAuth(event.activity)
            is AuthEvent.GitHubSignIn -> githubAuth(event.activity)
            is AuthEvent.FacebookSignIn -> facebookAuth(event.activity)

            is AuthEvent.Logout -> logout()

            is AuthEvent.DismissError -> {
                _state.update { it.copy(error = null) }
            }
        }

    }

    private fun checkAuthStatus(){
        viewModelScope.launch {
            _state.update { it.copy(isCheckingAuth = true) }
            when (val result = authUseCase.checkAuthState()) {
                is Result.Success -> {
                    when(result.data){
                        is AuthStatus.Authenticated -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isCheckingAuth = false,
                                    isAuthenticated = true,
                                    greetString = result.data.str
                                )
                            }
                        }
                        is AuthStatus.Unauthenticated -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isCheckingAuth = false,
                                    isAuthenticated = false
                                )
                            }
                        }
                    }
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isCheckingAuth = false,
                            isAuthenticated = false
                        )
                    }
                }
            }
        }
    }

    private fun register(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val requestDto = AuthRequestDto(
                email = _state.value.email,
                password = _state.value.password
            )
            when (val result = authUseCase.register(requestDto)) {
                is Result.Success -> {
                    _state.update {
                        it.copy(isLoading = false, isAuthenticated = true, email = "", password = "")
                    }
                }
                is Result.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.error.handleRemoteError()) }
                }
            }

        }
    }

    private fun login(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val requestDto = AuthRequestDto(
                email = _state.value.email,
                password = _state.value.password
            )

            when (val result = authUseCase.login(requestDto)) {
                is Result.Success -> {
                    _state.update {
                        it.copy(isLoading = false, isAuthenticated = true, email = "", password = "")
                    }
                }
                is Result.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.error.handleRemoteError()) }
                }
            }

        }
    }

    private fun googleAuth(activity: ComponentActivity){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            // get google Id
            when(val tokenResult = googleSignInManager.signIn(activity)){
                is Result.Success -> {
                    val idToken = tokenResult.data

                    // sent to server
                    when (val authResult = authUseCase.googleSignIn(idToken)){
                        is Result.Success -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isAuthenticated = true
                                )
                            }
                        }
                        is Result.Error -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = authResult.error.handleRemoteError()
                                )
                            }
                        }
                    }
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = tokenResult.error.handleGoogleSignInError()
                        )
                    }
                }
            }
        }
    }

    private fun githubAuth(activity: ComponentActivity){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val tokenResult = gitHubSignInManager.signIn(activity){ code, verifyUri ->
                _state.update {
                    it.copy(
                        githubUserCode = code,
                        githubVerificationUri = verifyUri
                    )
                }
            }
            when (tokenResult){
                is Result.Success -> {
                    val accessToken = tokenResult.data
                    // Clear dialog
                    _state.update {
                        it.copy(
                            githubUserCode = null,
                            githubVerificationUri = null
                        )
                    }

                    when (val authResult = authUseCase.githubSignIn(accessToken)) {
                        is Result.Success -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    isAuthenticated = true
                                )
                            }
                        }
                        is Result.Error -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = authResult.error.handleRemoteError()
                                )
                            }
                        }
                    }
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = tokenResult.error.handleGitHubSignInError()
                        )
                    }
                }
            }
        }
    }

    private fun facebookAuth(activity: ComponentActivity){
        facebookSignInManager.signIn(activity){ result ->
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true, error = null) }

                when (result) {
                    is Result.Success -> {
                        val accessToken = result.data
                        when (val authResult = authUseCase.facebookSignIn(accessToken)) {
                            is Result.Success -> {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        isAuthenticated = true
                                    )
                                }
                            }
                            is Result.Error -> {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = authResult.error.handleRemoteError()
                                    )
                                }
                            }
                        }
                    }
                    is Result.Error -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = result.error.handleFacebookSignInError()
                            )
                        }
                    }
                }
            }
        }

    }// facebook

    private fun logout() {
        viewModelScope.launch {
            authUseCase.logout()
            _state.update {
               it.copy(isAuthenticated = false)
            }
        }
    }


}