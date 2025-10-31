package com.viwath.oauth.domain.use_case.auth_usecase

import com.viwath.oauth.data.local.TokenPreferences
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val tokenPreferences: TokenPreferences
){

    suspend operator fun invoke(){
        tokenPreferences.deleteToken()
    }

}