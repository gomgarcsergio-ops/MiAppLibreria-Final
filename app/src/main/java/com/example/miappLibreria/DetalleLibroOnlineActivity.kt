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

class DetalleLibroOnlineActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_libro_online)

        val textoTitulo = findViewById<TextView>(R.id.textoTituloDetalle)
        val imagenPortada = findViewById<ImageView>(R.id.imagenPortadaDetalle)
        val progreso = findViewById<ProgressBar>(R.id.progresoDetalle)
        val textoDescripcion = findViewById<TextView>(R.id.textoDescripcionDetalle)
        val botonVolver = findViewById<Button>(R.id.botonVolverDetalle)
        val botonFavorito = findViewById<Button>(R.id.botonFavoritoDetalle)
        val botonCompartir = findViewById<Button>(R.id.botonCompartirDetalle)

        //Aquí creo el ViewModel para que se pueda acceder a los datos guardados a través del repositorio
        val viewModel = ViewModelProvider(this)[LibrosOnlineViewModel::class.java]

        //uid del usuario con sesión
        val uidUsuario = AutenticacionViewModel().obtenerUidActual()

        if (uidUsuario.isNullOrBlank()) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val claveLibro = intent.getStringExtra("claveLibro")
        val tituloLibro = intent.getStringExtra("tituloLibro")

        textoTitulo.text = tituloLibro ?: "Detalle del libro"

        botonVolver.setOnClickListener {
            finish()
        }

        if (claveLibro == null) {
            textoDescripcion.text = "No se ha podido identificar el libro"
            botonFavorito.isEnabled = false
            botonCompartir.isEnabled = false
            return
        }

        //Abre la pantalla de creación de publicaciones con los datos del libro
        botonCompartir.setOnClickListener {
            val intentPublicacion = Intent(
                this,
                CrearPublicacionActivity::class.java
            )

            intentPublicacion.putExtra("libroKey", claveLibro)
            intentPublicacion.putExtra(
                "libroTitulo",
                tituloLibro ?: "Título desconocido"
            )

            startActivity(intentPublicacion)
        }

        //Se consulta el estado del favorito para mostrar el texto correcto en el botón
        viewModel.obtenerLibroGuardado(uidUsuario, claveLibro) { libroGuardado ->
            botonFavorito.text = if (libroGuardado?.favorito == true) {
                "Quitar de favoritos"
            } else {
                "Añadir a favoritos"
            }
        }

        //Aquí permito guardar un favorito aunque todavía no existan sus datos en Room
        botonFavorito.setOnClickListener {
            viewModel.obtenerLibroGuardado(uidUsuario, claveLibro) { libroActual ->

                val libro = libroActual ?: LibroOnlineGuardado(
                    userId = uidUsuario,
                    key = claveLibro,
                    titulo = tituloLibro ?: "Título desconocido",
                    autores = "Autor desconocido",
                    fechaPublicacion = null
                )

                val nuevoEstado = !libro.favorito

                viewModel.guardarDetalle(
                    libro.copy(userId = uidUsuario, favorito = nuevoEstado)
                )

                botonFavorito.text = if (nuevoEstado) {
                    "Quitar de favoritos"
                } else {
                    "Añadir a favoritos"
                }
            }
        }

        val idLibro = claveLibro.substringAfterLast("/")

        progreso.visibility = View.VISIBLE

        viewModel.obtenerDetalle(idLibro) { detalle ->
            if (detalle != null) {

                val descripcionRecibida = when {
                    detalle.description == null -> null
                    detalle.description.isJsonPrimitive ->
                        detalle.description.asString
                    detalle.description.isJsonObject ->
                        detalle.description.asJsonObject.get("value")?.asString
                    else -> null
                }

                val portadaRecibida = detalle.covers?.firstOrNull()

                //Conservo los datos anteriores si la API no devuelve alguno

                viewModel.obtenerLibroGuardado(uidUsuario, claveLibro) { libroGuardado ->

                    val libroParaGuardar = if (libroGuardado != null) {
                        libroGuardado.copy(
                            userId = uidUsuario,
                            descripcion = descripcionRecibida
                                ?: libroGuardado.descripcion,
                            portadaId = portadaRecibida
                                ?: libroGuardado.portadaId
                        )
                    } else {
                        LibroOnlineGuardado(
                            userId = uidUsuario,
                            key = claveLibro,
                            titulo = tituloLibro ?: "Título desconocido",
                            autores = "Autor desconocido",
                            fechaPublicacion = null,
                            descripcion = descripcionRecibida,
                            portadaId = portadaRecibida
                        )
                    }

                    viewModel.guardarDetalle(libroParaGuardar)

                    //Actualizo el botón con el estado del favorito guardado

                    botonFavorito.text = if (libroParaGuardar.favorito) {
                        "Quitar de favoritos"
                    } else {
                        "Añadir a favoritos"
                    }

                    val texto = descripcionRecibida
                        ?: "No hay descripción disponible."

                    val temas = detalle.subjects?.take(10)?.joinToString(", ")

                    textoDescripcion.text = if (temas.isNullOrEmpty()) {
                        texto
                    } else {
                        "$texto\n\nTemas: $temas"
                    }

                    val idPortada = libroParaGuardar.portadaId

                    if (idPortada != null) {
                        val urlPortada =
                            "https://covers.openlibrary.org/b/id/$idPortada-L.jpg"

                        com.bumptech.glide.Glide.with(this@DetalleLibroOnlineActivity)
                            .load(urlPortada)
                            .into(imagenPortada)
                    }
                }
            } else {
                //Si falla Internet, intento mostrar los datos que ya estaban guardados en Room

                viewModel.obtenerLibroGuardado(uidUsuario, claveLibro) { libroGuardado ->

                    if (libroGuardado != null) {
                        textoDescripcion.text = libroGuardado.descripcion
                            ?: "No hay descripción guardada para este libro"

                        botonFavorito.text = if (libroGuardado.favorito) {
                            "Quitar de favoritos"
                        } else {
                            "Añadir a favoritos"
                        }

                        val idPortada = libroGuardado.portadaId

                        if (idPortada != null) {
                            val urlPortada =
                                "https://covers.openlibrary.org/b/id/$idPortada-L.jpg"

                            com.bumptech.glide.Glide.with(this@DetalleLibroOnlineActivity)
                                .load(urlPortada)
                                .into(imagenPortada)
                        }
                    } else {
                        textoDescripcion.text =
                            "No hay detalles guardados para este libro. Conéctate a Internet para consultarlos"
                    }
                }
            }

            progreso.visibility = View.GONE
        }
    }
}