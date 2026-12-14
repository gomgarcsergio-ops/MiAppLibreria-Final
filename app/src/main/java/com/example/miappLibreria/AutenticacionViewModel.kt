package com.example.miappLibreria

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AutenticacionViewModel : ViewModel() {

    private val repositorio = RepositorioAutenticacion()

    //Variables para comunicar los resultados a las Activities
    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private val _operacionCorrecta = MutableLiveData<Boolean>()
    val operacionCorrecta: LiveData<Boolean> = _operacionCorrecta

    private val _nombreUsuario = MutableLiveData<String>()
    val nombreUsuario: LiveData<String> = _nombreUsuario

    //Comprueba si existe una sesión iniciada
    fun haySesionIniciada(): Boolean {
        return repositorio.obtenerUsuarioActual() != null
    }

    //Obtiene el identificador del usuario actual
    fun obtenerUidActual(): String? {
        return repositorio.obtenerUsuarioActual()?.uid
    }

    //Inicia sesión y comunica si la operación ha terminado correctamente
    fun iniciarSesion(correo: String, contrasena: String) {
        _cargando.value = true

        repositorio.iniciarSesion(correo, contrasena) { error ->
            _cargando.postValue(false)
            _operacionCorrecta.postValue(error == null)

            if (error != null) {
                _mensaje.postValue(error)
            }
        }
    }

    //Registra una cuenta y guarda su perfil
    fun registrarUsuario(nombre: String, correo: String, contrasena: String) {
        _cargando.value = true

        repositorio.registrarUsuario(nombre, correo, contrasena) { error ->
            _cargando.postValue(false)
            _operacionCorrecta.postValue(error == null)

            if (error != null) {
                _mensaje.postValue(error)
            }
        }
    }

    //Cierra la sesión actual
    fun cerrarSesion() {
        repositorio.cerrarSesion()
    }

    //Carga el nombre del usuario desde el repositorio
    fun cargarNombreUsuario(uid: String) {
        repositorio.obtenerNombreUsuario(uid) { nombre, error ->
            if (error != null) {
                _mensaje.postValue(error)
            } else if (nombre != null) {
                _nombreUsuario.postValue(nombre)
            }
        }
    }
}
