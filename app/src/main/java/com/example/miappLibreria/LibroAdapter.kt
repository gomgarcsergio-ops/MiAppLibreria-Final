package com.example.miappLibreria

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.widget.ImageView
import java.io.File

class LibroAdapter(
    private val libros: List<Libro>,
    private val alMantenerPulsado: (Libro) -> Unit
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() {

    class LibroViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val textoTitulo: TextView = itemView.findViewById(R.id.textoTitulo)
        val textoAutor: TextView = itemView.findViewById(R.id.textoAutor)
        val imagenLibro: ImageView = itemView.findViewById(R.id.imagenLibro)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_libro, parent, false)

        return LibroViewHolder(vista)
    }

    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = libros[position]

        // Con las siguientes dos lineas se muestran el título y el autor
        holder.textoTitulo.text = libro.titulo
        holder.textoAutor.text = libro.autor

        //He creado este if para que la foto del libro se muestre tambien en la lista
        //y no solo dentro de los detalles del libro, solo en el caso de que haya una foto guardada
        if (!libro.fotoPath.isNullOrEmpty() && File(libro.fotoPath).exists()) {
            val bitmap = Fotos.cargar(libro.fotoPath)

            if (bitmap != null) {
                holder.imagenLibro.setImageBitmap(bitmap)
                holder.imagenLibro.visibility = View.VISIBLE
            } else {
                holder.imagenLibro.setImageDrawable(null)
                holder.imagenLibro.visibility = View.GONE
            }
        } else {
            holder.imagenLibro.setImageDrawable(null)
            holder.imagenLibro.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {

            //Aquí he creado un intent para abrir la pantalla donde se pueden ver los detalles del
            //libro que se haya seleccionado
            val intent = Intent(
                holder.itemView.context,
                DetalleLibroActivity::class.java
            )

            // Y aquí utilizo los intent para enviar los datos del libro seleccionado
            intent.putExtra("titulo", libro.titulo)
            intent.putExtra("autor", libro.autor)
            intent.putExtra("genero", libro.genero)
            intent.putExtra("descripcion", libro.descripcion)
            intent.putExtra("latitud", libro.latitud)
            intent.putExtra("longitud", libro.longitud)
            intent.putExtra("fotoPath", libro.fotoPath)

            holder.itemView.context.startActivity(intent)
        }

        //Este bloque de código sirve para saber cuando se mantiene pulsado un libro
        holder.itemView.setOnLongClickListener {
            alMantenerPulsado(libro)
            true
        }
    }

    override fun getItemCount(): Int {
        return libros.size
    }
}