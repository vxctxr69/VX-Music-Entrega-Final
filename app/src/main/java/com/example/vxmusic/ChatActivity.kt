package com.example.vxmusic

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.vxmusic.modelo.Mensaje
import com.example.vxmusic.viewmodel.ChatViewModel
import com.example.vxmusic.viewmodel.ChatViewModelFactory
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private lateinit var viewModel: ChatViewModel
    private lateinit var contenedorMensajes: LinearLayout

    private lateinit var otroUsuarioUid: String
    private lateinit var nombreUsuario: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        otroUsuarioUid = intent.getStringExtra("otroUsuarioUid") ?: ""
        nombreUsuario = intent.getStringExtra("nombreUsuario") ?: "Usuario"

        if (otroUsuarioUid.isBlank()) {
            finish()
            return
        }

        val txtNombreChat = findViewById<TextView>(R.id.txtNombreChat)
        val editMensaje = findViewById<EditText>(R.id.editMensaje)
        val btnEnviar = findViewById<Button>(R.id.btnEnviarMensaje)
        val btnVolver = findViewById<Button>(R.id.btnVolverChat)

        contenedorMensajes = findViewById(R.id.contenedorMensajes)

        txtNombreChat.text = nombreUsuario

        val factory = ChatViewModelFactory()
        viewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]

        lifecycleScope.launch {
            viewModel.mensajes.collect { mensajes ->
                mostrarMensajes(mensajes)
            }
        }

        lifecycleScope.launch {
            viewModel.mensajeEstado.collect { mensaje ->
                if (mensaje != null) {
                    Toast.makeText(
                        this@ChatActivity,
                        mensaje,
                        Toast.LENGTH_SHORT
                    ).show()

                    viewModel.limpiarEstado()
                }
            }
        }

        viewModel.cargarMensajes(otroUsuarioUid)

        btnEnviar.setOnClickListener {
            val texto = editMensaje.text.toString()

            if (texto.isNotBlank()) {
                viewModel.enviarMensaje(otroUsuarioUid, texto)
                editMensaje.text.clear()
            }
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }


    private fun mostrarMensajes(mensajes: List<Mensaje>) {
        contenedorMensajes.removeAllViews()

        val miUid = viewModel.obtenerMiUid()

        for (mensaje in mensajes) {

            val esMio = mensaje.emisorUid == miUid

            val texto = TextView(this).apply {
                text = getString(
                    R.string.mensaje_con_hora,
                    mensaje.texto,
                    java.text.SimpleDateFormat(
                        "HH:mm",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date(mensaje.fecha))
                )
                textSize = 16f
                setTextColor(android.graphics.Color.WHITE)
                setPadding(20, 14, 20, 14)

                setBackgroundColor(
                    if (esMio) {
                        android.graphics.Color.rgb(110, 65, 160)
                    } else {
                        android.graphics.Color.rgb(48, 36, 63)
                    }
                )
            }

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parametros.bottomMargin = 12

            parametros.gravity = if (esMio) {
                android.view.Gravity.END
            } else {
                android.view.Gravity.START
            }

            contenedorMensajes.addView(texto, parametros)
        }
    }
}
