package com.example.escomfind.utilidades

import android.content.Context
import okhttp3.OkHttpClient

object ApiClient {

    private var instance: OkHttpClient? = null

    fun get(context: Context, onSessionExpired: () -> Unit): OkHttpClient {
        if (instance == null) {
            val tokenManager = TokenManager(context.applicationContext)
            val interceptor = AuthInterceptor(tokenManager, onSessionExpired)

            instance = OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .build()
        }
        return instance!!
    }
}