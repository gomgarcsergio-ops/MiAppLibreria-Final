package com.example.miappLibreria

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide

class CrearPublicacionActivity : AppCompatActivity() {

    private lateinit var viewModel: PublicacionesViewModel
    private lateinit var campoTexto: EditText
    private lateinit var botonPublicar: Button
    private lateinit var botonSeleccionarImagen: Button
    private lateinit var progreso: ProgressBar
    private lateinit var imagenPrevia: ImageView

    private var imagenSeleccionada: Uri? = null
    private var libroKey: String = ""
    private var libroTitulo: String = ""

    //Permite seleccionar una imagen de la galería
    private val selectorImagen = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {
            imagenSeleccionada = uri

            imagenPrevia.visibility = View.VISIBLE

            Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(imagenPrevia)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_publicacion)

        val autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]
        val uidUsuario = autenticacionViewModel.obtenerUidActual()

        if (uidUsuario == null) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        //Relación de los elementos del diseño con sus variables
        campoTexto = findViewById(R.id.etTextoPublicacion)
        botonPublicar = findViewById(R.id.btnPublicar)
        botonSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen)
        progreso = findViewById(R.id.progresoCrearPublicacion)
        imagenPrevia = findViewById(R.id.ivVistaPreviaPublicacion)

        //Recoge los datos del libro seleccionado en OpenLibrary
        libroKey = intent.getStringExtra("libroKey") ?: ""
        libroTitulo = intent.getStringExtra("libroTitulo") ?: ""

        val textoLibro = findViewById<TextView>(R.id.tvLibroCompartido)

        if (libroKey.isNotBlank() && libroTitulo.isNotBlank()) {
            textoLibro.text = "Libro seleccionado: $libroTitulo"
            textoLibro.visibility = View.VISIBLE
        } else {
            textoLibro.visibility = View.GONE
        }

        viewModel = ViewModelProvider(this)[PublicacionesViewModel::class.java]

        viewModel.mensaje.observe(this) { mensaje ->

            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()

                if (mensaje == "Publicación creada correctamente") {
                    setResult(RESULT_OK)
                    finish()
                }
            }
        }

        //Control del indicador de carga
        viewModel.cargando.observe(this) { cargando ->

            val cargandoAhora = cargando == true

            progreso.visibility =
                if (cargandoAhora) View.VISIBLE else View.GONE

            botonPublicar.isEnabled = !cargandoAhora
            botonSeleccionarImagen.isEnabled = !cargandoAhora
        }

        //botonSeleccionarImagen abre la galería para seleccionar una imagen
        botonSeleccionarImagen.setOnClickListener {
            selectorImagen.launch("image/*")
        }

        //Comprueba los datos y crea la publicación
        botonPublicar.setOnClickListener {

            val texto = campoTexto.text.toString()

            if (texto.isBlank()) {
                Toast.makeText(
                    this,
                    "La publicación no puede estar vacía",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val uri = imagenSeleccionada

            if (uri == null) {

                //Publicación sin imagen
                viewModel.crearPublicacionConImagen(
                    uidUsuario,
                    texto,
                    "",
                    libroKey,
                    libroTitulo
                )

            } else {

                //Sube primero la imagen a Cloudinary
                progreso.visibility = View.VISIBLE
                botonPublicar.isEnabled = false
                botonSeleccionarImagen.isEnabled = false

                viewModel.subirImagen(this, uri) { url, error ->

                    runOnUiThread {

                        if (isFinishing || isDestroyed) return@runOnUiThread

                        if (url != null) {

                            //Guarda la URL junto al texto de la publicación
                            viewModel.crearPublicacionConImagen(
                                uidUsuario,
                                texto,
                                url,
                                libroKey,
                                libroTitulo
                            )

                        } else {

                            progreso.visibility = View.GONE
                            botonPublicar.isEnabled = true
                            botonSeleccionarImagen.isEnabled = true

                            Toast.makeText(
                                this,
                                error ?: "No se ha podido subir la imagen",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        //Cancelación de la publicación y vuelta al feed
        findViewById<Button>(R.id.btnCancelarPublicacion).setOnClickListener {
            finish()
        }
    }
}
