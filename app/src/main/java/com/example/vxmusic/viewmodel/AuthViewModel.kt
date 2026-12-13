package com.example.vxmusic.viewmodel

import androidx.lifecycle.ViewModel
import com.example.vxmusic.repositorio.AuthRepository

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    fun haySesionIniciada(): Boolean {
        return repository.haySesionIniciada()
    }

    fun iniciarSesion(
        correo: String,
        contrasena: String,
        callback: (Boolean, String?) -> Unit
    ) {
        repository.iniciarSesion(correo, contrasena, callback)
    }

    fun registrarUsuario(
        nombre: String,
        correo: String,
        contrasena: String,
        callback: (Boolean, String?) -> Unit
    ) {
        repository.registrarUsuario(
            nombre,
            correo,
            contrasena,
            callback
        )
    }
}