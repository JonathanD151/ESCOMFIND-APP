package com.example.escomfind.usuarioactivities.network


import com.example.escomfind.usuarioactivities.Usuario
import com.example.escomfind.usuarioactivities.VerificacionRequest
import com.example.escomfind.usuarioactivities.adapters.ReporteRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiService {


    @POST("verificacion/solicitar")
    fun solicitarVerificacion(
        @Body request: VerificacionRequest
    ): Call<ResponseBody>

    @POST("reportar")
    fun reportarPublicacion(
        @Body request: ReporteRequest
    ): Call<Void>

    @DELETE("notificaciones/fcm-token")
    suspend fun eliminarTokenFCM(): Response<Unit>

    @POST("notificaciones/fcm-token")
    suspend fun guardarTokenFCM(@Body body: Map<String, String>): Response<Unit>
}


