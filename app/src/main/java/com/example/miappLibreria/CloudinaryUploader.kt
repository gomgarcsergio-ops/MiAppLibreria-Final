package com.example.miappLibreria

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object CloudinaryUploader {

    private const val CLOUD_NAME = "qy7w8tzv"
    private const val UPLOAD_PRESET = "miapp_unsigned"

    // Sube la imagen a Cloudinary y devuelve su URL segura
    fun subirImagen(
        context: Context,
        uri: Uri,
        alTerminar: (String?, String?) -> Unit
    ) {
        val contexto = context.applicationContext

        Thread {
            var conexion: HttpURLConnection? = null

            try {
                val resolver = contexto.contentResolver
                val tipoMime = resolver.getType(uri) ?: "image/jpeg"
                val extension = tipoMime.substringAfter("/")
                val boundary = "----MiAppLibreria${UUID.randomUUID()}"

                val nuevaConexion = URL(
                    "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
                ).openConnection() as HttpURLConnection

                conexion = nuevaConexion

                nuevaConexion.requestMethod = "POST"
                nuevaConexion.doInput = true
                nuevaConexion.doOutput = true
                nuevaConexion.useCaches = false
                nuevaConexion.connectTimeout = 15000
                nuevaConexion.readTimeout = 30000

                nuevaConexion.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )

                nuevaConexion.setRequestProperty("Accept", "application/json")

                nuevaConexion.outputStream.use { salida ->

                    // Envía el nombre del preset unsigned
                    salida.write("--$boundary\r\n".toByteArray(Charsets.UTF_8))
                    salida.write(
                        "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                            .toByteArray(Charsets.UTF_8)
                    )
                    salida.write("$UPLOAD_PRESET\r\n".toByteArray(Charsets.UTF_8))

                    // Envía el archivo de imagen
                    salida.write("--$boundary\r\n".toByteArray(Charsets.UTF_8))
                    salida.write(
                        "Content-Disposition: form-data; name=\"file\"; filename=\"imagen.$extension\"\r\n"
                            .toByteArray(Charsets.UTF_8)
                    )
                    salida.write("Content-Type: $tipoMime\r\n\r\n".toByteArray(Charsets.UTF_8))

                    val entrada = resolver.openInputStream(uri)
                        ?: throw Exception("No se ha podido leer la imagen")

                    entrada.use {
                        it.copyTo(salida)
                    }

                    salida.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
                    salida.flush()
                }

                val codigo = nuevaConexion.responseCode

                val respuesta = if (codigo in 200..299) {
                    nuevaConexion.inputStream
                } else {
                    nuevaConexion.errorStream
                }?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: ""

                if (codigo in 200..299) {

                    val urlImagen = JSONObject(respuesta)
                        .optString("secure_url")

                    if (urlImagen.isNotBlank()) {
                        alTerminar(urlImagen, null)
                    } else {
                        alTerminar(null, "Cloudinary no ha devuelto la URL de la imagen")
                    }

                } else {

                    val errorJson = try {
                        JSONObject(respuesta)
                            .getJSONObject("error")
                            .optString("message")
                    } catch (e: Exception) {
                        ""
                    }

                    val errorCabecera = nuevaConexion.getHeaderField("X-Cld-Error")

                    val detalle = errorCabecera
                        ?.takeIf { it.isNotBlank() }
                        ?: errorJson.takeIf { it.isNotBlank() }
                        ?: "Error HTTP $codigo"

                    alTerminar(null, "No se ha podido subir la imagen: $detalle")
                }

            } catch (e: Exception) {
                alTerminar(
                    null,
                    "No se ha podido subir la imagen: ${e.message ?: "Error desconocido"}"
                )
            } finally {
                conexion?.disconnect()
            }

        }.start()
    }
}