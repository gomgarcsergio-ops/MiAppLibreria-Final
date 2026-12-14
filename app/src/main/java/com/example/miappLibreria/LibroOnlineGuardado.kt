package com.example.miappLibreria

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "libros_online",
    primaryKeys = ["userId", "key"]
)
data class LibroOnlineGuardado(

    //uid del usuario (favoritos y datos guardados por cuenta)
    val userId: String,

    val key: String,
    val titulo: String,
    val autores: String,

    //Con este bloque @ColumInfo logro que se mantenga el nombre de la columna anterior para
    //conservar los datos guardados
    @ColumnInfo(name = "anioPublicacion")
    val fechaPublicacion: Int?,

    val descripcion: String? = null,
    val portadaId: Int? = null,
    val favorito: Boolean = false
)
