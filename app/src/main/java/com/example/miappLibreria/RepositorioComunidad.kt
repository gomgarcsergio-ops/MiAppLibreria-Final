package com.example.miappLibreria

import android.content.Context
import android.net.Uri

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class RepositorioComunidad {

    private val firestore = FirebaseFirestore.getInstance()

    //Obtiene el perfil de un usuario desde Firestore
    fun obtenerPerfil(
        uid: String,
        alTerminar: (PerfilUsuario?, String?) -> Unit
    ) {
        firestore.collection("usuarios")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->

                if (documento.exists()) {
                    val perfil = documento.toObject(PerfilUsuario::class.java)
                    alTerminar(perfil?.copy(uid = uid), null)
                } else {
                    alTerminar(null, "No se ha encontrado el perfil")
                }
            }
            .addOnFailureListener {
                alTerminar(null, "No se ha podido cargar el perfil")
            }
    }

    //Guarda los cambios del perfil sin borrar los demás campos
    fun guardarPerfil(
        uid: String,
        nombre: String,
        descripcion: String,
        alTerminar: (String?) -> Unit
    ) {
        val datos = hashMapOf(
            "nombre" to nombre,
            "descripcion" to descripcion
        )

        firestore.collection("usuarios")
            .document(uid)
            .set(datos, SetOptions.merge())
            .addOnSuccessListener {
                alTerminar(null)
            }
            .addOnFailureListener {
                alTerminar("No se ha podido guardar el perfil")
            }
    }

    //Con fun obtenerUsuarios consigo recoger los perfiles de los demás usuarios de la comunidad
    fun obtenerUsuarios(
        uidActual: String,
        alTerminar: (List<PerfilUsuario>?, String?) -> Unit
    ) {
        firestore.collection("usuarios")
            .get()
            .addOnSuccessListener { resultado ->

                val usuarios = resultado.documents
                    .filter { it.id != uidActual }
                    .map { documento ->
                        PerfilUsuario(
                            uid = documento.id,
                            nombre = documento.getString("nombre") ?: "",
                            descripcion = documento.getString("descripcion") ?: "",
                            fotoUrl = documento.getString("fotoUrl") ?: ""
                        )
                    }

                alTerminar(usuarios, null)
            }
            .addOnFailureListener {
                alTerminar(null, "No se ha podido cargar la lista de usuarios")
            }
    }

    //Crea una publicación en Firestore
    fun crearPublicacion(
        uid: String,
        nombre: String,
        texto: String,
        imagenUrl: String = "",
        libroKey: String = "",
        libroTitulo: String = "",
        alTerminar: (String?) -> Unit
    ) {
        if (texto.isBlank()) {
            alTerminar("La publicación no puede estar vacía")
            return
        }

        val datos = hashMapOf(
            "autorUid" to uid,
            "autorNombre" to nombre,
            "texto" to texto.trim(),
            "imagenUrl" to imagenUrl,
            "libroKey" to libroKey,
            "libroTitulo" to libroTitulo,
            "fecha" to FieldValue.serverTimestamp()
        )

        firestore.collection("posts")
            .add(datos)
            .addOnSuccessListener {
                alTerminar(null)
            }
            .addOnFailureListener {
                alTerminar("No se ha podido crear la publicación")
            }
    }

    //Escucha los cambios del feed en tiempo real
    fun escucharPublicaciones(
        alCambiar: (List<Publicacion>?, String?) -> Unit
    ): ListenerRegistration {

        return firestore.collection("posts")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { resultado, error ->

                if (error != null) {
                    alCambiar(null, "No se han podido cargar las publicaciones")
                    return@addSnapshotListener
                }

                if (resultado != null) {

                    val publicaciones = resultado.documents.map { documento ->
                        Publicacion(
                            id = documento.id,
                            autorUid = documento.getString("autorUid") ?: "",
                            autorNombre = documento.getString("autorNombre") ?: "",
                            texto = documento.getString("texto") ?: "",
                            imagenUrl = documento.getString("imagenUrl") ?: "",
                            libroKey = documento.getString("libroKey") ?: "",
                            libroTitulo = documento.getString("libroTitulo") ?: "",
                            fecha = documento.getTimestamp("fecha")
                        )
                    }

                    alCambiar(publicaciones, null)
                }
            }
    }

    //Borra una publicación solamente si pertenece al usuario actual
    fun borrarPublicacion(
        publicacion: Publicacion,
        uidActual: String,
        alTerminar: (String?) -> Unit
    ) {
        if (publicacion.autorUid != uidActual) {
            alTerminar("No puedes borrar publicaciones de otros usuarios")
            return
        }

        firestore.collection("posts")
            .document(publicacion.id)
            .delete()
            .addOnSuccessListener {
                alTerminar(null)
            }
            .addOnFailureListener {
                alTerminar("No se ha podido borrar la publicación")
            }
    }

    //Obtiene el identificador de una conversación entre dos usuarios
    fun obtenerIdConversacion(uidActual: String, uidOtro: String): String {
        return listOf(uidActual, uidOtro).sorted().joinToString("_")
    }

    //Prepara la conversación antes de cargar los mensajes
    fun prepararConversacion(
        uidActual: String,
        uidOtro: String,
        alTerminar: (String?, String?) -> Unit
    ) {
        if (uidActual.isBlank() || uidOtro.isBlank()) {
            alTerminar(null, "No se han encontrado los usuarios")
            return
        }

        if (uidActual == uidOtro) {
            alTerminar(null, "No puedes iniciar una conversación contigo mismo")
            return
        }

        val convId = obtenerIdConversacion(uidActual, uidOtro)

        val referencia = firestore.collection("conversaciones")
            .document(convId)

        val participantes = listOf(uidActual, uidOtro).sorted()

        val datosConversacion = hashMapOf(
            "participantes" to participantes
        )

        referencia.set(datosConversacion, SetOptions.merge())
            .addOnSuccessListener {
                alTerminar(convId, null)
            }
            .addOnFailureListener { error ->
                alTerminar(
                    null,
                    "No se ha podido preparar la conversación: ${error.localizedMessage}"
                )
            }
    }

    //Envía un mensaje a otro usuario
    fun enviarMensaje(
        uidActual: String,
        uidOtro: String,
        texto: String,
        alTerminar: (String?) -> Unit
    ) {
        if (texto.isBlank()) {
            alTerminar("El mensaje no puede estar vacío")
            return
        }

        if (uidActual == uidOtro) {
            alTerminar("No puedes enviarte mensajes a ti mismo")
            return
        }

        val convId = obtenerIdConversacion(uidActual, uidOtro)

        val referencia = firestore.collection("conversaciones")
            .document(convId)

        guardarMensaje(referencia, uidActual, texto, alTerminar)
    }

    //Guarda el mensaje y actualiza la conversación
    private fun guardarMensaje(
        referencia: com.google.firebase.firestore.DocumentReference,
        uidActual: String,
        texto: String,
        alTerminar: (String?) -> Unit
    ) {
        val datosMensaje = hashMapOf(
            "autorUid" to uidActual,
            "texto" to texto.trim(),
            "fecha" to FieldValue.serverTimestamp()
        )

        referencia.collection("mensajes")
            .add(datosMensaje)
            .addOnSuccessListener {

                referencia.update(
                    "ultimoMensaje", texto.trim(),
                    "fechaUltimo", FieldValue.serverTimestamp()
                )
                    .addOnSuccessListener {
                        alTerminar(null)
                    }
                    .addOnFailureListener { error ->
                        alTerminar(
                            "El mensaje se guardó, pero no se pudo actualizar la conversación: ${error.localizedMessage}"
                        )
                    }
            }
            .addOnFailureListener { error ->
                alTerminar(
                    "No se ha podido enviar el mensaje: ${error.localizedMessage}"
                )
            }
    }

    //Escucha los mensajes de una conversación en tiempo real
    fun escucharMensajes(
        convId: String,
        alCambiar: (List<Mensaje>?, String?) -> Unit
    ): ListenerRegistration {

        return firestore.collection("conversaciones")
            .document(convId)
            .collection("mensajes")
            .orderBy("fecha", Query.Direction.ASCENDING)
            .addSnapshotListener { resultado, error ->

                if (error != null) {
                    alCambiar(null, "No se han podido cargar los mensajes")
                    return@addSnapshotListener
                }

                if (resultado != null) {

                    val mensajes = resultado.documents.map { documento ->
                        Mensaje(
                            id = documento.id,
                            autorUid = documento.getString("autorUid") ?: "",
                            texto = documento.getString("texto") ?: "",
                            fecha = documento.getTimestamp("fecha")
                        )
                    }

                    alCambiar(mensajes, null)
                }
            }
    }

    //Sube una imagen a Cloudinary a través del servicio de subida
    fun subirImagen(
        context: Context,
        uri: Uri,
        alTerminar: (String?, String?) -> Unit
    ) {
        CloudinaryUploader.subirImagen(context.applicationContext, uri, alTerminar)
    }
}
