package com.example.miappLibreria.data

import android.content.Context
import com.example.miappLibreria.AppDatabase
import com.example.miappLibreria.Libro
import com.example.miappLibreria.LibroOnlineGuardado

class RepositorioLibros(context: Context) {

    //Aqui creo la variable baseDatos para acceder a la base de datos y así poder utilzar sus funciones
    private val baseDatos = AppDatabase.obtener(context)

    //Creo la función buscarLibros tal y como dice el nombre es para buscar libros
    //dentro de la API en Open Library
    suspend fun buscarLibros(titulo: String): List<LibroOnline> {
        return RetrofitClient.api.buscarLibros(titulo).docs
    }

    //Para guardar los libros encontrados sin perder los datos que ya tenía:
    suspend fun guardarLibros(userId: String, libros: List<LibroOnline>) {
        val librosGuardados = libros.map { libro ->
            val anterior = baseDatos.libroOnlineDao().obtenerPorKey(userId, libro.key)

            LibroOnlineGuardado(
                userId = userId,
                key = libro.key,
                titulo = libro.title,
                autores = libro.autores?.joinToString(", ")
                    ?: "Autor desconocido",
                fechaPublicacion = libro.fechaPublicacion,
                descripcion = anterior?.descripcion,
                portadaId = libro.portadaId ?: anterior?.portadaId,
                favorito = anterior?.favorito ?: false
            )
        }
        baseDatos.libroOnlineDao().insertarTodos(librosGuardados)
    }

    //La siguiente función sirve para buscar en Room los libros guardados cuando no hay conexión
    suspend fun buscarLibrosGuardados(userId: String, titulo: String): List<LibroOnline> {
        return baseDatos.libroOnlineDao().buscarPorTitulo(userId, titulo).map { libro ->
            LibroOnline(
                key = libro.key,
                title = libro.titulo,
                autores = libro.autores.split(", "),
                fechaPublicacion = libro.fechaPublicacion,
                portadaId = libro.portadaId
            )
        }
    }

    //Esta función sirve para obtener los datos de un libro que ya esté guardado en Room
    suspend fun obtenerLibroGuardado(userId: String, key: String): LibroOnlineGuardado? {
        return baseDatos.libroOnlineDao().obtenerPorKey(userId, key)
    }

    //Con esta función guardo los detalles del libro, conservando también si está marcado como favorito
    suspend fun guardarDetalle(libro: LibroOnlineGuardado) {
        baseDatos.libroOnlineDao().insertar(libro)
    }

    //Para cambiar el estado de favorito de un libro:
    suspend fun cambiarFavorito(userId: String, key: String, favorito: Boolean) {
        baseDatos.libroOnlineDao().cambiarFavorito(userId, key, favorito)
    }

    //Y por último obtengo los libros marcados como favoritos
    suspend fun obtenerFavoritos(userId: String): List<LibroOnline> {
        return baseDatos.libroOnlineDao().obtenerFavoritos(userId).map { libro ->
            LibroOnline(
                key = libro.key,
                title = libro.titulo,
                autores = libro.autores.split(", "),
                fechaPublicacion = libro.fechaPublicacion,
                portadaId = libro.portadaId
            )
        }
    }

    //Guarda un libro de la biblioteca local en Room
    suspend fun guardarLibro(libro: Libro) {
        baseDatos.libroDao().insertar(libro)
    }

    //Obtiene los libros locales guardados en Room
    suspend fun obtenerLibrosLocales(userId: String): List<Libro> {
        return baseDatos.libroDao().obtenerTodos(userId)
    }

    // Con la siguiente función se elimina de la base de datos el libro que seleccionado
    suspend fun borrarLibro(libro: Libro) {
        baseDatos.libroDao().borrar(libro)
    }

    //Obtiene los detalles de un libro desde Open Library
    suspend fun obtenerDetalle(id: String): DetalleLibroOnline {
        return RetrofitClient.api.obtenerDetalle(id)
    }
}
