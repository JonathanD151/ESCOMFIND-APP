package com.example.escomfind.usuarioactivities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.utilidades.ApiClient
import com.example.escomfind.utilidades.SessionManager
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes



class ModificarDatosActivity : NavegacionActivity() {

    private lateinit var nombre: EditText
    private lateinit var apPaterno: EditText
    private lateinit var apMaterno: EditText
    lateinit var password: EditText
    private lateinit var btnGuardar: Button

    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@ModificarDatosActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.modificar_datos)

        session = SessionManager(this)

        nombre = findViewById(R.id.nombre)
        apPaterno = findViewById(R.id.ApellidoPaterno)
        apMaterno = findViewById(R.id.ApellidoMaterno)
        btnGuardar = findViewById(R.id.Aceptar)
        password = findViewById(R.id.password)

        cargarDatosPerfil()

        btnGuardar.setOnClickListener {
            actualizarPerfil()
        }
        setupNavigation()
    }

    // 🔹 GET /perfil/:id
    private fun cargarDatosPerfil() {

        val url = ApiRoutes.perfil()

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ModificarDatosActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()

                if (response.isSuccessful && body != null) {
                    val json = JSONObject(body)
                    val usuario = json.getJSONObject("usuario")

                    runOnUiThread {
                        nombre.setText(usuario.optString("nombre"))
                        apPaterno.setText(usuario.optString("apellido_paterno"))
                        apMaterno.setText(usuario.optString("apellido_materno"))


                    }
                }
            }
        })
    }

    // 🔸 PUT /perfil/:id
    private fun actualizarPerfil() {

        val url = ApiRoutes.perfil()

        val json = JSONObject().apply {
            put("nombre", nombre.text.toString())
            put("apellido_paterno", apPaterno.text.toString())
            put("apellido_materno", apMaterno.text.toString())
            if (password.text.toString().isNotEmpty()) {
                put("password", password.text.toString())
            }
        }

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url(url)
            .put(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ModificarDatosActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ModificarDatosActivity, "Datos actualizados", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@ModificarDatosActivity, "Error al actualizar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}