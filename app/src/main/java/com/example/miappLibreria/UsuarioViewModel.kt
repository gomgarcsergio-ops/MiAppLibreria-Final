package com.example.miappLibreria

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class UsuariosViewModel : ViewModel() {

    private val repositorio = RepositorioComunidad()

    private val _usuarios = MutableLiveData<List<PerfilUsuario>>()
    val usuarios: LiveData<List<PerfilUsuario>> = _usuarios

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    //Solicita al repositorio los usuarios de la comunidad
    fun cargarUsuarios(uidActual: String) {
        _cargando.value = true

        repositorio.obtenerUsuarios(uidActual) { resultado, error ->

            _cargando.value = false

            if (resultado != null) {
                _usuarios.value = resultado

                if (resultado.isEmpty()) {
                    _mensaje.value = "Todavía no hay otros usuarios"
                } else {
                    _mensaje.value = ""
                }
            } else {
                _mensaje.value = error ?: "Error al cargar los usuarios"
            }
        }
    }
}