package com.viwath.oauth.ui

sealed class Route(val route: String){
    class LoginRoute: Route("login_screen")
}