package com.example.escomfind.usuarioactivities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.usuarioactivities.network.RetrofitClient
import com.example.escomfind.utilidades.SessionManager
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

class VerificacionActivity : AppCompatActivity() {


    private lateinit var editCorreo: EditText

    private lateinit var btnEnviarVerificacion: Button
    private lateinit var btnAtras: ImageView
    private lateinit var sessionManager: SessionManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.verificacion_usuario)

        sessionManager = SessionManager(this)

        initViews()

        btnAtras.setOnClickListener {
            finish()
        }


        btnEnviarVerificacion.setOnClickListener {
            enviarVerificacion()
        }
    }

    private fun initViews() {
        btnAtras = findViewById(R.id.btnAtras)




        editCorreo = findViewById(R.id.editCorreo)

        btnEnviarVerificacion = findViewById(R.id.btnEnviarVerificacion)
    }


    private fun enviarVerificacion() {

        val correo = editCorreo.text.toString()

        if (correo.isEmpty()) {
            Toast.makeText(this, "Correo vacío", Toast.LENGTH_SHORT).show()
            return
        }

        val call = RetrofitClient.getInstance(this) {
            runOnUiThread {
                val intent = Intent(this@VerificacionActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }.solicitarVerificacion(
            VerificacionRequest(correo)
        )

        call.enqueue(object : retrofit2.Callback<ResponseBody> {
            override fun onResponse(
                call: retrofit2.Call<ResponseBody>,
                response: retrofit2.Response<ResponseBody>
            ) {
                Toast.makeText(
                    this@VerificacionActivity,
                    "Verificación enviada",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }

            override fun onFailure(call: retrofit2.Call<ResponseBody>, t: Throwable) {
                Toast.makeText(
                    this@VerificacionActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }


}

data class VerificacionRequest(
    val correo_institucional: String
)

