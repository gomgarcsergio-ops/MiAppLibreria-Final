# MiAppLibreria

Aplicación Android de libros con una pequeña comunidad de lectores.

Proyecto final de Programación Multimedia y Dispositivos Móviles (DAM).  
Alumno: Sergio Gomez Garcia – Diciembre 2026.

Repositorio: https://github.com/gomgarcsergio-ops/MiAppLibreria-Final

## Qué hace la app

- Registro e inicio de sesión con Firebase Authentication
- Libros personales con Room (foto y ubicación)
- Búsqueda de libros en Open Library (Retrofit)
- Favoritos guardados en el móvil
- Perfiles de usuario
- Publicaciones de texto e imagen (Cloudinary + Glide)
- Compartir un libro de Open Library en una publicación
- Feed de la comunidad en tiempo real
- Chat privado entre dos usuarios en tiempo real

## Tecnologías

- Kotlin / Android
- Room
- Retrofit + Gson
- Firebase Authentication
- Cloud Firestore
- Cloudinary
- Glide

## Organización del código

- Activities: pantallas de la aplicación
- ViewModels: estado de la pantalla (carga, error, datos)
- Repositorios: acceso a los datos
  - RepositorioLibros: libros locales y online
  - RepositorioComunidad: perfiles, publicaciones, chat e imágenes
  - RepositorioAutenticacion: login, registro y cierre de sesión

Las Activities no hablan directamente con Firestore ni con Cloudinary.
Piden los datos al ViewModel y este al Repository.

## Cómo abrir el proyecto

1. Abrir la carpeta del proyecto en Android Studio
2. Esperar a que termine la sincronización de Gradle
3. Ejecutar en un emulador o en un dispositivo Android

El archivo `app/google-services.json` está incluido para Firebase.
Para usar la comunidad hace falta conexión a Internet.

## Cómo generar el APK

En Android Studio: **Build → Build APK(s)**  
(o `Build → Build Bundle(s) / APK(s) → Build APK(s)`).

## Cuentas de prueba

Para probar el feed y el chat en tiempo real hace falta usar dos cuentas
(por ejemplo un emulador y un móvil, o dos emuladores).

| | Cuenta 1 | Cuenta 2 |
|---|----------|----------|
| Correo | (pon aquí el correo real) | (pon aquí el correo real) |
| Contraseña | (pon aquí la contraseña) | (pon aquí la contraseña) |

## Autor

Sergio Gomez Garcia – DAM
