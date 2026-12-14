package com.example.miappLibreria

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class PerfilActivity : AppCompatActivity() {

    private lateinit var viewModel: PerfilViewModel
    private lateinit var campoNombre: EditText
    private lateinit var campoDescripcion: EditText
    private lateinit var progreso: ProgressBar
    private lateinit var botonGuardar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        //Se obtiene el UID del usuario que ha iniciado sesión
        val uid = intent.getStringExtra("uid")

        if (uid.isNullOrBlank()) {
            Toast.makeText(this, "No se ha encontrado el usuario", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        //Hago que se relacionen los elementos del diseño con sus variables
        campoNombre = findViewById(R.id.etNombrePerfil)
        campoDescripcion = findViewById(R.id.etDescripcionPerfil)
        progreso = findViewById(R.id.progresoPerfil)
        botonGuardar = findViewById(R.id.btnGuardarPerfil)

        //Se obtiene el ViewModel que gestiona los datos del perfil
        viewModel = ViewModelProvider(this)[PerfilViewModel::class.java]

        //Se muestran los datos del perfil cuando llegan de Firestore
        viewModel.perfil.observe(this) { perfil ->
            campoNombre.setText(perfil.nombre)
            campoDescripcion.setText(perfil.descripcion)
        }

        //Se muestran los mensajes del ViewModel
        viewModel.mensaje.observe(this) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        //Por último hago que se muestre la carga mientras se realizan las operaciones
        viewModel.cargando.observe(this) { cargando ->
            progreso.visibility = if (cargando) View.VISIBLE else View.GONE
            botonGuardar.isEnabled = !cargando
        }

        //Se guardan los cambios del perfil
        botonGuardar.setOnClickListener {
            val nombre = campoNombre.text.toString()
            val descripcion = campoDescripcion.text.toString()

            viewModel.guardarPerfil(uid, nombre, descripcion)
        }

        //Para retroceder a la pantalla anterior:
        findViewById<Button>(R.id.btnVolverPerfil).setOnClickListener {
            finish()
        }

        //Y se cargan los datos del usuario actual
        viewModel.cargarPerfil(uid)
    }
}