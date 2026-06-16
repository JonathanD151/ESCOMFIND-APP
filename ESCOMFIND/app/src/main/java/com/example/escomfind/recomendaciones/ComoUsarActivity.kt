package com.example.escomfind.recomendaciones

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat.startActivity
import com.example.escomfind.R

class ComoUsarActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.como_usar_escomfind)

        val tvContenido = findViewById<TextView>(R.id.tvContenido)
        val btnAtras = findViewById<ImageView>(R.id.btnAtras)

        btnAtras.setOnClickListener {
            finish()
        }

        val texto = """
            <h2>¿Cómo usar la app?</h2>

            <p>Esta aplicación te ayuda a recuperar objetos de forma <b>segura</b> dentro de ESCOM.</p>

            <h3> 1. Publica correctamente</h3>
            <ul>
                <li>Describe el objeto con el mayor detalle posible.</li>
                <li>Indica el lugar y fecha.</li>
                <li> Sube una imagen del objeto que buscas o encontraste. </li>
            </ul>

            <h3> 2. Puedes modificar tus publicaciones</h3>
            <ul>
                <li>Elimina tus publicaciones .</li>
                <li>Puedes cambiar los datos de la publicación.</li>
            </ul>


            <h3>3. Busqueda: </h3>
            <ul>
                <li>Puedes realizar busqueda de usuarios, descripción de publicación, etc.</li>
    
            </ul>

            <h3> 4. Si tienes dudas, no entregues</h3>
            <p>Entregalo a la prefectura de la ESCOM</p>
        """.trimIndent()

        tvContenido.text = Html.fromHtml(texto, Html.FROM_HTML_MODE_LEGACY)
    }
}