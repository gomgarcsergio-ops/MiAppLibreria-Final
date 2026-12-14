package com.example.miappLibreria

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration

class ChatViewModel : ViewModel() {

    private val repositorio = RepositorioComunidad()

    private val _mensajes = MutableLiveData<List<Mensaje>>()
    val mensajes: LiveData<List<Mensaje>> = _mensajes

    private val _mensaje = MutableLiveData<String>()
    val mensaje: LiveData<String> = _mensaje

    private val _cargando = MutableLiveData<Boolean>()
    val cargando: LiveData<Boolean> = _cargando

    private val _enviando = MutableLiveData<Boolean>()
    val enviando: LiveData<Boolean> = _enviando

    private val _conversacionPreparada = MutableLiveData(false)
    val conversacionPreparada: LiveData<Boolean> = _conversacionPreparada

    private var escucha: ListenerRegistration? = null
    private var uidActual: String = ""
    private var uidOtro: String = ""
    private var conversacionId: String? = null

    //Prepara la conversación y activa la escucha de mensajes
    fun iniciarConversacion(uidActual: String, uidOtro: String) {

        if (this.uidActual == uidActual &&
            this.uidOtro == uidOtro &&
            conversacionId != null
        ) return

        detenerEscucha()

        this.uidActual = uidActual
        this.uidOtro = uidOtro

        _cargando.value = true
        _mensaje.value = ""

        repositorio.prepararConversacion(uidActual, uidOtro) { id, error ->

            if (id != null) {
                conversacionId = id
                escucharMensajes(id)
                _conversacionPreparada.value = true
            } else {
                conversacionId = null
                _mensaje.value = error ?: "No se ha podido iniciar la conversación"
                _conversacionPreparada.value = false
            }

            _cargando.value = false
        }
    }

    //Escucha los mensajes de la conversación en tiempo real
    private fun escucharMensajes(convId: String) {

        escucha?.remove()

        escucha = repositorio.escucharMensajes(convId) { resultado, error ->

            if (resultado != null) {
                _mensajes.value = resultado
                _mensaje.value = ""
            } else {
                _mensaje.value = error ?: "No se han podido cargar los mensajes"
            }
        }
    }

    //Envía un mensaje al otro usuario
    fun enviarMensaje(texto: String, alTerminar: (Boolean) -> Unit) {

        if (texto.isBlank()) {
            _mensaje.value = "El mensaje no puede estar vacío"
            alTerminar(false)
            return
        }

        if (conversacionId == null) {
            _mensaje.value = "La conversación todavía no está preparada"
            alTerminar(false)
            return
        }

        _enviando.value = true

        repositorio.enviarMensaje(uidActual, uidOtro, texto) { error ->

            _enviando.value = false

            if (error == null) {
                alTerminar(true)
            } else {
                _mensaje.value = error
                alTerminar(false)
            }
        }
    }

    //Desactiva la escucha de mensajes
    fun detenerEscucha() {
        escucha?.remove()
        escucha = null
        conversacionId = null
        _conversacionPreparada.value = false
    }

    //Borra la escucha cuando se destruye el ViewModel
    override fun onCleared() {
        super.onCleared()
        detenerEscucha()
    }
}