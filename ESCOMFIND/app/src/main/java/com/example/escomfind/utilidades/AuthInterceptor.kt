package com.example.escomfind.utilidades

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import java.io.IOException

class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onSessionExpired: () -> Unit
) : Interceptor {

    // Cliente limpio SIN interceptor, solo para el refresh
    private val refreshClient = OkHttpClient()

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenManager.getAccessToken()

        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        val response = chain.proceed(request)

        if (response.code == 401) {
            response.close()
            val newResponse = tryRefreshToken(chain)
            if (newResponse != null) return newResponse

            tokenManager.limpiarTokens()
            onSessionExpired()
            // Retorna una respuesta vacía para no crashear
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(401)
                .message("Session expired")
                .body("".toResponseBody(null))
                .build()
        }

        return response
    }

    private fun tryRefreshToken(chain: Interceptor.Chain): Response? {
        val refreshToken = tokenManager.getRefreshToken() ?: return null

        val body = JSONObject()
            .put("refresh_token", refreshToken)
            .toString()
            .toRequestBody("application/json".toMediaTypeOrNull()) // ← forma moderna

        val refreshRequest = Request.Builder()
            .url(ApiRoutes.refresh())   // <-- agrega este método a ApiRoutes
            .post(body)
            .build()

        return try {
            val refreshResponse = refreshClient.newCall(refreshRequest).execute()

            if (!refreshResponse.isSuccessful) return null

            val json = JSONObject(refreshResponse.body?.string() ?: return null)
            val newToken = json.getString("access_token")
            tokenManager.guardarToken(
                accessToken  = newToken,
                refreshToken = json.optString("refresh_token", refreshToken)
            )

            // Reintenta la petición original con el token nuevo
            val retryRequest = chain.request().newBuilder()
                .removeHeader("Authorization")
                .addHeader("Authorization", "Bearer $newToken")
                .build()

            chain.proceed(retryRequest)

        } catch (e: IOException) {
            null
        }
    }
}