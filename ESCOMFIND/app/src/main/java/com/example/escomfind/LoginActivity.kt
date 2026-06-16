package com.example.escomfind

import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.escomfind.usuarioactivities.HomeActivity
import com.example.escomfind.usuarioactivities.network.RetrofitClient
import com.example.escomfind.utilidades.ApiClient
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException
import com.example.escomfind.utilidades.SessionManager
import com.example.escomfind.utilidades.ApiRoutes
import com.example.escomfind.utilidades.TokenManager
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
class LoginActivity : ComponentActivity() {

    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                startActivity(Intent(this@LoginActivity, LoginActivity::class.java))
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM_TEST", "✅ Token: ${task.result}")
                } else {
                    Log.e("FCM_TEST", "❌ Error: ${task.exception?.message}")
                }
            }

        FirebaseMessaging.getInstance().subscribeToTopic("publicaciones")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM", "✅ Suscrito al topic publicaciones")
                } else {
                    Log.e("FCM", "❌ Error al suscribirse: ${task.exception?.message}")
                }
            }

        val session = SessionManager(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                101
            )
        }

        if (session.haySesion()) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        // si ya hay sesión


        setContentView(R.layout.login)

        val etUsuario = findViewById<EditText>(R.id.Usuario)
        val etContrasena = findViewById<EditText>(R.id.Contrasena)
        val btnLogin = findViewById<Button>(R.id.btnaceptar)

        btnLogin.setOnClickListener {

            val usuario = etUsuario.text.toString().trim()
            val password = etContrasena.text.toString().trim()

            if (usuario.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,"Ingresa usuario y contraseña",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            login(usuario,password)
        }
    }

    private fun login(usuario:String,password:String){

        val json = JSONObject()
        json.put("usuario", usuario)
        json.put("password", password)

        val body = RequestBody.create(
            "application/json".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url(ApiRoutes.login())
            .post(body)
            .build()

        client.newCall(request).enqueue(object: Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext,"Error de conexión",Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {

                val respuesta = response.body?.string()
                val jsonRespuesta = JSONObject(respuesta)

                val success = jsonRespuesta.getBoolean("success")

                runOnUiThread {

                    if (success) {

                        val session = SessionManager(this@LoginActivity)

                        session.guardarSesion(
                            jsonRespuesta.getString("id_usuario"),
                            jsonRespuesta.getString("username"),
                            jsonRespuesta.getString("nombre"),
                        )

                        val tokenManager = TokenManager(this@LoginActivity)
                        tokenManager.guardarToken(
                            accessToken  = jsonRespuesta.getString("access_token"),
                            refreshToken = jsonRespuesta.getString("refresh_token")
                        )

                        FirebaseMessaging.getInstance().token
                            .addOnCompleteListener { tokenTask ->
                                if (tokenTask.isSuccessful) {
                                    val fcmToken = tokenTask.result
                                    Log.d("FCM_TEST", "✅ Token: $fcmToken")
                                    envioToken(fcmToken)
                                }

                                FirebaseMessaging.getInstance()
                                    .subscribeToTopic("publicaciones")
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            Log.d("FCM", "Suscrito al topic publicaciones ✅")
                                        } else {
                                            Log.e("FCM", "Error al suscribirse", task.exception)
                                        }
                                    }

                                val intent = Intent(applicationContext, HomeActivity::class.java)
                                startActivity(intent)
                                finish()
                            }

                        Toast.makeText(applicationContext, "Entrada exitosa", Toast.LENGTH_SHORT).show()

                    } else {
                        val message = jsonRespuesta.optString("message", "")

                        if (message == "Cuenta desactivada") {
                            val idusuario = jsonRespuesta.getString("idusuario") // ← lo guardas aquí

                            AlertDialog.Builder(this@LoginActivity)
                                .setTitle("Cuenta desactivada")
                                .setMessage("¿Deseas reactivar tu cuenta?")
                                .setPositiveButton("Sí") { _, _ ->
                                    reactivarCuenta(idusuario) // ← lo mandas aquí
                                }
                                .setNegativeButton("No") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .show()
                        } else {
                            Toast.makeText(applicationContext, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                        }
                    }

                }
            }
        })
    }

    private fun reactivarCuenta(idusuario: String) {
        val json = JSONObject()
        json.put("idusuario", idusuario)

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url(ApiRoutes.reactivarCuenta())
            .post(body)
            .build()

        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "Error de conexión", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val respuesta = response.body?.string()
                val json = JSONObject(respuesta)

                runOnUiThread {
                    if (json.getBoolean("success")) {
                        Toast.makeText(applicationContext, "Cuenta reactivada, inicia sesión", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(applicationContext, "No se pudo reactivar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    private fun envioToken(token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = RetrofitClient.getInstance(this@LoginActivity) {}
                api.guardarTokenFCM(mapOf("fcm_token" to token))
                Log.d("FCM", "✅ Token enviado al backend")
            } catch (e: Exception) {
                Log.e("FCM", "Error guardando token: ${e.message}")
            }
        }
    }


}
