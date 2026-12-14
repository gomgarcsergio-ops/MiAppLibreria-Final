package com.example.miappLibreria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.miappLibreria.data.LibroOnline

class LibroOnlineAdapter(
    private val libros: List<LibroOnline>,
    private val alPulsar: (LibroOnline) -> Unit = {}
) : RecyclerView.Adapter<LibroOnlineAdapter.LibroViewHolder>() {

    class LibroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textoTitulo: TextView = itemView.findViewById(R.id.textoTituloLibroOnline)
        val textoAutores: TextView = itemView.findViewById(R.id.textoAutoresLibroOnline)
        val textoAnio: TextView = itemView.findViewById(R.id.textoAnioLibroOnline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_libro_online, parent, false)

        return LibroViewHolder(vista)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = libros[position]

        //Para mostrar el título, los autores y el año de publicación:
        holder.textoTitulo.text = libro.title
        holder.textoAutores.text =
            libro.autores?.joinToString(", ") ?: "Autor desconocido"
        holder.textoAnio.text =
            libro.fechaPublicacion?.toString() ?: "Año desconocido"

        //Con holder.itemView... se abren los detalles cuando se pulsa un libro
        holder.itemView.setOnClickListener {
            alPulsar(libro)
        }
    }

    override fun getItemCount(): Int {
        return libros.size
    }
}