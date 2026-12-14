package com.example.miappLibreria

import androidx.room.Entity
import androidx.room.PrimaryKey

// He creado la siguiente clase para que el libro que se cree y sus datos se guarden en una tabla
//a la que he llamado "libros" como se ve debajo
@Entity(tableName = "libros")
data class Libro(

    //Y para identificar cada libro he creado la variable id que se va generando automaticamente
    //por cada libro que se cree
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    //uid del usuario dueño del libro (cada cuenta solo ve los suyos)
    val userId: String,

    val titulo: String,
    val autor: String,
    val genero: String,
    val descripcion: String,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val fotoPath: String? = null
)
