package com.example.escomfind

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import com.example.escomfind.usuarioactivities.HomeActivity
import com.example.escomfind.utilidades.SessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)

        val session = SessionManager(this)
        if (session.haySesion()) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        // Referencias a los botones
        val btnInicioSesion = findViewById<Button>(R.id.btniniciosesion)
        val btnRegistro = findViewById<Button>(R.id.btnregistro)

        // Acción al presionar "Iniciar sesión"
        btnInicioSesion.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        // Acción al presionar "Registrarse"
        btnRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }
}
