package com.example.escomfind.usuarioactivities.network


import android.content.Context
import com.example.escomfind.BuildConfig
import com.example.escomfind.utilidades.ApiClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {



    fun getInstance(context: Context, onSessionExpired: () -> Unit): ApiService {
        val okHttpClient = ApiClient.get(context, onSessionExpired)

        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient) // ← usa el cliente con el interceptor
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)


    }
}