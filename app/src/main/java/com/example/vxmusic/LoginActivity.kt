
package com.example.vxmusic

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.vxmusic.repositorio.AuthRepository
import com.example.vxmusic.viewmodel.AuthViewModel
import com.example.vxmusic.viewmodel.AuthViewModelFactory

class LoginActivity : AppCompatActivity() {

    private lateinit var etCorreo: EditText
    private lateinit var etContrasena: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var progressBarLogin: ProgressBar
    private lateinit var tvIrRegistro: TextView

    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val factory = AuthViewModelFactory(AuthRepository())
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        if (viewModel.haySesionIniciada()) {
            irAMain()
            return
        }

        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        progressBarLogin = findViewById(R.id.progressBarLogin)
        tvIrRegistro = findViewById(R.id.tvIrRegistro)

        tvIrRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        btnIniciarSesion.setOnClickListener {
            iniciarSesion()
        }
    }

    private fun iniciarSesion() {
        val correo = etCorreo.text.toString().trim()
        val contrasena = etContrasena.text.toString()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(
                this,
                "Rellena todos los campos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(
                this,
                "Introduce un correo electrónico válido",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        progressBarLogin.visibility = View.VISIBLE
        btnIniciarSesion.isEnabled = false

        viewModel.iniciarSesion(correo, contrasena) { correcto, mensaje ->

            progressBarLogin.visibility = View.GONE
            btnIniciarSesion.isEnabled = true

            if (correcto) {
                Toast.makeText(
                    this,
                    mensaje,
                    Toast.LENGTH_SHORT
                ).show()

                irAMain()
            } else {
                Toast.makeText(
                    this,
                    mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun irAMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
