package com.example.miappLibreria

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatActivity : AppCompatActivity() {

    private lateinit var viewModel: ChatViewModel
    private lateinit var listaMensajes: RecyclerView
    private lateinit var campoMensaje: EditText
    private lateinit var botonEnviar: Button
    private lateinit var progreso: ProgressBar

    private lateinit var uidActual: String
    private lateinit var uidOtro: String

    private var cargandoChat = false
    private var enviandoMensaje = false
    private var conversacionPreparada = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        //Obtiene el usuario actual a través del ViewModel
        val autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]
        val uidSesion = autenticacionViewModel.obtenerUidActual()
        val uidRecibido = intent.getStringExtra("uidOtro")

        if (uidSesion == null || uidRecibido.isNullOrBlank() ||
            uidSesion == uidRecibido
        ) {
            Toast.makeText(this, "No se ha podido abrir el chat", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        uidActual = uidSesion
        uidOtro = uidRecibido

        //Relaciona los elementos del diseño con sus variables
        val nombreChat = findViewById<TextView>(R.id.tvNombreChat)
        listaMensajes = findViewById(R.id.rvMensajes)
        campoMensaje = findViewById(R.id.etMensaje)
        botonEnviar = findViewById(R.id.btnEnviarMensaje)
        progreso = findViewById(R.id.progresoChat)

        botonEnviar.isEnabled = false

        nombreChat.text = intent.getStringExtra("nombreOtro") ?: "Chat"

        //Regresa al perfil del otro usuario
        findViewById<Button>(R.id.btnVolverChat).setOnClickListener {
            finish()
        }

        listaMensajes.layoutManager = LinearLayoutManager(this)
        listaMensajes.adapter = MensajesAdapter(uidActual)

        viewModel = ViewModelProvider(this)[ChatViewModel::class.java]

        //Muestra los mensajes recibidos
        viewModel.mensajes.observe(this) { mensajes ->

            (listaMensajes.adapter as MensajesAdapter).actualizarLista(mensajes)

            if (mensajes.isNotEmpty()) {
                listaMensajes.scrollToPosition(mensajes.size - 1)
            }
        }

        //Posibles errores al cargar o enviar mensajes
        viewModel.mensaje.observe(this) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        //Control del indicador de carga
        viewModel.cargando.observe(this) { cargando ->
            cargandoChat = cargando == true
            progreso.visibility = if (cargandoChat) View.VISIBLE else View.GONE
            actualizarBotonEnviar()
        }

        //Control de la preparación de la conversación
        viewModel.conversacionPreparada.observe(this) { preparada ->
            conversacionPreparada = preparada == true
            actualizarBotonEnviar()
        }

        //Control del envío de mensajes
        viewModel.enviando.observe(this) { enviando ->
            enviandoMensaje = enviando == true
            actualizarBotonEnviar()
        }

        //Envía el mensaje escrito
        botonEnviar.setOnClickListener {

            val texto = campoMensaje.text.toString()

            viewModel.enviarMensaje(texto) { enviado ->

                if (enviado) {
                    campoMensaje.text.clear()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.iniciarConversacion(uidActual, uidOtro)
    }

    override fun onStop() {
        viewModel.detenerEscucha()
        super.onStop()
    }

    //Actualiza el estado del botón de envío
    private fun actualizarBotonEnviar() {
        botonEnviar.isEnabled =
            conversacionPreparada && !cargandoChat && !enviandoMensaje
    }
}
