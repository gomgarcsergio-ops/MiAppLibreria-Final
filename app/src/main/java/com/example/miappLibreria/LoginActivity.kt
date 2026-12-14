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

class LoginActivity : AppCompatActivity() {

    private lateinit var autenticacionViewModel: AutenticacionViewModel

    private lateinit var campoCorreo: EditText
    private lateinit var campoContrasena: EditText
    private lateinit var botonIniciarSesion: Button
    private lateinit var progreso: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        //La variable auth que he creado aqui se obtiene la instancia de Firebase Authentication
        autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]

        //Creo una condicion por si ya existe un usuario con una sesión iniciada
        if (autenticacionViewModel.haySesionIniciada()) {
            abrirPantallaPrincipal()
            return
        }

        //Relacion de los elementos del XML con sus variables:
        campoCorreo = findViewById(R.id.editTextCorreoLogin)
        campoContrasena = findViewById(R.id.editTextContrasenaLogin)
        botonIniciarSesion = findViewById(R.id.btnIniciarSesion)
        progreso = findViewById(R.id.progresoLogin)

        autenticacionViewModel.cargando.observe(this) { estaCargando ->
            if (estaCargando == true) {
                mostrarCarga()
            } else {
                ocultarCarga()
            }
        }

        autenticacionViewModel.operacionCorrecta.observe(this) { correcto ->
            if (correcto == true) {
                //Si los datos son correctos, accedo a la biblioteca
                abrirPantallaPrincipal()
            }
        }

        autenticacionViewModel.mensaje.observe(this) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            }
        }

        val textoIrRegistro = findViewById<TextView>(R.id.textoIrRegistro)

        //Al pulsar el botón se comprueban los datos e inicio sesión
        botonIniciarSesion.setOnClickListener {
            iniciarSesion()
        }

        //Se abre la pantalla de registro cuando el usuario todavía no tiene cuenta
        textoIrRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }

    //Esta función comprueba el correo y la contraseña antes de enviarlos a Firebase
    private fun iniciarSesion() {

        val correo = campoCorreo.text.toString().trim()
        val contrasena = campoContrasena.text.toString()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(
                this,
                "Introduce el correo y la contraseña",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        //Este if es para comprobar que el correo tenga un formato válido
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(
                this,
                "Introduce un correo electrónico válido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        mostrarCarga()

        //Se envian los datos a Firebase para comprobar las credenciales:
        autenticacionViewModel.iniciarSesion(correo, contrasena)
    }

    private fun mostrarCarga() {
        progreso.visibility = View.VISIBLE
        botonIniciarSesion.isEnabled = false
    }

    //Cuando termina la operación vuelvo a activar el botón
    private fun ocultarCarga() {
        progreso.visibility = View.GONE
        botonIniciarSesion.isEnabled = true
    }

    private fun abrirPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
