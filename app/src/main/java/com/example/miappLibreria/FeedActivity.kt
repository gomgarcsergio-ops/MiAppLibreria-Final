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

class FeedActivity : AppCompatActivity() {

    private lateinit var viewModel: PublicacionesViewModel
    private lateinit var adaptador: PublicacionesAdapter
    private lateinit var progreso: ProgressBar
    private lateinit var mensaje: TextView
    private lateinit var usuarioUid: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        val autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]
        val uidUsuario = autenticacionViewModel.obtenerUidActual()

        if (uidUsuario == null) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        usuarioUid = uidUsuario

        val listaPublicaciones = findViewById<RecyclerView>(R.id.rvPublicaciones)
        progreso = findViewById(R.id.progresoFeed)
        mensaje = findViewById(R.id.tvMensajeFeed)

        adaptador = PublicacionesAdapter(emptyList(), usuarioUid) { publicacion ->
            viewModel.borrarPublicacion(publicacion, usuarioUid)
        }

        listaPublicaciones.layoutManager = LinearLayoutManager(this)
        listaPublicaciones.adapter = adaptador

        viewModel = ViewModelProvider(this)[PublicacionesViewModel::class.java]

        viewModel.publicaciones.observe(this) { publicaciones ->
            adaptador.actualizarPublicaciones(publicaciones)

            if (publicaciones.isEmpty()) {
                mensaje.text = "Todavía no hay publicaciones"
                mensaje.visibility = View.VISIBLE
            } else {
                mensaje.visibility = View.GONE
            }
        }

        viewModel.mensaje.observe(this) { texto ->
            if (texto.isNullOrBlank()) {
                mensaje.visibility = View.GONE
            } else {
                mensaje.text = texto
                mensaje.visibility = View.VISIBLE
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        findViewById<Button>(R.id.btnCrearPublicacion).setOnClickListener {
            startActivity(
                Intent(this, CrearPublicacionActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btnVolverFeed).setOnClickListener {
            finish()
        }
    }

    //Activa la escucha mientras el feed está visible
    override fun onStart() {
        super.onStart()

        if (::viewModel.isInitialized) {
            viewModel.escucharPublicaciones()
        }
    }

    // Detiene la escucha cuando el feed deja de estar visible
    override fun onStop() {
        if (::viewModel.isInitialized) {
            viewModel.detenerEscucha()
        }

        super.onStop()
    }
}
