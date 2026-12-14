package com.example.miappLibreria

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.view.View
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.File
import android.annotation.SuppressLint
import android.location.Location
import android.widget.TextView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class MainActivity : AppCompatActivity() {

    private lateinit var autenticacionViewModel: AutenticacionViewModel
    private lateinit var librosViewModel: LibrosOnlineViewModel

    //Para emmpezar creo varibles para guardar la ruta de la foto y el archivo donde se hace
    private var fotoPath: String? = null
    private var archivoFotoActual: File? = null
    private lateinit var ivFoto: ImageView
    private lateinit var tvUbicacion: TextView

    //Permiso para utilizar la cámara:
    private val pedirPermisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            lanzarCamara()
        } else {
            Toast.makeText(
                this,
                "Sin permiso no puedo hacer la foto",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    //Resultado de la cámara
    private val hacerFoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito: Boolean ->
        val archivo = archivoFotoActual

        if (exito && archivo != null) {
            fotoPath = archivo.absolutePath
            ivFoto.setImageBitmap(Fotos.cargar(fotoPath))
            ivFoto.visibility = View.VISIBLE
        } else {
            archivo?.delete()
        }
    }

    //Con la función elegirDeGaleria consigo ejecutar la galería y guardar la foto elegida
    private val elegirDeGaleria = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val ruta = Fotos.copiarDesdeUri(this, uri)

            if (ruta != null) {
                fotoPath = ruta
                ivFoto.setImageBitmap(Fotos.cargar(ruta))
                ivFoto.visibility = View.VISIBLE
            }
        }
    }

    //En clienteUbicacion se guarda el servicio que permite obtener la ubicación
    private lateinit var clienteUbicacion: FusedLocationProviderClient

    //Aquí se guarda la latitud y la longitud cuando se consiga la ubicación
    private var latitud: Double? = null
    private var longitud: Double? = null

    //Permisos necesarios para obtener la ubicación:
    private val pedirPermisosUbicacion = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        val fina = resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val aproximada = resultado[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fina || aproximada) {
            obtenerUbicacion()
        } else {
            Toast.makeText(
                this,
                "Sin permiso no puedo saber dónde estás",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        //Instancia de Firebase Authentication y comprobación de la sesión
        autenticacionViewModel = ViewModelProvider(this)[AutenticacionViewModel::class.java]
        librosViewModel = ViewModelProvider(this)[LibrosOnlineViewModel::class.java]

        val uidUsuario = autenticacionViewModel.obtenerUidActual()

        if (uidUsuario == null) {
            volverAlLogin()
            return
        }

        //La siguiente función sirve para que se pueda abrir la pantalla de perfil del usuario actual:
        findViewById<Button>(R.id.btnMiPerfil).setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            intent.putExtra("uid", uidUsuario)
            startActivity(intent)
        }

        //Abro la lista de usuarios de la comunidad
        findViewById<Button>(R.id.btnUsuarios).setOnClickListener {
            startActivity(
                Intent(this, UsuariosActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btnFeed).setOnClickListener {
            startActivity(
                Intent(this, FeedActivity::class.java)
            )
        }

        //Conecto con Firestore para recuperar el nombre del usuario registrado
        val textoSaludo = findViewById<TextView>(R.id.tvSaludoUsuario)

        autenticacionViewModel.nombreUsuario.observe(this) { nombre ->
            textoSaludo.text = if (!nombre.isNullOrBlank()) {
                "¡HOLA  $nombre!"
            } else {
                "Hola"
            }
        }

        autenticacionViewModel.mensaje.observe(this) { mensaje ->
            if (!mensaje.isNullOrBlank()) {
                textoSaludo.text = "Hola"
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        autenticacionViewModel.cargarNombreUsuario(uidUsuario)
        //Con este botón cierro la sesión actual y vuelvo al Login
        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            autenticacionViewModel.cerrarSesion()
            volverAlLogin()
        }

        //clienteUbicacion sirve para el servicio que me permite obtener la ubicación
        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this)

        //Texto donde se mostran las coordenadas:
        tvUbicacion = findViewById(R.id.tvUbicacion)

        //Con ivFoto se enlaza la imagen donde se mostrará la foto
        ivFoto = findViewById(R.id.ivFoto)

        //Y con el siguiente bloque se logra que la cámara se abra al pulsar el botón
        findViewById<Button>(R.id.btnFoto).setOnClickListener {
            pulsarBotonFoto()
        }

        //btnGaleria para abrir la galeria
        findViewById<Button>(R.id.btnGaleria).setOnClickListener {
            elegirDeGaleria.launch(
                androidx.activity.result.PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        //btnUbicacion permite obtener la ubicación al pulsar el botón
        findViewById<Button>(R.id.btnUbicacion).setOnClickListener {
            pulsarBotonUbicacion()
        }

        val spinner = findViewById<Spinner>(R.id.spinner)

        val generos = arrayOf(
            "Novela",
            "Fantasía",
            "Misterio",
            "Ciencia ficción",
            "Romance",
            "Terror",
            "Acción"
        )

        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            generos
        )

        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adaptador

        val campoTitulo = findViewById<EditText>(R.id.editTextText)
        val campoAutor = findViewById<EditText>(R.id.editTextText2)
        val campoDescripcion = findViewById<EditText>(R.id.editTextDescripcion)
        val botonGuardar = findViewById<Button>(R.id.button)
        val botonVerLibros = findViewById<Button>(R.id.button2)

        botonGuardar.setOnClickListener {
            val titulo = campoTitulo.text.toString().trim()

            //Con las siguientes condiciones compruebo que se escriben el nombre y el autor del libro
            if (titulo.isEmpty()) {
                Toast.makeText(
                    this,
                    "Escribe el nombre del libro",
                    Toast.LENGTH_SHORT
                ).show()
            } else {

                val autor = campoAutor.text.toString().trim()

                if (autor.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Escribe el autor del libro",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {

                    val genero = spinner.selectedItem.toString()
                    val descripcion = campoDescripcion.text.toString().trim()

                    val libro = Libro(
                        userId = uidUsuario,
                        titulo = titulo,
                        autor = autor,
                        genero = genero,
                        descripcion = descripcion,
                        latitud = latitud,
                        longitud = longitud,
                        fotoPath = fotoPath
                    )

                    //Este bloque sirve para guardar el libro en la base de datos y después limpiar los campos
                    librosViewModel.guardarLibro(libro) { guardado ->
                        if (guardado) {
                            Toast.makeText(
                                this@MainActivity,
                                "Libro guardado: $titulo",
                                Toast.LENGTH_SHORT
                            ).show()

                            campoTitulo.text.clear()
                            campoAutor.text.clear()
                            campoDescripcion.text.clear()

                            //Limpio la foto y la ubicación para el siguiente libro
                            fotoPath = null
                            latitud = null
                            longitud = null

                            ivFoto.setImageDrawable(null)
                            ivFoto.visibility = View.GONE

                            tvUbicacion.text = ""
                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                "No se ha podido guardar el libro",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        botonVerLibros.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    ListaLibrosActivity::class.java
                )
            )
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }

    //Esta función permite volver al Login sin conservar las pantallas anteriores
    private fun volverAlLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    //Comprobación de permiso para utilizar la cámara:
    private fun pulsarBotonFoto() {
        val permiso = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        )

        if (permiso == PackageManager.PERMISSION_GRANTED) {
            lanzarCamara()
        } else {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    //Creo el archivo donde se guardará la foto y abro la cámara
    private fun lanzarCamara() {
        val archivo = Fotos.crearArchivo(this)
        archivoFotoActual = archivo
        hacerFoto.launch(Fotos.uriDe(this, archivo))
    }

    //Permisos para obtener la ubicación
    private fun tienePermisoUbicacion(): Boolean {
        val fina = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val aprox = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        return fina == PackageManager.PERMISSION_GRANTED ||
                aprox == PackageManager.PERMISSION_GRANTED
    }

    //Compruebo los permisos y pido la ubicación
    private fun pulsarBotonUbicacion() {
        if (tienePermisoUbicacion()) {
            obtenerUbicacion()
        } else {
            pedirPermisosUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun obtenerUbicacion() {
        clienteUbicacion
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { ubicacion: Location? ->
                if (ubicacion != null) {
                    latitud = ubicacion.latitude
                    longitud = ubicacion.longitude

                    tvUbicacion.text = "Ubicación: " +
                            "%.4f".format(ubicacion.latitude) +
                            ", " + "%.4f".format(ubicacion.longitude)
                } else {
                    Toast.makeText(
                        this,
                        "No se ha podido obtener la ubicación",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
}
