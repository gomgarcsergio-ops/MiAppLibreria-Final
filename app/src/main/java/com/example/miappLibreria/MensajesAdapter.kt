package com.example.miappLibreria

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class MensajesAdapter(
    private val uidActual: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mensajes = emptyList<Mensaje>()

    companion object {
        private const val MENSAJE_PROPIO = 1
        private const val MENSAJE_OTRO = 2
    }

    //Actualiza la lista de mensajes
    fun actualizarLista(nuevaLista: List<Mensaje>) {
        mensajes = nuevaLista
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (mensajes[position].autorUid == uidActual) {
            MENSAJE_PROPIO
        } else {
            MENSAJE_OTRO
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        val vista = if (viewType == MENSAJE_PROPIO) {
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mensaje_propio, parent, false)
        } else {
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mensaje_otro, parent, false)
        }

        return MensajeViewHolder(vista)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        val mensaje = mensajes[position]
        val vistaHolder = holder as MensajeViewHolder

        vistaHolder.texto.text = mensaje.texto

        vistaHolder.fecha.text = mensaje.fecha?.toDate()?.let {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
        } ?: ""
    }

    override fun getItemCount(): Int {
        return mensajes.size
    }

    class MensajeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val texto: TextView = itemView.findViewById(R.id.tvTextoMensaje)
        val fecha: TextView = itemView.findViewById(R.id.tvFechaMensaje)
    }
}