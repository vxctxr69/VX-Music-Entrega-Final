package com.example.vxmusic.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vxmusic.modelo.Publicacion
import com.example.vxmusic.repositorio.PublicacionRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PublicacionViewModel(
    private val repository: PublicacionRepository
) : ViewModel() {

    private val _publicaciones = MutableStateFlow<List<Publicacion>>(emptyList())
    val publicaciones: StateFlow<List<Publicacion>> = _publicaciones

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    private var listener: ListenerRegistration? = null

    // Iniciar escucha del feed
    fun cargarPublicaciones() {
        if (listener != null) return

        listener = repository.escucharPublicaciones { lista, error ->
            if (lista != null) {
                _publicaciones.value = lista
            }

            if (error != null) {
                _mensaje.value = error
            }
        }
    }

    // Crear publicación
    fun crearPublicacion(
        context: Context,
        texto: String,
        imagenUri: Uri?
    ) {
        if (texto.isBlank()) {
            _mensaje.value = "Escribe algo antes de publicar"
            return
        }

        viewModelScope.launch {
            repository.crearPublicacion(
                context,
                texto,
                imagenUri
            ) { correcto, mensaje ->
                _mensaje.value = mensaje
            }
        }
    }

    // Eliminar publicación
    fun eliminarPublicacion(publicacion: Publicacion) {
        repository.eliminarPublicacion(publicacion) { correcto, mensaje ->
            _mensaje.value = mensaje
        }
    }

    fun obtenerMiUid(): String? {
        return repository.obtenerUidActual()
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}

