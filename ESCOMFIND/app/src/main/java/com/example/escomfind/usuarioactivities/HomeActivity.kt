package com.example.escomfind.usuarioactivities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.usuarioactivities.adapters.Publicacion
import com.example.escomfind.usuarioactivities.adapters.PublicacionAdapter
import com.example.escomfind.utilidades.ApiClient
import org.json.JSONObject
import java.io.IOException
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import com.example.escomfind.utilidades.ApiRoutes


class HomeActivity : NavegacionActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var publicacionAdapter: PublicacionAdapter
    private val listaPublicaciones = mutableListOf<Publicacion>()
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@HomeActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home)
        setupNavigation()

        recyclerView = findViewById(R.id.recyclerPublicaciones)
        recyclerView.layoutManager = LinearLayoutManager(this)
        publicacionAdapter = PublicacionAdapter(listaPublicaciones, esMia = false, client = client, mostrarBotonEditar = false, context = this)
        recyclerView.adapter = publicacionAdapter
        swipeRefresh = findViewById(R.id.swipeRefresh)

        swipeRefresh.setOnRefreshListener {
            cargarPublicaciones()
        }

        swipeRefresh.isRefreshing = true
        cargarPublicaciones()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun cargarPublicaciones() {

        val url = ApiRoutes.todasLasPublicaciones()

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    swipeRefresh.isRefreshing = false

                    Toast.makeText(
                        this@HomeActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {

                val body = response.body?.string()

                runOnUiThread {
                    swipeRefresh.isRefreshing = false
                }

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
                        publicacionAdapter.actualizarLista(nuevas)
                    }
                }
            }
        })
    }
}