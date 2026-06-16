package com.example.escomfind.usuarioactivities.adapters

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.escomfind.R
import com.example.escomfind.usuarioactivities.EditarPublicacionActivity
import com.google.firebase.Timestamp
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.LinearLayout
import android.widget.Toast
import com.example.escomfind.usuarioactivities.ComentariosActivity
import com.example.escomfind.usuarioactivities.network.RetrofitClient
import com.example.escomfind.utilidades.ApiClient
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import com.example.escomfind.utilidades.ApiRoutes
import com.google.android.material.chip.Chip

class PublicacionAdapter(
    private val listaOriginal: MutableList<Publicacion>,
    private val esMia: Boolean,
    private val mostrarBotonEditar: Boolean = false,
    private val client: OkHttpClient,
    private val context: Context,

) : RecyclerView.Adapter<PublicacionAdapter.PublicacionViewHolder>() {

    private val lista = mutableListOf<Publicacion>()

    init {
        lista.addAll(listaOriginal)
    }
    class PublicacionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPerfil: ImageView = view.findViewById(R.id.imgPerfil)
        val tvNombreUsuario: TextView = view.findViewById(R.id.tvNombreUsuario)
        val tvFechaPublicacion: TextView = view.findViewById(R.id.tvFechaPublicacion)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val tvCategoria: TextView = view.findViewById(R.id.tvCategoria)
        val imgObjeto: ImageView = view.findViewById(R.id.imgObjeto)
        val tvFechaEvento: TextView = view.findViewById(R.id.tvFechaEvento)
        val tvLugar: TextView = view.findViewById(R.id.Lugar)
        val tvDescripcion: TextView = view.findViewById(R.id.Descripcion)
        val btnEditar: ImageButton = view.findViewById(R.id.btnEditar)
        val txtReclamado: TextView = view.findViewById(R.id.reclamo)
        val btnBorrar: ImageButton = itemView.findViewById(R.id.btnBorrar)
        val layoutComentarios: LinearLayout = itemView.findViewById(R.id.layoutComentarios)
        val cantidadcomentarios: TextView = itemView.findViewById(R.id.cantidadcomentarios)
        val chipVerificado: Chip = itemView.findViewById(R.id.chipVerificado)
        val btnReportar: ImageButton = view.findViewById(R.id.btnReportar)






    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PublicacionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.publicacion, parent, false)
        return PublicacionViewHolder(view)


    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: PublicacionViewHolder, position: Int) {
        val publicacion = lista[position]

        holder.tvFechaPublicacion.text = "Publicado el: ${publicacion.fecha_publicacion}"

        holder.tvNombreUsuario.text = publicacion.nombre_usuario
        holder.tvEstado.text = "🔍 Estado: ${publicacion.estado}"
        holder.tvCategoria.text = "Categoría: ${publicacion.categoria}"
        holder.tvFechaEvento.text = "Fecha del suceso: ${publicacion.fecha_evento}"
        holder.tvLugar.text = "Lugar: ${publicacion.lugar}"
        holder.tvDescripcion.text = "Descripción: ${publicacion.descripcion}"
        holder.txtReclamado.text = "Reclamado por: ${
            if (publicacion.reclamado_por.isNullOrBlank()) "sin reclamar"
            else publicacion.reclamado_por
        }"
        holder.btnReportar.setOnClickListener {
            mostrarDialogoReporte(context, publicacion.idpublicacion)
        }


        val urlImagen = publicacion.imagen?.let {
            ApiRoutes.imagen(it)
        }



        Glide.with(holder.itemView.context)
            .load(urlImagen)
            .placeholder(R.drawable.imagen_icono)
            .error(R.drawable.imagen_icono)
            .into(holder.imgObjeto)

        holder.imgPerfil.setImageResource(R.drawable.user_vector)

        if (mostrarBotonEditar) {
            holder.btnEditar.visibility = View.VISIBLE

            holder.btnEditar.setOnClickListener {
                val context = holder.itemView.context
                val intent = Intent(context, EditarPublicacionActivity::class.java)
                intent.putExtra("idpublicacion", publicacion.idpublicacion)
                context.startActivity(intent)
            }

        } else {
            holder.btnEditar.visibility = View.GONE
        }

        if (esMia) {
            holder.btnBorrar.visibility = View.VISIBLE

            holder.btnBorrar.setOnClickListener {

                val context = holder.itemView.context



                AlertDialog.Builder(context)
                    .setTitle("Eliminar publicación")
                    .setMessage("¿Seguro que deseas eliminar esta publicación?")
                    .setPositiveButton("Sí") { _, _ ->

                        val url = ApiRoutes.detallePublicacion(publicacion.idpublicacion)



                        val request = Request.Builder()
                            .url(url)
                            .delete("".toRequestBody(null)) // body vacío
                            .build()

                        client.newCall(request).enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {}

                            override fun onResponse(call: Call, response: Response) {
                                if (response.isSuccessful) {
                                    (context as Activity).runOnUiThread {
                                        listaOriginal.removeAt(holder.adapterPosition)
                                        notifyItemRemoved(holder.adapterPosition)
                                        Toast.makeText(context, "Publicación eliminada", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        })
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        } else {
            holder.btnBorrar.visibility = View.GONE
            holder.btnBorrar.setOnClickListener(null)
        }

        holder.layoutComentarios.setOnClickListener {
            val intent = Intent(holder.itemView.context, ComentariosActivity::class.java)
            intent.putExtra("idpublicacion", publicacion.idpublicacion)
            holder.itemView.context.startActivity(intent)
        }

        cargarContadorComentarios(publicacion.idpublicacion, holder.cantidadcomentarios)

        if (publicacion.verificado == 1) {
            holder.chipVerificado.text = "Verificado"
            holder.chipVerificado.setTextColor(Color.parseColor("#0AA410"))
            holder.chipVerificado.chipBackgroundColor =
                ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
        } else {
            holder.chipVerificado.text = "No verificado"
            holder.chipVerificado.setTextColor(Color.parseColor("#9E9E9E"))
            holder.chipVerificado.chipBackgroundColor =
                ColorStateList.valueOf(Color.parseColor("#F5F5F5"))
        }

        holder.chipVerificado.visibility = View.VISIBLE



    }

    override fun getItemCount() = lista.size

    fun filtrar(
        encontreUnObjeto: Boolean,
        buscoUnObjeto: Boolean,
        reclamados: Boolean,
        recientes: Boolean,
        antiguos: Boolean,
        categorias: List<String>,
        textoBusqueda: String
    ) {

        var filtrada = listaOriginal.toList()

        // 🔹 FILTRO POR ESTADO
        if (encontreUnObjeto || buscoUnObjeto || reclamados) {
            filtrada = filtrada.filter {
                (encontreUnObjeto && it.estado == "Encontre un objeto") ||
                        (buscoUnObjeto && it.estado == "Busco un objeto") ||
                        (reclamados && it.estado == "Reclamado")
            }
        }

        // 🔹 FILTRO POR CATEGORÍA
        if (categorias.isNotEmpty()) {
            filtrada = filtrada.filter {
                categorias.contains(it.categoria)
            }
        }

        if (textoBusqueda.isNotBlank()) {
            filtrada = filtrada.filter { pub ->
                pub.nombre_usuario.contains(textoBusqueda, true) ||
                        pub.descripcion.contains(textoBusqueda, true) ||
                        pub.lugar.contains(textoBusqueda, true)
            }
        }

        // 🔹 ORDEN POR FECHA
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())

        filtrada = when {
            recientes -> filtrada.sortedByDescending {
                runCatching { sdf.parse(it.fecha_publicacion) }.getOrNull()
            }
            antiguos -> filtrada.sortedBy {
                runCatching { sdf.parse(it.fecha_publicacion) }.getOrNull()
            }
            else -> filtrada
        }

        lista.clear()
        lista.addAll(filtrada)
        notifyDataSetChanged()
    }



    fun actualizarLista(nuevaLista: List<Publicacion>) {
        listaOriginal.clear()
        listaOriginal.addAll(nuevaLista)

        lista.clear()
        lista.addAll(nuevaLista)

        notifyDataSetChanged()
    }

    private fun cargarContadorComentarios(idPublicacion: Int, tv: TextView) {


        val request = Request.Builder()
            .url(ApiRoutes.contarComentarios(idPublicacion))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val json = JSONObject(response.body!!.string())
                val total = json.getInt("total")

                tv.post {
                    tv.text = " $total comentarios"
                }
            }

            override fun onFailure(call: Call, e: IOException) {}
        })
    }

    private fun mostrarDialogoReporte(context: Context, idPublicacion: Int) {

        val opcionesVisuales = arrayOf(
            "Información falsa",
            "Contenido inapropiado"
        )

        val valoresBD = arrayOf(
            "INFORMACION_FALSA",
            "CONTENIDO_INAPROPIADO"
        )

        AlertDialog.Builder(context)
            .setTitle("Reportar publicación")
            .setItems(opcionesVisuales) { _, which ->

                val asunto = valoresBD[which]

                enviarReporte(context, idPublicacion, asunto)
            }
            .show()
    }

    private fun enviarReporte(
        context: Context,
        idPublicacion: Int,
        asunto: String
    ) {

        val request = ReporteRequest(idPublicacion, asunto)

        val api = RetrofitClient.getInstance(context) {
            // sesión expirada
        }

        api.reportarPublicacion(request)
            .enqueue(object : retrofit2.Callback<Void> {

                override fun onResponse(
                    call: retrofit2.Call<Void>,
                    response: retrofit2.Response<Void>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(context, "Reporte enviado", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Error o ya reportaste", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<Void>,
                    t: Throwable
                ) {
                    Toast.makeText(context, "Error de red", Toast.LENGTH_SHORT).show()
                }
            })
    }




}

data class Publicacion(
    val nombre_usuario: String = "",
    val estado: String = "",
    val categoria: String = "",
    val fecha: String = "",
    val lugar: String = "",
    val descripcion: String = "",
    val imagenUrl: String = "",
    val fechaPublicacion: Timestamp? = null,
    val idpublicacion: Int,
    val fecha_publicacion: String,
    val fecha_evento: String,
    val imagen: String?,
    val reclamado_por: String,
    val verificado: Int = 0
)

data class ReporteRequest(
    val idpublicacion: Int,
    val asunto: String
)