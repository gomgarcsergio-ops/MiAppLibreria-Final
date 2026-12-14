package com.example.miappLibreria

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

//En la siguiente interfaz he creado las operaciones para trabajar con los libros en la base de datos
@Dao
interface LibroDao {

    //Se encarga de guardar los libros en la base de datos
    @Insert
    suspend fun insertar(libro: Libro)

    //Con el @Query logro obtener todos los libros guardados del usuario actual
    //y los primeros que muestra mi apliación son los creados más recientemente
    @Query("SELECT * FROM libros WHERE userId = :userId ORDER BY id DESC")
    suspend fun obtenerTodos(userId: String): List<Libro>

    //Por último @Delete que se encarga de borrar de la base de datos el libro que recibe
    @Delete
    suspend fun borrar(libro: Libro)
}
