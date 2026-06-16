package com.example.escomfind

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.escomfind.legalidad.PrivacidadActivity
import com.example.escomfind.legalidad.TerminosActivity
import org.json.JSONObject
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes
class RegistroActivity : ComponentActivity() {

    private val client = OkHttpClient()
    private lateinit var checkPoliticas: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.registrarse)

        val eNombre = findViewById<EditText>(R.id.nombre)
        val apPaterno = findViewById<EditText>(R.id.ApellidoPaterno)
        val apMaterno = findViewById<EditText>(R.id.ApellidoMaterno)
        val vUsuario = findViewById<EditText>(R.id.Usuario)
        val vContrasena = findViewById<EditText>(R.id.Contrasena)
        val btnRegistrar = findViewById<Button>(R.id.btnaceptar)

        checkPoliticas = findViewById<CheckBox>(R.id.checkPoliticas)
        val txtTerminos = findViewById<TextView>(R.id.txtTerminos)
        val txtPrivacidad = findViewById<TextView>(R.id.txtPrivacidad)

        txtTerminos.setOnClickListener {
            val intent = Intent(this, TerminosActivity::class.java)
            startActivity(intent)
        }

        txtPrivacidad.setOnClickListener {
            val intent = Intent(this, PrivacidadActivity::class.java)
            startActivity(intent)
        }

        btnRegistrar.setOnClickListener {

            if (!checkPoliticas.isChecked) {
                Toast.makeText(
                    this,
                    "Debes aceptar los Términos y Condiciones",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val nombre = eNombre.text.toString().trim()
            val apellidoP = apPaterno.text.toString().trim()
            val apellidoM = apMaterno.text.toString().trim()
            val usuario = vUsuario.text.toString().trim()
            val password = vContrasena.text.toString().trim()


            if (nombre.isEmpty() || apellidoP.isEmpty() || usuario.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registrarUsuario(nombre, apellidoP, apellidoM, usuario, password)
        }


    }

    private fun registrarUsuario(
        nombre:String,
        apellidoP:String,
        apellidoM:String,
        usuario:String,
        password:String
    ){

        val json = JSONObject()
        json.put("nombre", nombre)
        json.put("apellido_paterno", apellidoP)
        json.put("apellido_materno", apellidoM)
        json.put("usuario", usuario)
        json.put("password", password)
        json.put("acepta_politicas", checkPoliticas.isChecked)

        val body = RequestBody.create(
            "application/json".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url(ApiRoutes.registro())
            .post(body)
            .build()

        client.newCall(request).enqueue(object: Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext,"Error de conexión",Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {

                if (!response.isSuccessful) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "Error del servidor", Toast.LENGTH_LONG).show()
                    }
                    return
                }

                val respuesta = response.body?.string()

                if (respuesta == null) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "Respuesta vacía del servidor", Toast.LENGTH_LONG).show()
                    }
                    return
                }

                val jsonRespuesta = JSONObject(respuesta)

                val success = jsonRespuesta.getBoolean("success")
                val message = jsonRespuesta.getString("message")

                runOnUiThread {

                    Toast.makeText(applicationContext,message,Toast.LENGTH_LONG).show()

                    if(success){
                        val intent = Intent(applicationContext, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }

                }
            }
        })
    }
}
