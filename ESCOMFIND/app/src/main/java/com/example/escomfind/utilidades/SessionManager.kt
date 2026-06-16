package com.example.escomfind.utilidades

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)

    fun guardarSesion(
        idUsuario: String,
        username: String,
        nombre: String,
    ) {
        prefs.edit().apply {
            putString("id_usuario", idUsuario)
            putString("username", username)
            putString("nombre", nombre)
            apply()
        }
    }

    fun haySesion(): Boolean {
        return prefs.getString("id_usuario", null) != null
    }

    fun obtenerIdUsuario(): String? {
        return prefs.getString("id_usuario", null)
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    // 🔥 NUEVO: guardar token FCM
    fun guardarTokenFCM(token: String) {
        prefs.edit().apply {
            putString("fcm_token", token)
            apply()
        }
    }

    // 🔥 NUEVO: obtener token FCM
    fun obtenerTokenFCM(): String? {
        return prefs.getString("fcm_token", null)
    }
}