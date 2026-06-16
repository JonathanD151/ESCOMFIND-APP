package com.example.escomfind.recomendaciones

import android.os.Bundle
import android.text.Html
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.escomfind.R

class RecomendacionesActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.recomendaciones)

        val btnAtras = findViewById<ImageView>(R.id.btnAtras)
        val tvContenido = findViewById<TextView>(R.id.idrecomendaciones)

        btnAtras.setOnClickListener {
            finish()
        }

        val texto = """
            <h2>Recomendaciones al entregar un objeto</h2>

            <p>Estas recomendaciones te ayudarán a realizar entregas de forma <b>segura</b>.</p>

            <h3>🔐 Verifica al dueño</h3>
            <ul>
                <li>Pide detalles que no estén en la publicación.</li>
                <li>Marca, contenido o características únicas.</li>
                <li>Revisa si el usuario está verificado para mayor seguridad.</li>
            </ul>

            <h3>📍 Lugar seguro</h3>
            <ul>
                <li>Entrega dentro del plantel</li>
                <li>Evita lugares externos.</li>
            </ul>

            <h3>👥 Modifica la publicación</h3>
            <p>Dentro de la publicación, menciona por quien fue reclamado.</p>

            <h3>🚨 Si sospechas, no entregues</h3>
            <p>Es mejor conservar el objeto que entregarlo a la persona equivocada.</p>
            <p>Considera llevarlo a prefectura.</p>
        """.trimIndent()

        tvContenido.text = Html.fromHtml(texto, Html.FROM_HTML_MODE_LEGACY)
    }
}