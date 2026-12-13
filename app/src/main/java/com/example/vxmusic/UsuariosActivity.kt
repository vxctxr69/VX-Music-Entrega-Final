package com.example.vxmusic

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.vxmusic.repositorio.UsuarioRepository
import com.example.vxmusic.viewmodel.UsuarioViewModel
import com.example.vxmusic.viewmodel.UsuarioViewModelFactory
import kotlinx.coroutines.launch
import android.content.Intent

class UsuariosActivity : AppCompatActivity() {

    private lateinit var viewModel: UsuarioViewModel
    private lateinit var contenedor: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_usuarios)

        contenedor = findViewById(R.id.contenedorUsuarios)
        val btnVolver = findViewById<Button>(R.id.btnVolverUsuarios)

        val repository = UsuarioRepository()
        val factory = UsuarioViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[UsuarioViewModel::class.java]

        lifecycleScope.launch {
            viewModel.usuarios.collect { usuarios ->
                contenedor.removeAllViews()

                if (usuarios.isEmpty()) {
                    mostrarMensaje("Todavía no hay usuarios registrados")
                } else {
                    val uidActual = repository.obtenerUidActual()

                    usuarios
                        .filter { it.uid != uidActual }
                        .forEach { usuario ->

                            val tarjeta = LinearLayout(this@UsuariosActivity).apply {
                                orientation = LinearLayout.VERTICAL
                                setPadding(20, 20, 20, 20)
                                setBackgroundColor(Color.rgb(48, 36, 63))
                            }

                            val nombre = TextView(this@UsuariosActivity).apply {
                                text = usuario.nombre
                                textSize = 19f
                                setTextColor(Color.rgb(179, 136, 255))
                            }

                            val biografia = TextView(this@UsuariosActivity).apply {
                                text = if (usuario.biografia.isBlank()) {
                                    "Sin biografía"
                                } else {
                                    usuario.biografia
                                }
                                textSize = 14f
                                setTextColor(Color.WHITE)
                                setPadding(0, 8, 0, 0)
                            }

                            tarjeta.addView(nombre)
                            tarjeta.addView(biografia)

                            val parametros = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = 16
                            }

                            contenedor.addView(tarjeta, parametros)

                            tarjeta.setOnClickListener {
                                val intent = Intent(this@UsuariosActivity, ChatActivity::class.java)
                                intent.putExtra("otroUsuarioUid", usuario.uid)
                                intent.putExtra("nombreUsuario", usuario.nombre)
                                startActivity(intent)
                            }
                        }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.mensaje.collect { mensaje ->
                if (mensaje != null) {
                    Toast.makeText(
                        this@UsuariosActivity,
                        mensaje,
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.limpiarMensaje()
                }
            }
        }

        viewModel.cargarUsuarios()

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        val texto = TextView(this).apply {
            text = mensaje
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        contenedor.addView(texto)
    }
}
