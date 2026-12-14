package com.example.miappLibreria

import com.google.firebase.Timestamp

data class Publicacion(
    val id: String = "",
    val autorUid: String = "",
    val autorNombre: String = "",
    val texto: String = "",
    val imagenUrl: String = "",
    val libroKey: String = "",
    val libroTitulo: String = "",
    val fecha: Timestamp? = null
)