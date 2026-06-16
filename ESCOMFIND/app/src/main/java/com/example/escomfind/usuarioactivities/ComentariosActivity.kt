package com.example.escomfind.usuarioactivities

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.usuarioactivities.adapters.Comentario
import com.example.escomfind.usuarioactivities.adapters.ComentariosAdapter
import com.example.escomfind.utilidades.ApiClient
import com.example.escomfind.utilidades.SessionManager
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes


class ComentariosActivity  : NavegacionActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var etComentario: EditText
    private lateinit var btnEnviar: ImageButton
    private val lista = mutableListOf<Comentario>()
    private lateinit var adapter: ComentariosAdapter
    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@ComentariosActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    private var idPublicacion = 0
    private var idUsuario: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.comentarios)

        val session = SessionManager(this)
        idUsuario = session.obtenerIdUsuario()!!.toInt()

        idPublicacion = intent.getIntExtra("idpublicacion", 0)

        recycler = findViewById(R.id.recyclerComentarios)
        etComentario = findViewById(R.id.etComentario)
        btnEnviar = findViewById(R.id.btnEnviarComentario)

        adapter = ComentariosAdapter(lista, idUsuario) { idcomentario ->
            eliminarComentario(idcomentario)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        cargarComentarios()

        btnEnviar.setOnClickListener {
            enviarComentario()
        }

        setupNavigation()
    }

    private fun cargarComentarios() {
        val request = Request.Builder()
            .url(ApiRoutes.comentariosDePublicacion(idPublicacion))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val json = JSONArray(response.body!!.string())
                lista.clear()

                for (i in 0 until json.length()) {
                    val obj = json.getJSONObject(i)
                    lista.add(
                        Comentario(
                            obj.getString("username"),
                            obj.getString("comentario"),
                            obj.getString("fechacomentario"),
                                    obj.getInt("verificado"),
                                            obj.getInt("idcomentario"),
                            obj.optInt("idusuario")
                        )
                    )
                }

                runOnUiThread { adapter.notifyDataSetChanged() }
            }

            override fun onFailure(call: Call, e: IOException) {}
        })
    }

    private fun enviarComentario() {
        val texto = etComentario.text.toString()

        val json = JSONObject()
        json.put("idusuario", idUsuario)
        json.put("idpublicacion", idPublicacion)
        json.put("comentario", texto)

        val body = json.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(ApiRoutes.crearComentario())
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    etComentario.text.clear()
                    cargarComentarios()
                }
            }
            override fun onFailure(call: Call, e: IOException) {}
        })
    }

    private fun eliminarComentario(idcomentario: Int) {
        val request = Request.Builder()
            .url(ApiRoutes.eliminarComentario(idcomentario))
            .delete()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                runOnUiThread { cargarComentarios() }
            }
            override fun onFailure(call: Call, e: IOException) {}
        })
    }
}