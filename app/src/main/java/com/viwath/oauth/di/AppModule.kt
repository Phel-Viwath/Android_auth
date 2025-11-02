package com.viwath.oauth.di

import android.content.Context
import com.viwath.oauth.data.local.TokenPreferences
import com.viwath.oauth.data.remote.repository.AuthRepositoryImpl
import com.viwath.oauth.domain.manager.FacebookSignInManager
import com.viwath.oauth.domain.manager.GitHubSignInManager
import com.viwath.oauth.domain.manager.GoogleSignInManager
import com.viwath.oauth.domain.repository.AuthRepository
import com.viwath.oauth.domain.use_case.auth_usecase.AuthUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.CheckAuthStateUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.FacebookSignInUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.GitHubSignInUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.GoogleSignInUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.LoginUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.LogoutUseCase
import com.viwath.oauth.domain.use_case.auth_usecase.RegisterUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideTokenPreferences(@ApplicationContext context: Context): TokenPreferences {
        return TokenPreferences(context)
    }

    @Singleton
    @Provides
    fun provideAuthRepository(httpClient: HttpClient): AuthRepository {
        return AuthRepositoryImpl(httpClient)
    }

    @Singleton
    @Provides
    fun provideAuthUseCase(
        repository: AuthRepository,
        tokenPreferences: TokenPreferences
    ): AuthUseCase {
        return AuthUseCase(
            register = RegisterUseCase(repository, tokenPreferences),
            login = LoginUseCase(repository, tokenPreferences),
            googleSignIn = GoogleSignInUseCase(repository, tokenPreferences),
            githubSignIn = GitHubSignInUseCase(repository, tokenPreferences),
            facebookSignIn = FacebookSignInUseCase(repository, tokenPreferences),
            logout = LogoutUseCase(tokenPreferences),
            checkAuthState = CheckAuthStateUseCase(repository, tokenPreferences)
        )
    }

    @Singleton
    @Provides
    fun provideGoogleSignInManager(@ApplicationContext context: Context): GoogleSignInManager {
        return GoogleSignInManager(context)
    }

    @Provides
    @Singleton
    fun provideGitHubSigInManager(
        @ApplicationContext context: Context,
        httpClient: HttpClient
    ): GitHubSignInManager{
        return GitHubSignInManager(
            context,
            httpClient
        )
    }

    @Provides
    @Singleton
    fun provideFacebookSignInManager(

    ): FacebookSignInManager = FacebookSignInManager()


}