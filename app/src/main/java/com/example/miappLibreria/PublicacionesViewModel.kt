package com.example.miappLibreria

import android.content.Context
import android.net.Uri

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration

class PublicacionesViewModel : ViewModel() {

    private val repositorio = RepositorioComunidad()

    private val _publicaciones = MutableLiveData<List<Publicacion>>()
    val publicaciones: LiveData<List<Publicacion>> = _publicaciones

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    private var escucha: ListenerRegistration? = null

    //Activa la escucha de publicaciones en tiempo real
    fun escucharPublicaciones() {

        if (escucha != null) return

        _cargando.value = true

        escucha = repositorio.escucharPublicaciones { resultado, error ->

            _cargando.value = false

            if (resultado != null) {
                _publicaciones.value = resultado
                _mensaje.value = ""
            } else {
                _mensaje.value = error ?: "Error al cargar las publicaciones"
            }
        }
    }

    //Desactiva la escucha cuando se abandona el feed
    fun detenerEscucha() {
        escucha?.remove()
        escucha = null
    }

    //Para comprobar el texto y crear una publicación:
    fun crearPublicacion(uid: String, nombre: String, texto: String) {
        crearConNombre(uid, nombre, texto, "", "", "")
    }

    //Obtiene el nombre del usuario antes de crear la publicación
    fun crearPublicacion(uid: String, texto: String) {
        crearPublicacionConImagen(uid, texto, "")
    }

    //Crea una publicación con imagen y con un libro opcional
    fun crearPublicacionConImagen(
        uid: String,
        texto: String,
        imagenUrl: String,
        libroKey: String = "",
        libroTitulo: String = ""
    ) {

        if (texto.isBlank()) {
            _mensaje.value = "La publicación no puede estar vacía"
            return
        }

        _cargando.value = true

        repositorio.obtenerPerfil(uid) { perfil, error ->

            if (perfil == null) {
                _cargando.value = false
                _mensaje.value = error ?: "No se ha podido obtener el perfil"
            } else {

                crearConNombre(
                    uid,
                    perfil.nombre,
                    texto,
                    imagenUrl,
                    libroKey,
                    libroTitulo
                )
            }
        }
    }

    //Guarda la publicación en Firestore
    private fun crearConNombre(
        uid: String,
        nombre: String,
        texto: String,
        imagenUrl: String,
        libroKey: String,
        libroTitulo: String
    ) {
        if (texto.isBlank()) {
            _mensaje.value = "La publicación no puede estar vacía"
            return
        }

        _cargando.value = true

        repositorio.crearPublicacion(
            uid,
            nombre,
            texto,
            imagenUrl,
            libroKey,
            libroTitulo
        ) { error ->

            _cargando.value = false

            if (error == null) {
                _mensaje.value = "Publicación creada correctamente"
            } else {
                _mensaje.value = error
            }
        }
    }

    //borrarPublicacion se encarga de eliminar una publicación del usuario actual
    fun borrarPublicacion(publicacion: Publicacion, uidActual: String) {

        _cargando.value = true

        repositorio.borrarPublicacion(publicacion, uidActual) { error ->

            _cargando.value = false

            if (error == null) {
                _mensaje.value = "Publicación eliminada correctamente"
            } else {
                _mensaje.value = error
            }
        }
    }

    //Borra la escucha cuando se destruye el ViewModel
    override fun onCleared() {
        super.onCleared()
        detenerEscucha()
    }

    //Sube una imagen a Cloudinary a través del repositorio
    fun subirImagen(
        context: Context,
        uri: Uri,
        alTerminar: (String?, String?) -> Unit
    ) {
        repositorio.subirImagen(context, uri, alTerminar)
    }
}
