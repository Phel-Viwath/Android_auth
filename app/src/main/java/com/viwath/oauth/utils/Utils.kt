package com.viwath.oauth.utils

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity

object Utils {

    fun Context.findActivity(): ComponentActivity? = when (this) {
        is ComponentActivity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }


}