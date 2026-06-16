package com.example.escomfind.usuarioactivities

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Html
import android.text.InputType
import android.util.Log
import android.widget.TextView
import com.example.escomfind.MainActivity
import com.example.escomfind.R
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.escomfind.LoginActivity
import com.example.escomfind.recomendaciones.ComoUsarActivity
import com.example.escomfind.recomendaciones.RecomendacionesActivity
import com.example.escomfind.usuarioactivities.network.RetrofitClient
import com.example.escomfind.utilidades.ApiClient
import com.example.escomfind.utilidades.SessionManager
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes
import com.example.escomfind.utilidades.TokenManager
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody


class PerfilActivity : NavegacionActivity() {

    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@PerfilActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.perfil)

        val btnCerrarSesion = findViewById<Button>(R.id.cerrarsesion)
        val btnEditarDatos = findViewById<Button>(R.id.cambiardatos)
        val tvComoUsar = findViewById<TextView>(R.id.tvComoUsar)
        val tvrecomendaciones = findViewById<TextView>(R.id.recomendaciones)
        val btnverificarusuario = findViewById<Button>(R.id.btnVerificate)
        val btnDesactivarCuenta = findViewById<Button>(R.id.desactivarcuenta)



        tvComoUsar.text = Html.fromHtml("<u>¿Cómo usar Escomfind?</u>", Html.FROM_HTML_MODE_LEGACY)
        tvrecomendaciones.text =
            Html.fromHtml("<u>Recomendaciones de uso</u>", Html.FROM_HTML_MODE_LEGACY)



        tvComoUsar.setOnClickListener {
            val intent = Intent(this, ComoUsarActivity::class.java)
            startActivity(intent)
        }

        tvrecomendaciones.setOnClickListener {
            val intent = Intent(this, RecomendacionesActivity::class.java)
            startActivity(intent)
        }

        btnCerrarSesion.setOnClickListener {
            cerrarSesion()
        }

        btnverificarusuario.setOnClickListener {
            val intent = Intent(this, VerificacionActivity::class.java)
            startActivity(intent)
        }

        btnDesactivarCuenta.setOnClickListener {
            mostrarDialogoConfirmacion()
        }



        btnEditarDatos.setOnClickListener {
            val intent = Intent(this, ModificarDatosActivity::class.java)
            startActivity(intent)
        }

        // Barra de navegación
        setupNavigation()

        // Cargar información del perfil
        inicializarPerfil()
    }

    private fun inicializarPerfil() {

        val txtUsuario = findViewById<TextView>(R.id.txtUsuario)
        val txtNombre = findViewById<TextView>(R.id.txtNombre)
        val txtApellidoPaterno = findViewById<TextView>(R.id.txtApellidoPaterno)
        val txtApellidoMaterno = findViewById<TextView>(R.id.txtApellidoMaterno)


        val request = Request.Builder()
            .url(ApiRoutes.perfil())
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    txtUsuario.text = "Error conexión"
                }
            }

            override fun onResponse(call: Call, response: Response) {

                val respuesta = response.body?.string()
                val json = JSONObject(respuesta)
                val txtEstatus = findViewById<TextView>(R.id.txtEstatus)


                val success = json.getBoolean("success")

                if (!success) {
                    runOnUiThread { txtUsuario.text = "Usuario no encontrado" }
                    return
                }

                val usuario = json.getJSONObject("usuario")

                runOnUiThread {

                    txtUsuario.text = usuario.getString("username")
                    txtNombre.text = usuario.getString("nombre")
                    txtApellidoPaterno.text = usuario.getString("apellido_paterno")
                    txtApellidoMaterno.text = usuario.getString("apellido_materno")
                    val verificado = usuario.optInt("verificado", 0)
                    if (verificado == 1) {
                        txtEstatus.text = "✓ Verificado"
                        txtEstatus.setTextColor(Color.parseColor("#2E7D32"))
                    } else {
                        txtEstatus.text = "✗ No verificado"
                        txtEstatus.setTextColor(Color.parseColor("#C62828"))
                    }

                }
            }
        })
    }

    private fun cerrarSesion() {

        eliminarTokenFCM()

    }

    private fun eliminarTokenFCM() {
        // 1️⃣ Desuscribirse del topic
        FirebaseMessaging.getInstance().unsubscribeFromTopic("publicaciones")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM", "Desuscrito del topic")
                }
            }

        val api = RetrofitClient.getInstance(this) {}

        CoroutineScope(Dispatchers.IO).launch {
            try {
                 api.eliminarTokenFCM()

            } catch (e: Exception) {
                Log.e("FCM", "Error eliminando token: ${e.message}")
            } finally {
                withContext(Dispatchers.Main) {
                    val tokenManager = TokenManager(this@PerfilActivity)
                    tokenManager.limpiarTokens()

                        val session = SessionManager(this@PerfilActivity)
                    session.cerrarSesion()

                    val intent = Intent(this@PerfilActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun mostrarDialogoConfirmacion() {
        val input = EditText(this)
        input.hint = "Ingresa tu contraseña"
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

        AlertDialog.Builder(this)
            .setTitle("Confirmar desactivación")
            .setMessage("Para desactivar tu cuenta, ingresa tu contraseña")
            .setView(input)
            .setPositiveButton("Desactivar") { _, _ ->
                val password = input.text.toString()
                desactivarCuenta(password)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun desactivarCuenta(password: String) {

        val json = JSONObject()
        json.put("password", password)

        val body = json.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(ApiRoutes.desactivarCuenta())
            .put(body)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {}

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    Toast.makeText(this@PerfilActivity, "Cuenta desactivada", Toast.LENGTH_LONG).show()
                    cerrarSesion()
                }
            }
        })
    }
}

