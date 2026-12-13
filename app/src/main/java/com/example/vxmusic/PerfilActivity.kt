package com.example.vxmusic

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.vxmusic.repositorio.UsuarioRepository
import com.example.vxmusic.viewmodel.UsuarioViewModel
import com.example.vxmusic.viewmodel.UsuarioViewModelFactory
import kotlinx.coroutines.launch

class PerfilActivity : AppCompatActivity() {

    private lateinit var viewModel: UsuarioViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        val editNombre = findViewById<EditText>(R.id.editNombrePerfil)
        val editBiografia = findViewById<EditText>(R.id.editBiografia)
        val tvCorreo = findViewById<TextView>(R.id.tvCorreoPerfil)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarPerfil)
        val btnVolver = findViewById<Button>(R.id.btnVolverPerfil)

        val repository = UsuarioRepository()
        val factory = UsuarioViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[UsuarioViewModel::class.java]

        viewModel.cargarUsuarioActual()

        lifecycleScope.launch {
            viewModel.usuario.collect { usuario ->
                if (usuario != null) {
                    editNombre.setText(usuario.nombre)
                    editBiografia.setText(usuario.biografia)
                    tvCorreo.text = usuario.correo
                }
            }
        }

        lifecycleScope.launch {
            viewModel.mensaje.collect { mensaje ->
                if (mensaje != null) {
                    Toast.makeText(this@PerfilActivity, mensaje, Toast.LENGTH_SHORT).show()
                    viewModel.limpiarMensaje()
                }
            }
        }

        // Guardar cambios
        btnGuardar.setOnClickListener {
            val nombre = editNombre.text.toString().trim()
            val biografia = editBiografia.text.toString().trim()

            if (nombre.isEmpty()) {
                editNombre.error = "Escribe tu nombre"
            } else {
                viewModel.actualizarPerfil(nombre, biografia)
            }
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}

