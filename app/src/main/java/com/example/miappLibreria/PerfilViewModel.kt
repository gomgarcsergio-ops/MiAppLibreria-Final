package com.example.miappLibreria

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PerfilViewModel : ViewModel() {

    private val repositorio = RepositorioComunidad()

    private val _perfil = MutableLiveData<PerfilUsuario>()
    val perfil: LiveData<PerfilUsuario> = _perfil

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    //Solicita el perfil al repositorio
    fun cargarPerfil(uid: String) {
        _cargando.value = true

        repositorio.obtenerPerfil(uid) { resultado, error ->

            _cargando.value = false

            if (resultado != null) {
                _perfil.value = resultado
            } else {
                _mensaje.value = error ?: "Error al cargar el perfil"
            }
        }
    }

    //Comprueba los datos antes de guardar el perfil
    fun guardarPerfil(uid: String, nombre: String, descripcion: String) {

        if (nombre.isBlank()) {
            _mensaje.value = "El nombre no puede estar vacío"
            return
        }

        _cargando.value = true

        repositorio.guardarPerfil(uid, nombre.trim(), descripcion.trim()) { error ->

            _cargando.value = false

            if (error == null) {
                _mensaje.value = "Perfil guardado correctamente"
                cargarPerfil(uid)
            } else {
                _mensaje.value = error
            }
        }
    }
}