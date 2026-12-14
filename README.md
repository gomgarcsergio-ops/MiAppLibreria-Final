# MiAppLibreria

MiAppLibreria es una aplicación Android relacionada con los libros. La idea es poder guardar libros propios, consultar libros de Internet y compartir lecturas con otras personas desde una pequeña comunidad.

En esta versión he mantenido las funciones que ya tenía y he añadido perfiles, publicaciones y un chat entre usuarios.

## Qué se puede hacer con la aplicación

- Registrar una cuenta e iniciar sesión.
- Guardar y consultar libros personales.
- Añadir fotografías a los fichas de libros y guardar su ubicación.
- Buscar libros en Open Library y consultar sus datos.
- Guardar libros online como favoritos.
- Consultar los datos que ya se habían guardado cuando no hay conexión.
- Crear publicaciones de texto y añadir una imagen.
- Compartir una obra de Open Library en una publicación.
- Consultar las publicaciones de otros usuarios en un feed que se actualiza automáticamente.
- Ver los perfiles de otros usuarios y enviarles mensajes privados.
- Mantener el historial de los mensajes al salir del chat y volver a entrar.

## Pantallas principales

- **Login y registro:** acceso a la aplicación y creación de una cuenta.
- **Pantalla principal:** acceso a las funciones de la biblioteca.
- **Lista y detalle de libros:** consultar los libros guardados en el dispositivo.
- **Libros online y detalle:** buscar obras en Open Library y consultar más información.
- **Feed:** ver las publicaciones de la comunidad.
- **Crear publicación:** escribir un texto y, de forma opcional, adjuntar una imagen o un libro.
- **Mi perfil:** consultar y modificar los datos del perfil.
- **Usuarios:** ver a las demás personas registradas.
- **Perfil de otro usuario:** consultar su información y abrir un chat.
- **Chat:** intercambiar mensajes privados en tiempo real.

## Tecnologías utilizadas

- **Kotlin y Android Studio:** desarrollo de la aplicación.
- **Room:** guardar los libros en el dispositivo.
- **Retrofit y Gson:** consultar y leer los datos de Open Library.
- **Open Library:** catálogo online de libros.
- **Firebase Authentication:** registro e inicio de sesión.
- **Cloud Firestore:** guardar perfiles, publicaciones, conversaciones y mensajes.
- **Cloudinary:** guardar las imágenes de las publicaciones.
- **Glide:** mostrar imágenes dentro de la aplicación.

## Cómo está organizado el proyecto

- `app/src/main/java/com/example/miappLibreria/`: contiene las Activities, los modelos, los adaptadores, los ViewModels y los repositorios.
- `app/src/main/res/layout/`: contiene los diseños XML de las pantallas.
- `RepositorioLibros`: reúne las operaciones relacionadas con los libros y sus datos guardados.
- `RepositorioComunidad`: reúne las operaciones de la comunidad con Firestore.
- `LibrosOnlineViewModel`, `PublicacionesViewModel`, `ChatViewModel`, `PerfilViewModel` y `UsuarioViewModel`: gestionan los datos que muestran distintas pantallas.

## Cómo abrir y ejecutar la aplicación

1. Descargar o clonar este repositorio.
2. Abrir la carpeta del proyecto desde Android Studio.
3. Esperar a que termine la sincronización de Gradle.
4. Ejecutar la aplicación en un emulador o en un dispositivo Android.

El proyecto incluye el archivo `app/google-services.json` para la configuración de Firebase. Para utilizar las funciones online es necesario que los servicios de Firebase y Cloudinary sigan disponibles y estén configurados para este proyecto.

Para generar un APK desde Android Studio, se puede utilizar **Build → Build APK(s)**.

## Capturas de la aplicación

Antes de la entrega se añadirán aquí capturas reales de las pantallas principales: biblioteca, búsqueda online, feed de la comunidad, creación de publicaciones, perfil y chat.

## Pruebas realizadas

La aplicación se ha probado con dos cuentas distintas. Entre las comprobaciones realizadas están la creación y eliminación de publicaciones propias, la visualización de publicaciones desde la otra cuenta, el envío y recepción de mensajes en ambos sentidos, la conservación del historial del chat y la publicación de libros encontrados en Open Library.

También se ha comprobado que la aplicación compila correctamente mediante Gradle.

## Versión final

La versión que se presenta para la entrega está identificada con la etiqueta Git **`v-final`**.
