package com.example.miappLibreria

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class UsuariosActivity : AppCompatActivity() {

    private lateinit var viewModel: UsuariosViewModel
    private lateinit var adaptador: UsuariosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_usuarios)

        //Para comprobar qué usuario ha iniciado sesión:
        val autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]
        val uidUsuario = autenticacionViewModel.obtenerUidActual()

        if (uidUsuario == null) {
            Toast.makeText(this, "Inicia sesión para ver los usuarios", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        //Se realcionan los elementos del diseño con sus variables
        val listaUsuarios = findViewById<RecyclerView>(R.id.rvUsuarios)
        val progreso = findViewById<ProgressBar>(R.id.progresoUsuarios)
        val mensaje = findViewById<TextView>(R.id.tvMensajeUsuarios)

        // Configuro la lista de usuarios
        adaptador = UsuariosAdapter(emptyList()) { perfil ->
            val intent = Intent(this, PerfilOtroUsuarioActivity::class.java)
            intent.putExtra("uid", perfil.uid)
            startActivity(intent)
        }

        listaUsuarios.layoutManager = LinearLayoutManager(this)
        listaUsuarios.adapter = adaptador

        //Con el siguiente viewModel hago que se obtenga el ViewModel que gestiona los usuarios
        viewModel = ViewModelProvider(this)[UsuariosViewModel::class.java]

        //Actualizo la lista cuando llegan los usuarios
        viewModel.usuarios.observe(this) { usuarios ->
            adaptador.actualizarUsuarios(usuarios)
        }

        //Se muestran los mensajes y posibles errores
        viewModel.mensaje.observe(this) { texto ->
            if (texto.isNullOrBlank()) {
                mensaje.visibility = View.GONE
            } else {
                mensaje.text = texto
                mensaje.visibility = View.VISIBLE
            }
        }

        //Control del indicador de carga
        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        //Se regresa a la pantalla anterior
        findViewById<Button>(R.id.btnVolverUsuarios).setOnClickListener {
            finish()
        }

        //Para acabar se cargan los usuarios de la comunidad
        viewModel.cargarUsuarios(uidUsuario)
    }
}
