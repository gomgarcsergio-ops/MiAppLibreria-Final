package com.example.miappLibreria

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider

class LibrosOnlineActivity : AppCompatActivity() {

    private lateinit var recyclerLibrosOnline: RecyclerView
    private lateinit var campoBuscarLibro: EditText
    private lateinit var progresoBusqueda: ProgressBar
    private lateinit var textoEstadoOnline: TextView
    private lateinit var viewModel: LibrosOnlineViewModel
    private var uidUsuario: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_libros_online)

        viewModel = ViewModelProvider(this)[LibrosOnlineViewModel::class.java]

        //uid del usuario con sesión
        uidUsuario = AutenticacionViewModel().obtenerUidActual() ?: ""

        if (uidUsuario.isBlank()) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        recyclerLibrosOnline = findViewById(R.id.recyclerLibrosOnline)
        campoBuscarLibro = findViewById(R.id.campoBuscarLibro)
        progresoBusqueda = findViewById(R.id.progresoBusqueda)
        textoEstadoOnline = findViewById(R.id.textoEstadoOnline)

        recyclerLibrosOnline.layoutManager = LinearLayoutManager(this)

        val botonBuscar = findViewById<Button>(R.id.botonBuscarOnline)
        botonBuscar.setOnClickListener {
            val titulo = campoBuscarLibro.text.toString().trim()

            if (titulo.isNotEmpty()) {
                buscarLibros(titulo)
            } else {
                textoEstadoOnline.text = "Escribe el título de un libro"
            }
        }

        val botonFavoritos = findViewById<Button>(R.id.botonVerFavoritos)
        botonFavoritos.setOnClickListener {
            progresoBusqueda.visibility = View.VISIBLE
            textoEstadoOnline.text = ""

            viewModel.obtenerFavoritos(uidUsuario) {
                progresoBusqueda.visibility = View.GONE
                textoEstadoOnline.text = viewModel.mensaje

                mostrarLibros()
            }
        }

        val botonVolver = findViewById<Button>(R.id.botonVolverOnline)
        botonVolver.setOnClickListener {
            finish()
        }
    }

    private fun buscarLibros(titulo: String) {
        progresoBusqueda.visibility = View.VISIBLE
        textoEstadoOnline.text = ""

        viewModel.buscar(uidUsuario, titulo) {
            progresoBusqueda.visibility = View.GONE
            textoEstadoOnline.text = viewModel.mensaje

            mostrarLibros()
        }
    }

    private fun mostrarLibros() {
        recyclerLibrosOnline.adapter = LibroOnlineAdapter(viewModel.libros) { libro ->
            val intent = Intent(
                this@LibrosOnlineActivity,
                DetalleLibroOnlineActivity::class.java
            )
            intent.putExtra("claveLibro", libro.key)
            intent.putExtra("tituloLibro", libro.title)
            startActivity(intent)
        }
    }
}