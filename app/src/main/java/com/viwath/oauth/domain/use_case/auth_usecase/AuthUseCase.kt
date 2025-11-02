package com.viwath.oauth.domain.use_case.auth_usecase

data class AuthUseCase(
    val register: RegisterUseCase,
    val login: LoginUseCase,
    val googleSignIn: GoogleSignInUseCase,
    val githubSignIn: GitHubSignInUseCase,
    val facebookSignIn: FacebookSignInUseCase,
    val logout: LogoutUseCase,
    val checkAuthState: CheckAuthStateUseCase
)