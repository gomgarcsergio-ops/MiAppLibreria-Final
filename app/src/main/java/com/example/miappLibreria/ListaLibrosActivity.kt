package com.example.miappLibreria

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.Toast
import android.content.Intent

class ListaLibrosActivity : AppCompatActivity() {

    private lateinit var librosViewModel: LibrosOnlineViewModel
    private lateinit var recyclerLibros: RecyclerView
    private var uidUsuario: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_libros)

        librosViewModel = ViewModelProvider(this)[LibrosOnlineViewModel::class.java]

        //uid del usuario con sesión para filtrar sus libros
        uidUsuario = AutenticacionViewModel().obtenerUidActual() ?: ""

        if (uidUsuario.isBlank()) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        recyclerLibros = findViewById(R.id.recyclerLibros)

        // RecyclerView para que los libros se muestren en una lista vertical.
        recyclerLibros.layoutManager = LinearLayoutManager(this)

        val botonVolver = findViewById<Button>(R.id.botonVolver)

        botonVolver.setOnClickListener {
            finish()
        }

        val botonLibrosOnline = findViewById<Button>(R.id.botonLibrosOnline)
        botonLibrosOnline.setOnClickListener {
            val intent = Intent(this, LibrosOnlineActivity::class.java)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    override fun onResume() {
        super.onResume()

        actualizarLista()
    }

    //Esta nueva funcion sirve para consultar libros guardados y actualizar la lista
    private fun actualizarLista() {
        librosViewModel.obtenerLibrosLocales(uidUsuario) { librosActualizados ->

            recyclerLibros.adapter = LibroAdapter(librosActualizados) { libroSeleccionado ->

                librosViewModel.borrarLibro(libroSeleccionado) { eliminado ->

                    if (eliminado) {
                        //Se actualiza la lista para ver los libros que quedan:
                        actualizarLista()

                        // Se muestra un mensaje para confirmar que se ha eliminado el libro
                        Toast.makeText(
                            this@ListaLibrosActivity,
                            "Libro eliminado",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@ListaLibrosActivity,
                            "No se ha podido eliminar el libro",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
}