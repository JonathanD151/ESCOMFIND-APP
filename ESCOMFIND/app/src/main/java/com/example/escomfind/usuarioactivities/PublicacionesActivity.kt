package com.example.escomfind.usuarioactivities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.usuarioactivities.adapters.Publicacion
import com.example.escomfind.usuarioactivities.adapters.PublicacionAdapter
import com.example.escomfind.utilidades.ApiClient
import com.example.escomfind.utilidades.SessionManager
import okhttp3.*
import java.io.IOException
import org.json.JSONObject
import com.example.escomfind.utilidades.ApiRoutes

//Clase de las publicaciones del usuario
class PublicacionesActivity : NavegacionActivity() {

    private lateinit var adapter: PublicacionAdapter

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var tvSinPublicaciones: TextView
    private lateinit var recyclerView: RecyclerView


    private val lista = mutableListOf<Publicacion>()
    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@PublicacionesActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.mis_publicaciones)
        setupNavigation()
        session = SessionManager(this)

        swipeRefresh = findViewById(R.id.swipeRefresh)
        recyclerView = findViewById(R.id.recyclerPublicaciones)
        recyclerView.layoutManager = LinearLayoutManager(this)
        tvSinPublicaciones = findViewById(R.id.tvSinPublicaciones)
        adapter = PublicacionAdapter(lista, esMia = true, client = client, mostrarBotonEditar = true, context = this)
        recyclerView.adapter = adapter


        cargarMisPublicaciones()

        swipeRefresh.setOnRefreshListener {
            cargarMisPublicaciones()
        }

    }

    private fun cargarMisPublicaciones() {


        val url = ApiRoutes.misPublicaciones()

        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    swipeRefresh.isRefreshing = false
                    Toast.makeText(this@PublicacionesActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()  // ← Usa context

                }


            }

            override fun onResponse(call: Call, response: Response) {

                val body = response.body?.string()

                if (response.isSuccessful && body != null) {

                    val json = JSONObject(body)
                    val array = json.getJSONArray("publicaciones")


                    val nuevas = mutableListOf<Publicacion>()

                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)

                        val publicacion = Publicacion(
                            idpublicacion = obj.getInt("idpublicacion"),
                            estado = obj.getString("estado"),
                            categoria = obj.getString("categoria"),
                            fecha_publicacion = obj.getString("fecha_publicacion"),
                            fecha_evento = obj.getString("fecha_evento"),
                            lugar = obj.getString("lugar"),
                            descripcion = obj.getString("descripcion"),
                            imagen = obj.getString("imagen"),
                            nombre_usuario = obj.getString("username"),
                            reclamado_por = obj.getString("reclamado_por"),
                            verificado = obj.optInt("verificado", 0)
                        )

                        nuevas.add(publicacion)
                    }

                    runOnUiThread {

                        adapter.actualizarLista(nuevas)
                        swipeRefresh.isRefreshing = false
                        if (nuevas.isEmpty()) {
                            recyclerView.visibility = View.GONE
                            tvSinPublicaciones.visibility = View.VISIBLE
                        } else {
                            recyclerView.visibility = View.VISIBLE
                            tvSinPublicaciones.visibility = View.GONE
                        }
                    }
                }
            }
        })
    }


}