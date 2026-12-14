package com.example.miappLibreria

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.miappLibreria.data.LibroOnline
import com.example.miappLibreria.data.DetalleLibroOnline
import com.example.miappLibreria.data.RepositorioLibros
import kotlinx.coroutines.launch
import com.example.miappLibreria.LibroOnlineGuardado

class LibrosOnlineViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repositorio = RepositorioLibros(application)

    var libros: List<LibroOnline> = emptyList()
        private set

    var mensaje: String = ""
        private set

    var cargando: Boolean = false
        private set

    //Esta función se encarga de buscar libros en Internet y si falla la conexión, intenta
    //recuperarlos de Room
    fun buscar(userId: String, titulo: String, alTerminar: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensaje = ""

            try {
                libros = repositorio.buscarLibros(titulo)

                if (libros.isEmpty()) {
                    mensaje = "No se han encontrado libros"
                } else {
                    repositorio.guardarLibros(userId, libros)
                    mensaje = "Libros encontrados: ${libros.size}"
                }
            } catch (e: Exception) {
                try {
                    libros = repositorio.buscarLibrosGuardados(userId, titulo)

                    mensaje = if (libros.isEmpty()) {
                        "No hay libros guardados para esta búsqueda"
                    } else {
                        "Sin conexión. Mostrando libros guardados"
                    }
                } catch (error: Exception) {
                    libros = emptyList()
                    mensaje = "No se han podido cargar los libros guardados"
                }
            } finally {
                cargando = false
                alTerminar()
            }
        }
    }

    //Esta segunda función sirve para obtener los libros guardados como favoritos
    fun obtenerFavoritos(userId: String, alTerminar: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensaje = ""

            try {
                libros = repositorio.obtenerFavoritos(userId)
                mensaje = "Libros favoritos: ${libros.size}"
            } catch (e: Exception) {
                libros = emptyList()
                mensaje = "No se han podido cargar los favoritos"
            } finally {
                cargando = false
                alTerminar()
            }
        }
    }

    //Esta función sirve para consultar los datos guardados de un libro
    fun obtenerLibroGuardado(
        userId: String,
        key: String,
        alTerminar: (LibroOnlineGuardado?) -> Unit
    ) {
        viewModelScope.launch {
            val libro = repositorio.obtenerLibroGuardado(userId, key)
            alTerminar(libro)
        }
    }

    //Con esta función guardo los detalles de un libro a través del repositorio
    fun guardarDetalle(libro: LibroOnlineGuardado) {
        viewModelScope.launch {
            repositorio.guardarDetalle(libro)
        }
    }

    //Aquí cambio el estado de favorito del libro seleccionado
    fun cambiarFavorito(userId: String, key: String, favorito: Boolean) {
        viewModelScope.launch {
            repositorio.cambiarFavorito(userId, key, favorito)
        }
    }

    //Guarda un libro de la biblioteca local a través del repositorio
    fun guardarLibro(libro: Libro, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repositorio.guardarLibro(libro)
                alTerminar(true)
            } catch (e: Exception) {
                alTerminar(false)
            }
        }
    }

    //Obtiene los libros de la biblioteca local a través del repositorio
    fun obtenerLibrosLocales(userId: String, alTerminar: (List<Libro>) -> Unit) {
        viewModelScope.launch {
            try {
                alTerminar(repositorio.obtenerLibrosLocales(userId))
            } catch (e: Exception) {
                alTerminar(emptyList())
            }
        }
    }

    //Elimina un libro de la biblioteca local a través del repositorio
    fun borrarLibro(libro: Libro, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repositorio.borrarLibro(libro)
                alTerminar(true)
            } catch (e: Exception) {
                alTerminar(false)
            }
        }
    }

    //Consulta los detalles de un libro a través del repositorio
    fun obtenerDetalle(id: String, alTerminar: (DetalleLibroOnline?) -> Unit) {
        viewModelScope.launch {
            try {
                alTerminar(repositorio.obtenerDetalle(id))
            } catch (e: Exception) {
                alTerminar(null)
            }
        }
    }
}
