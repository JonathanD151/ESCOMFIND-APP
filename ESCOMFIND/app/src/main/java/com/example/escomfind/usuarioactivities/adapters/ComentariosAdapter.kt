package com.example.escomfind.usuarioactivities.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.escomfind.R

class ComentariosAdapter (private val lista: List<Comentario>,
                          private val idUsuarioActual: Int,          // ← nuevo
                          private val onEliminar: (Int) -> Unit) :
    RecyclerView.Adapter<ComentariosAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val usuario: TextView = view.findViewById(R.id.cUsuario)
        val fecha: TextView = view.findViewById(R.id.cFecha)
        val comentario: TextView = view.findViewById(R.id.cComentario)
        val cIconVerificado: ImageView = itemView.findViewById(R.id.cIconVerificado)
        val cTxtVerificado: TextView = itemView.findViewById(R.id.cTxtVerificado)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btneliminarcomentario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_comentario, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val c = lista[position]
        holder.usuario.text = c.username
        holder.fecha.text = c.fechacomentario
        holder.comentario.text = c.comentario
        holder.cIconVerificado.visibility = View.VISIBLE
        holder.cTxtVerificado.visibility = View.VISIBLE

        if (c.verificado == 1) {
            holder.cTxtVerificado.text = "Verificado"
            holder.cTxtVerificado.setTextColor(Color.parseColor("#0AA410"))
            holder.cIconVerificado.setColorFilter(Color.parseColor("#0AA410"))
        } else {
            holder.cTxtVerificado.text = "No verificado"
            holder.cTxtVerificado.setTextColor(Color.parseColor("#888888"))
            holder.cIconVerificado.setColorFilter(Color.parseColor("#888888"))
        }

        if (c.idusuario == idUsuarioActual) {
            holder.btnEliminar.visibility = View.VISIBLE
            holder.btnEliminar.setOnClickListener {
                onEliminar(c.idcomentario)
            }
        } else {
            holder.btnEliminar.visibility = View.GONE
        }
    }
}

data class Comentario(
    val username: String,
    val comentario: String,
    val fechacomentario: String,
    val verificado: Int,
    val idcomentario: Int,
    val idusuario: Int
)