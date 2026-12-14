package com.example.miappLibreria

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class RepositorioAutenticacion {

    //Obtiene las instancias de Firebase Authentication y Firestore
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    //Devuelve el usuario que tiene la sesión iniciada
    fun obtenerUsuarioActual() = auth.currentUser

    //Comprueba las credenciales e inicia sesión
    fun iniciarSesion(
        correo: String,
        contrasena: String,
        alTerminar: (String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->
                alTerminar(
                    if (tarea.isSuccessful) null
                    else obtenerMensajeError(tarea.exception)
                )
            }
    }

    //Registra al usuario y guarda sus datos iniciales en Firestore
    fun registrarUsuario(
        nombre: String,
        correo: String,
        contrasena: String,
        alTerminar: (String?) -> Unit
    ) {
        //Para crear la cuenta con el correo y la contraseña mediante Firebase Authentication:
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->

                if (!tarea.isSuccessful) {
                    alTerminar(
                        obtenerMensajeError(tarea.exception, true)
                    )
                    return@addOnCompleteListener
                }

                val usuario = auth.currentUser

                if (usuario == null) {
                    alTerminar("No se ha podido obtener el usuario registrado")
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
                        alTerminar(null)
                    }
                    .addOnFailureListener {
                        alTerminar(
                            "La cuenta se ha creado, pero no se ha podido guardar el perfil. Comprueba tu conexión"
                        )
                    }
            }
    }

    //Cierra la sesión del usuario actual
    fun cerrarSesion() {
        auth.signOut()
    }

    //Obtiene el nombre del usuario guardado en Firestore
    fun obtenerNombreUsuario(
        uid: String,
        alTerminar: (String?, String?) -> Unit
    ) {
        firestore.collection("usuarios")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->
                alTerminar(documento.getString("nombre"), null)
            }
            .addOnFailureListener {
                alTerminar(null, "No se ha podido cargar tu perfil")
            }
    }




    //Los errores de Firebase se transforman en mensajes que pueda entender el usuario
    //Con obtenerMensajeError hago que los errores de Firebase se transformen
    // en mensajes que pueda entender el usuario igual que he echo en RegistroActivity basicamente
    private fun obtenerMensajeError(error: Exception?, esRegistro: Boolean = false): String {
        return when (error) {

            is FirebaseNetworkException ->
                "No hay conexión a Internet"

            is FirebaseTooManyRequestsException ->
                "Demasiados intentos. Prueba más tarde"

            is FirebaseAuthException -> {
                if (esRegistro) {
                    when (error.errorCode) {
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
                } else {
                    when (error.errorCode) {
                        "ERROR_INVALID_CREDENTIAL",
                        "ERROR_WRONG_PASSWORD",
                        "ERROR_USER_NOT_FOUND",
                        "ERROR_INVALID_LOGIN_CREDENTIALS" ->
                            "El correo o la contraseña son incorrectos"

                        "ERROR_INVALID_EMAIL" ->
                            "El correo electrónico no es válido"

                        "ERROR_USER_DISABLED" ->
                            "Esta cuenta está deshabilitada"

                        "ERROR_TOO_MANY_REQUESTS" ->
                            "Demasiados intentos. Prueba más tarde"

                        "ERROR_NETWORK_REQUEST_FAILED" ->
                            "No hay conexión a Internet"

                        else ->
                            "No se ha podido iniciar sesión. Inténtalo de nuevo"
                    }
                }
            }

            else -> if (esRegistro) {
                "Ha ocurrido un error inesperado al crear la cuenta"
            } else {
                "Ha ocurrido un error inesperado al iniciar sesión"
            }
        }
    }
}
