package com.example.vxmusic.viewmodel

import androidx.lifecycle.ViewModel
import com.example.vxmusic.modelo.Usuario
import com.example.vxmusic.repositorio.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UsuarioViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun cargarUsuario(uid: String) {
        repository.obtenerUsuario(uid) { usuario, error ->
            _usuario.value = usuario
            _mensaje.value = error
        }
    }

    fun actualizarPerfil(nombre: String, biografia: String) {
        repository.actualizarPerfil(nombre, biografia) { correcto, error ->
            if (correcto) {
                _mensaje.value = "Perfil actualizado correctamente"
            } else {
                _mensaje.value = error
            }
        }
    }

    fun cargarUsuarios() {
        repository.obtenerUsuarios { lista, error ->
            if (lista != null) {
                _usuarios.value = lista
            } else {
                _mensaje.value = error
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun cargarUsuarioActual() {
        val uid = repository.obtenerUidActual()

        if (uid != null) {
            cargarUsuario(uid)
        } else {
            _mensaje.value = "No hay ningún usuario conectado"
        }
    }

    fun cerrarSesion() {
        repository.cerrarSesion()
    }
}

