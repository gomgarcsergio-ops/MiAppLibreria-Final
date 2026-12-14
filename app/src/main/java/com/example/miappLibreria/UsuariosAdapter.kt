package com.example.miappLibreria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class UsuariosAdapter(
    private var listaUsuarios: List<PerfilUsuario>,
    private val alPulsar: (PerfilUsuario) -> Unit
) : RecyclerView.Adapter<UsuariosAdapter.UsuarioViewHolder>() {

    //Relaciono los elementos de cada fila con sus variables
    class UsuarioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val foto: ImageView = itemView.findViewById(R.id.ivFotoUsuario)
        val nombre: TextView = itemView.findViewById(R.id.tvNombreUsuario)
        val descripcion: TextView = itemView.findViewById(R.id.tvDescripcionUsuario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuario, parent, false)

        return UsuarioViewHolder(vista)
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = listaUsuarios[position]

        // Muestro los datos del usuario
        holder.nombre.text = usuario.nombre
        holder.descripcion.text = usuario.descripcion

        // Muestro la fotografía si el usuario tiene una
        if (usuario.fotoUrl.isNotBlank()) {
            holder.foto.visibility = View.VISIBLE

            Glide.with(holder.itemView.context)
                .load(usuario.fotoUrl)
                .into(holder.foto)
        } else {
            holder.foto.visibility = View.GONE
            Glide.with(holder.itemView.context).clear(holder.foto)
        }

        //Creo aviso para cuando se selecciona un usuario de la lista
        holder.itemView.setOnClickListener {
            alPulsar(usuario)
        }
    }

    override fun getItemCount(): Int {
        return listaUsuarios.size
    }

    //Actualizacion de la lista cuando llegan nuevos datos
    fun actualizarUsuarios(nuevaLista: List<PerfilUsuario>) {
        listaUsuarios = nuevaLista
        notifyDataSetChanged()
    }
}