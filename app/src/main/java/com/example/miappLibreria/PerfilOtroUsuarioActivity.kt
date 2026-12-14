package com.example.miappLibreria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide

class PerfilOtroUsuarioActivity : AppCompatActivity() {

    private lateinit var viewModel: PerfilViewModel
    private lateinit var autenticacionViewModel: AutenticacionViewModel
    private lateinit var nombre: TextView
    private lateinit var descripcion: TextView
    private lateinit var foto: ImageView
    private lateinit var progreso: ProgressBar
    private lateinit var botonEnviarMensaje: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_otro)

        //UID del usuario seleccionado
        val uid = intent.getStringExtra("uid")

        if (uid.isNullOrBlank()) {
            Toast.makeText(this, "No se ha encontrado el usuario", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        //Elementos del diseño con sus variables
        nombre = findViewById(R.id.tvNombrePerfilOtro)
        descripcion = findViewById(R.id.tvDescripcionPerfilOtro)
        foto = findViewById(R.id.ivFotoPerfilOtro)
        progreso = findViewById(R.id.progresoPerfilOtro)
        botonEnviarMensaje = findViewById(R.id.btnEnviarMensajePerfilOtro)

        botonEnviarMensaje.isEnabled = false

        //ViewModel que carga los datos del perfil
        viewModel = ViewModelProvider(this)[PerfilViewModel::class.java]
        autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]

        //Datos del perfil cuando llegan de Firestore
        viewModel.perfil.observe(this) { perfil ->
            nombre.text = perfil.nombre
            descripcion.text = perfil.descripcion
            botonEnviarMensaje.isEnabled = true

            if (perfil.fotoUrl.isNotBlank()) {
                foto.visibility = View.VISIBLE

                Glide.with(this)
                    .load(perfil.fotoUrl)
                    .into(foto)
            } else {
                foto.visibility = View.GONE
            }
        }

        //Posibles errores al cargar el perfil
        viewModel.mensaje.observe(this) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        //Controlador del indicador de carga
        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        //Abre el chat con el usuario seleccionado
        botonEnviarMensaje.setOnClickListener {

            val usuarioActual = autenticacionViewModel.obtenerUidActual()

            if (usuarioActual == null) {
                Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intentChat = Intent(this, ChatActivity::class.java)
            intentChat.putExtra("uidOtro", uid)
            intentChat.putExtra("nombreOtro", nombre.text.toString())

            startActivity(intentChat)
        }

        //Regreso a la lista de usuarios
        findViewById<Button>(R.id.btnVolverPerfilOtro).setOnClickListener {
            finish()
        }

        //Carga del perfil seleccionado
        viewModel.cargarPerfil(uid)
    }
}
