package com.example.escomfind.usuarioactivities

import android.content.Intent
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupWindow
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.escomfind.LoginActivity
import com.example.escomfind.R
import com.example.escomfind.usuarioactivities.adapters.Publicacion
import com.example.escomfind.usuarioactivities.adapters.PublicacionAdapter
import com.example.escomfind.utilidades.ApiClient
import com.example.escomfind.utilidades.SessionManager
import org.json.JSONObject
import com.example.escomfind.utilidades.ApiRoutes

class BusquedaActivity : NavegacionActivity() {
    private lateinit var adapter: PublicacionAdapter
    private val listaPublicaciones = mutableListOf<Publicacion>()
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private val client by lazy {
        ApiClient.get(this) {
            runOnUiThread {
                val intent = Intent(this@BusquedaActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
    private lateinit var session: SessionManager
    private var textoBusqueda = ""
    private var filtroEncontre = false
    private var filtroBusco = false
    private var filtroReclamados = false
    private var filtroRecientes = false
    private var filtroAntiguos = false
    private var categoriasSeleccionadas = emptyList<String>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.busqueda)
        setupNavigation()

        session = SessionManager(this)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerPublicaciones)
        val btnFiltro = findViewById<ImageButton>(R.id.btnFiltro)
        val editBuscar = findViewById<EditText>(R.id.editBuscar)

        swipeRefresh = findViewById(R.id.swipeRefresh)

        editBuscar.addTextChangedListener {
            textoBusqueda = it.toString()
            aplicarFiltrosActuales()
        }


        adapter = PublicacionAdapter(listaPublicaciones, esMia = false, client = client, mostrarBotonEditar = false, context = this)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        btnFiltro.setOnClickListener {
            mostrarMenuFiltros(it)
        }
        swipeRefresh.setOnRefreshListener { // 👈
            cargarPublicaciones()
        }
        cargarPublicaciones()
    }

        private fun mostrarMenuFiltros(anchor: View) {
        val view = layoutInflater.inflate(R.layout.menu_filtro, null)

        val popup = PopupWindow(
            view,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        )

        popup.elevation = 20f
        popup.isOutsideTouchable = true

        // Estado
        val checkeuo = view.findViewById<CheckBox>(R.id.checkeuo)
        val checkbuo = view.findViewById<CheckBox>(R.id.checkbuo)
        val checkReclamados = view.findViewById<CheckBox>(R.id.checkEncontrados)

        // Orden
        val checkRecientes = view.findViewById<CheckBox>(R.id.checkRecientes)
        val checkAntiguos = view.findViewById<CheckBox>(R.id.checkAntiguos)

        // Categorías
            val categoriasChecks = listOf(
                Pair(view.findViewById<CheckBox>(R.id.checkRopa), "Ropa"),
                Pair(view.findViewById<CheckBox>(R.id.checkElectronicos), "Dispositivos electronicos"),
                Pair(view.findViewById<CheckBox>(R.id.checkMaterial), "Material escolar"),
                Pair(view.findViewById<CheckBox>(R.id.checkBotellas), "Botellas, tuppers u otros"),
                Pair(view.findViewById<CheckBox>(R.id.checkCartera), "Cartera (Dinero, Tarjetas,etc.)"),  // 👈 sin espacio
                Pair(view.findViewById<CheckBox>(R.id.checkAccesorios), "Accesorios (Reloj, pulseras, anillos)"),  // 👈 completo
                Pair(view.findViewById<CheckBox>(R.id.checkCredencial), "Credencial"),
                Pair(view.findViewById<CheckBox>(R.id.checkOtros), "Otros")
            )

            val listener = CompoundButton.OnCheckedChangeListener { _, _ ->

                categoriasSeleccionadas = categoriasChecks
                    .filter { it.first.isChecked }
                    .map { it.second }

                filtroEncontre = checkeuo.isChecked
                filtroBusco = checkbuo.isChecked
                filtroReclamados = checkReclamados.isChecked
                filtroRecientes = checkRecientes.isChecked
                filtroAntiguos = checkAntiguos.isChecked

                aplicarFiltrosActuales()
            }

        checkeuo.setOnCheckedChangeListener(listener)
        checkbuo.setOnCheckedChangeListener(listener)
        checkReclamados.setOnCheckedChangeListener(listener)
        checkRecientes.setOnCheckedChangeListener(listener)
        checkAntiguos.setOnCheckedChangeListener(listener)
        categoriasChecks.forEach { it.first.setOnCheckedChangeListener(listener) }

        popup.showAsDropDown(anchor, -220, 10)
    }



    private fun aplicarFiltrosActuales() {
        adapter.filtrar(
            filtroEncontre,
            filtroBusco,
            filtroReclamados,
            filtroRecientes,
            filtroAntiguos,
            categoriasSeleccionadas,
            textoBusqueda
        )
    }

    private fun cargarPublicaciones() {
        val request = Request.Builder()
            .url(ApiRoutes.todasLasPublicaciones())
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { swipeRefresh.isRefreshing = false }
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
                    }
                }
            }
        })
    }
}