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
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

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
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        //Relaciono los elementos del XML con sus variables
        campoNombre = findViewById(R.id.editTextNombreRegistro)
        campoCorreo = findViewById(R.id.editTextCorreoRegistro)
        campoContrasena = findViewById(R.id.editTextContrasenaRegistro)
        campoRepetirContrasena = findViewById(R.id.editTextRepetirContrasena)
        botonCrearCuenta = findViewById(R.id.btnCrearCuenta)
        progreso = findViewById(R.id.progresoRegistro)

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

        mostrarCarga()

        //Para crear la cuenta con el correo y la contraseña mediante Firebase Authentication:
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { tarea ->

                if (tarea.isSuccessful) {

                    val usuario = auth.currentUser

                    if (usuario == null) {
                        ocultarCarga()
                        Toast.makeText(
                            this,
                            "No se ha podido obtener el usuario registrado",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@addOnCompleteListener
                    }

                    //Se preparan los datos del perfil que se guardarán en Firestore
                    val perfil = hashMapOf(
                        "nombre" to nombre,
                        "descripcion" to "",
                        "fotoUrl" to "",
                        "fechaRegistro" to FieldValue.serverTimestamp()
                    )

                    //filestore.collection se encarga de guardar
                    // el perfil utilizando el UID como nombre del documento
                    firestore.collection("usuarios")
                        .document(usuario.uid)
                        .set(perfil)
                        .addOnSuccessListener {

                            ocultarCarga()

                            Toast.makeText(
                                this,
                                "Cuenta creada correctamente",
                                Toast.LENGTH_SHORT
                            ).show()

                            //Después del registro abro la biblioteca y elimino las pantallas anteriores
                            abrirPantallaPrincipal()
                        }
                        .addOnFailureListener {
                            ocultarCarga()

                            Toast.makeText(
                                this,
                                "La cuenta se ha creado, pero no se ha podido guardar el perfil. Comprueba tu conexión",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                } else {
                    ocultarCarga()

                    val mensaje = obtenerMensajeError(tarea.exception)

                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                }
            }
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

    //Los errores de Firebase se transforman en mensajes que pueda entender el usuario
    private fun obtenerMensajeError(error: Exception?): String {
        return when (error) {

            is FirebaseNetworkException ->
                "No hay conexión a Internet"

            is FirebaseTooManyRequestsException ->
                "Demasiados intentos. Prueba más tarde"

            is FirebaseAuthException -> when (error.errorCode) {

                "ERROR_EMAIL_ALREADY_IN_USE" ->
                    "Este correo electrónico ya tiene una cuenta"

                "ERROR_INVALID_EMAIL" ->
                    "El correo electrónico no es válido"

                "ERROR_WEAK_PASSWORD" ->
                    "La contraseña debe tener al menos 6 caracteres"

                "ERROR_NETWORK_REQUEST_FAILED" ->
                    "No hay conexión a Internet"

                "ERROR_TOO_MANY_REQUESTS" ->
                    "Demasiados intentos. Prueba más tarde"

                else ->
                    "No se ha podido crear la cuenta. Inténtalo de nuevo"
            }

            else ->
                "Ha ocurrido un error inesperado al crear la cuenta"
        }
    }

    //Y por último se abre MainActivity y se elimina el historial de pantallas anteriores:
    private fun abrirPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}