package com.example.vxmusic

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.vxmusic.modelo.Publicacion
import com.example.vxmusic.repositorio.PublicacionRepository
import com.example.vxmusic.viewmodel.PublicacionViewModel
import com.example.vxmusic.viewmodel.PublicacionViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PublicacionesActivity : AppCompatActivity() {

    private lateinit var viewModel: PublicacionViewModel
    private lateinit var contenedor: LinearLayout
    private lateinit var editPublicacion: EditText
    private lateinit var imgVistaPrevia: ImageView
    private lateinit var btnQuitarImagen: Button

    private var imagenSeleccionada: Uri? = null

    private val selectorImagen = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {
            imagenSeleccionada = uri

            imgVistaPrevia.setImageURI(uri)
            imgVistaPrevia.visibility = View.VISIBLE
            btnQuitarImagen.visibility = View.VISIBLE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_publicaciones)

        contenedor = findViewById(R.id.contenedorPublicaciones)
        editPublicacion = findViewById(R.id.editPublicacion)

        imgVistaPrevia = findViewById(R.id.imgVistaPrevia)
        btnQuitarImagen = findViewById(R.id.btnQuitarImagen)

        val btnPublicar = findViewById<Button>(R.id.btnPublicar)
        val btnVolver = findViewById<Button>(R.id.btnVolverPublicaciones)
        val btnSeleccionarImagen =
            findViewById<Button>(R.id.btnSeleccionarImagen)

        val repository = PublicacionRepository()
        val factory = PublicacionViewModelFactory(repository)

        viewModel = ViewModelProvider(
            this,
            factory
        )[PublicacionViewModel::class.java]

        // Observar publicaciones
        lifecycleScope.launch {
            viewModel.publicaciones.collect { publicaciones ->
                mostrarPublicaciones(publicaciones)
            }
        }

        // Observar mensajes
        lifecycleScope.launch {
            viewModel.mensaje.collect { mensaje ->

                if (mensaje != null) {
                    Toast.makeText(
                        this@PublicacionesActivity,
                        mensaje,
                        Toast.LENGTH_SHORT
                    ).show()

                    viewModel.limpiarMensaje()
                }
            }
        }

        // Seleccionar imagen
        btnSeleccionarImagen.setOnClickListener {
            selectorImagen.launch("image/*")
        }

        // Quitar imagen seleccionada
        btnQuitarImagen.setOnClickListener {
            imagenSeleccionada = null
            imgVistaPrevia.setImageDrawable(null)
            imgVistaPrevia.visibility = View.GONE
            btnQuitarImagen.visibility = View.GONE
        }

        // Publicar contenido
        btnPublicar.setOnClickListener {

            val texto = editPublicacion.text.toString().trim()

            if (texto.isEmpty()) {
                editPublicacion.error = "Escribe algo antes de publicar"
            } else {

                viewModel.crearPublicacion(
                    this,
                    texto,
                    imagenSeleccionada
                )

                editPublicacion.text.clear()
            }
        }

        viewModel.cargarPublicaciones()

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun mostrarPublicaciones(
        publicaciones: List<Publicacion>
    ) {

        contenedor.removeAllViews()

        if (publicaciones.isEmpty()) {

            val mensaje = TextView(this).apply {
                text = "Todavía no hay publicaciones"
                textSize = 15f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }

            contenedor.addView(mensaje)
            return
        }

        val uidActual = viewModel.obtenerMiUid()

        publicaciones.forEach { publicacion ->

            val tarjeta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 20, 20, 20)
                setBackgroundColor(Color.rgb(48, 36, 63))
            }

            val nombre = TextView(this).apply {
                text = publicacion.nombreUsuario
                textSize = 18f
                setTextColor(Color.rgb(179, 136, 255))
            }

            val texto = TextView(this).apply {
                text = publicacion.texto
                textSize = 15f
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }

            tarjeta.addView(nombre)
            tarjeta.addView(texto)

            // Mostrar imagen si la publicación tiene una
            if (publicacion.imagenUrl.isNotBlank()) {

                val imagen = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        500
                    )

                    scaleType = ImageView.ScaleType.CENTER_CROP
                    contentDescription = "Imagen de la publicación"
                }

                Glide.with(this)
                    .load(publicacion.imagenUrl)
                    .into(imagen)

                tarjeta.addView(imagen)
            }

            val fecha = TextView(this).apply {

                val formato = SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
                )

                text = formato.format(Date(publicacion.fecha))
                textSize = 12f
                setTextColor(Color.LTGRAY)
                setPadding(0, 12, 0, 0)
            }

            tarjeta.addView(fecha)

            // Solo mostrar eliminar en publicaciones propias
            if (publicacion.uid == uidActual) {

                val btnEliminar = Button(this).apply {
                    text = "ELIMINAR"
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.rgb(90, 61, 112))

                    setOnClickListener {
                        viewModel.eliminarPublicacion(publicacion)
                    }
                }

                tarjeta.addView(btnEliminar)
            }

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }

            contenedor.addView(tarjeta, parametros)
        }
    }
}

