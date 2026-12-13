package com.example.vxmusic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vxmusic.modelo.Mensaje
import com.example.vxmusic.repositorio.ChatRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _mensajes = MutableStateFlow<List<Mensaje>>(emptyList())
    val mensajes: StateFlow<List<Mensaje>> = _mensajes

    private val _mensajeEstado = MutableStateFlow<String?>(null)
    val mensajeEstado: StateFlow<String?> = _mensajeEstado

    private var listener: ListenerRegistration? = null

    fun cargarMensajes(otroUsuarioUid: String) {
        listener?.remove()

        repository.escucharMensajes(
            otroUsuarioUid,
            callback = { lista ->
                _mensajes.value = lista
            },
            listenerPreparado = { nuevoListener ->
                listener?.remove()
                listener = nuevoListener
            }
        )
    }

    fun enviarMensaje(otroUsuarioUid: String, texto: String) {
        if (texto.isBlank()) {
            _mensajeEstado.value = "Escribe un mensaje"
            return
        }

        repository.enviarMensaje(otroUsuarioUid, texto) { correcto, mensaje ->
            _mensajeEstado.value = mensaje
        }
    }

    fun limpiarEstado() {
        _mensajeEstado.value = null
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }

    fun obtenerMiUid(): String? {
        return repository.obtenerUidActual()
    }
}
