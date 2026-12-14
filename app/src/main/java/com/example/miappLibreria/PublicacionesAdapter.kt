package com.example.miappLibreria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.Locale

class PublicacionesAdapter(
    private var listaPublicaciones: List<Publicacion>,
    private val uidActual: String,
    private val alBorrar: (Publicacion) -> Unit
) : RecyclerView.Adapter<PublicacionesAdapter.PublicacionViewHolder>() {

    //Relaciono los elementos de cada publicación con sus variables
    class PublicacionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val autor: TextView = itemView.findViewById(R.id.tvAutorPublicacion)
        val fecha: TextView = itemView.findViewById(R.id.tvFechaPublicacion)
        val texto: TextView = itemView.findViewById(R.id.tvTextoPublicacion)
        val imagen: ImageView = itemView.findViewById(R.id.ivImagenPublicacion)
        val botonBorrar: Button = itemView.findViewById(R.id.btnBorrarPublicacion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PublicacionViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_publicacion, parent, false)

        return PublicacionViewHolder(vista)
    }

    override fun onBindViewHolder(holder: PublicacionViewHolder, position: Int) {
        val publicacion = listaPublicaciones[position]

        //Muestra de los datos de la publicación
        holder.autor.text = publicacion.autorNombre

        holder.texto.text = if (publicacion.libroTitulo.isNotBlank()) {
            "Libro compartido: ${publicacion.libroTitulo}\n\n${publicacion.texto}"
        } else {
            publicacion.texto
        }

        val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        holder.fecha.text = publicacion.fecha?.toDate()?.let {
            formatoFecha.format(it)
        } ?: "Publicando..."

        if (publicacion.imagenUrl.isNotBlank()) {
            holder.imagen.visibility = View.VISIBLE

            Glide.with(holder.itemView.context)
                .load(publicacion.imagenUrl)
                .into(holder.imagen)
        } else {
            holder.imagen.visibility = View.GONE
            Glide.with(holder.itemView.context).clear(holder.imagen)
        }

        //Solo permito mostrar el botón de borrar en publicaciones propias
        if (publicacion.autorUid == uidActual) {
            holder.botonBorrar.visibility = View.VISIBLE

            holder.botonBorrar.setOnClickListener {
                alBorrar(publicacion)
            }
        } else {
            holder.botonBorrar.visibility = View.GONE
            holder.botonBorrar.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int {
        return listaPublicaciones.size
    }

    //Por útlimo hago una actualizacion de la lista cuando llegan nuevas publicaciones
    fun actualizarPublicaciones(nuevaLista: List<Publicacion>) {
        listaPublicaciones = nuevaLista
        notifyDataSetChanged()
    }
}