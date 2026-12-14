package com.example.miappLibreria

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class RegistroActivity : AppCompatActivity() {

    private lateinit var autenticacionViewModel: AutenticacionViewModel

    private lateinit var campoNombre: EditText
    private lateinit var campoCorreo: EditText
    private lateinit var campoContrasena: EditText
    private lateinit var campoRepetirContrasena: EditText
    private lateinit var botonCrearCuenta: Button
    private lateinit var progreso: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        //Con las siguientes funciones consigo que se puedan
        // obtener las instancias de los servicios de Firebase
        autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]

        //Relaciono los elementos del XML con sus variables
        campoNombre = findViewById(R.id.editTextNombreRegistro)
        campoCorreo = findViewById(R.id.editTextCorreoRegistro)
        campoContrasena = findViewById(R.id.editTextContrasenaRegistro)
        campoRepetirContrasena = findViewById(R.id.editTextRepetirContrasena)
        botonCrearCuenta = findViewById(R.id.btnCrearCuenta)
        progreso = findViewById(R.id.progresoRegistro)

        autenticacionViewModel.cargando.observe(this) { estaCargando ->
            if (estaCargando == true) {
                mostrarCarga()
            } else {
                ocultarCarga()
            }
        }

        autenticacionViewModel.operacionCorrecta.observe(this) { correcto ->
            if (correcto == true) {
                Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show()
                //Después del registro abro la biblioteca y elimino las pantallas anteriores
                abrirPantallaPrincipal()
            }
        }

        autenticacionViewModel.mensaje.observe(this) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            }
        }

        val textoVolverLogin = findViewById<TextView>(R.id.textoVolverLogin)

        //Al pulsar el botón comienza el proceso de registro
        botonCrearCuenta.setOnClickListener {
            registrarUsuario()
        }

        //Vuelve a la pantalla de Login
        textoVolverLogin.setOnClickListener {
            finish()
        }
    }

    //Esta función comprueba los datos antes de enviarlos a Firebase
    private fun registrarUsuario() {

        val nombre = campoNombre.text.toString().trim()
        val correo = campoCorreo.text.toString().trim()
        val contrasena = campoContrasena.text.toString()
        val repetirContrasena = campoRepetirContrasena.text.toString()

        if (nombre.isEmpty() || correo.isEmpty() ||
            contrasena.isEmpty() || repetirContrasena.isEmpty()
        ) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        //Se comprueba que el correo tenga un formato válido:
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Introduce un correo electrónico válido", Toast.LENGTH_SHORT).show()
            return
        }

        //Firebase necesita una contraseña de al menos seis caracteres
        if (contrasena.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (contrasena != repetirContrasena) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        autenticacionViewModel.registrarUsuario(nombre, correo, contrasena)
    }

    //Hago que se muestren el indicador de carga y desactivo el botón para evitar pulsaciones repetidas
    private fun mostrarCarga() {
        progreso.visibility = View.VISIBLE
        botonCrearCuenta.isEnabled = false
    }

    //Cuando termina la operación se vuelve a activar el botón
    private fun ocultarCarga() {
        progreso.visibility = View.GONE
        botonCrearCuenta.isEnabled = true
    }


    //Y por último se abre MainActivity y se elimina el historial de pantallas anteriores:
    private fun abrirPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
