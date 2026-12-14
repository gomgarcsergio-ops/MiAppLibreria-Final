package com.example.miappLibreria

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.net.Uri
import android.view.View
import android.widget.ImageView
import java.io.File

class DetalleLibroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_libro)

        // Se guardan los datos que llegan desde la lista
        val titulo = intent.getStringExtra("titulo")
        val autor = intent.getStringExtra("autor")
        val genero = intent.getStringExtra("genero")
        val descripcion = intent.getStringExtra("descripcion")

        // Aquí se buscan los textos del diseño:
        val textoTitulo = findViewById<TextView>(R.id.textoDetalleTitulo)
        val textoAutor = findViewById<TextView>(R.id.textoDetalleAutor)
        val textoGenero = findViewById<TextView>(R.id.textoDetalleGenero)
        val textoDescripcion = findViewById<TextView>(R.id.textoDetalleDescripcion)

        // Las siguientes lineas muestran los datos recibidos
        textoTitulo.text = titulo ?: "Sin título"
        textoAutor.text = "Autor: ${autor ?: "Desconocido"}"
        textoGenero.text = "Género: ${genero ?: "Sin género"}"
        textoDescripcion.text = "Descripción: ${descripcion ?: "Sin descripción"}"

        val latitud = intent.getDoubleExtra("latitud", Double.NaN)
        val longitud = intent.getDoubleExtra("longitud", Double.NaN)
        val fotoPath = intent.getStringExtra("fotoPath")

        val imagenDetalleFoto = findViewById<ImageView>(R.id.imagenDetalleFoto)
        val textoDetalleUbicacion = findViewById<TextView>(R.id.textoDetalleUbicacion)

        //Con las siguientes condiciones se muestra la foto si existe:
        if (!fotoPath.isNullOrEmpty() && File(fotoPath).exists()) {
            imagenDetalleFoto.setImageURI(Uri.fromFile(File(fotoPath)))
            imagenDetalleFoto.visibility = View.VISIBLE
        } else {
            imagenDetalleFoto.visibility = View.GONE
        }

        //Muestra las coordenadas si se han guardado
        if (!latitud.isNaN() && !longitud.isNaN()) {
            textoDetalleUbicacion.text = "Latitud: $latitud\nLongitud: $longitud"
        } else {
            textoDetalleUbicacion.text = "Ubicación no disponible"
        }

        val botonVolver = findViewById<Button>(R.id.botonVolverDetalle)

        botonVolver.setOnClickListener {
            finish()
        }
    }
}