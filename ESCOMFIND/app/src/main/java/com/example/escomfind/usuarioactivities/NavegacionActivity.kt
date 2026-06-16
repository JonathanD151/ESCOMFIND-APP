package com.example.escomfind.usuarioactivities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import com.example.escomfind.R

@Suppress("DEPRECATION")
open class NavegacionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {

            if (this@NavegacionActivity !is HomeActivity) {

                val intent = Intent(
                    this@NavegacionActivity,
                    HomeActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                startActivity(intent)

                overridePendingTransition(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
                )

            } else {

                finish()
            }
        }
        // No llamar setContentView aquí, cada actividad hija lo hará
    }



    protected fun setupNavigation() {
        val nav = findViewById<View>(R.id.navBar)

        val btnHome = nav.findViewById<ImageButton>(R.id.btnHome)
        val btnAgregar = nav.findViewById<ImageButton>(R.id.btnAgregar)
        val btnPublicaciones = nav.findViewById<ImageButton>(R.id.btnpublicaciones)
        val btnPerfil = nav.findViewById<ImageButton>(R.id.btnPerfil)
        val btnBuscar = nav.findViewById<ImageButton>(R.id.btnbusqueda)

        btnHome.setOnClickListener {
            if (this !is HomeActivity) {
                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        btnAgregar.setOnClickListener {
            if (this !is PublicarActivity) {
                val intent = Intent(this, PublicarActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        btnPublicaciones.setOnClickListener {
            if (this !is PublicacionesActivity) {
                val intent = Intent(this, PublicacionesActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        btnPerfil.setOnClickListener {
            if (this !is PerfilActivity) {
                val intent = Intent(this, PerfilActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        btnBuscar.setOnClickListener {
            if (this !is BusquedaActivity) {
                val intent = Intent(this, BusquedaActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        // Resaltar botón activo
        highlightActiveButton()
    }

    private fun highlightActiveButton() {
        val buttons = listOf(R.id.btnHome, R.id.btnAgregar, R.id.btnpublicaciones, R.id.btnPerfil, R.id.btnbusqueda)
        val activeButton = when (this) {
            is HomeActivity -> R.id.btnHome
            is PublicarActivity -> R.id.btnAgregar
            is PublicacionesActivity -> R.id.btnpublicaciones
            is PerfilActivity -> R.id.btnPerfil
            is BusquedaActivity -> R.id.btnbusqueda
            else -> null
        }

        buttons.forEach { buttonId ->
            val button = findViewById<ImageButton>(buttonId)
            if (buttonId == activeButton) {
                // Botón activo - color diferente
                button.setColorFilter(getColor(android.R.color.holo_blue_light))
                button.alpha = 1.0f
            } else {
                // Botón inactivo - color normal
                button.setColorFilter(getColor(android.R.color.white))
                button.alpha = 0.7f
            }
        }
    }
}