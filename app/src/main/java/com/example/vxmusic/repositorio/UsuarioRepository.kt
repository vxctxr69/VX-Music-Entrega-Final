package com.example.vxmusic.repositorio

import com.example.vxmusic.modelo.Usuario
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UsuarioRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun obtenerUidActual(): String? {
        return auth.currentUser?.uid
    }

    // Obtener el perfil de un usuario
    fun obtenerUsuario(
        uid: String,
        callback: (Usuario?, String?) -> Unit
    ) {
        db.collection("usuarios")
            .document(uid)
            .get()
            .addOnSuccessListener { documento ->

                if (documento.exists()) {
                    val usuario = Usuario(
                        uid = documento.id,
                        nombre = documento.getString("nombre") ?: "",
                        correo = documento.getString("correo") ?: "",
                        biografia = documento.getString("biografia") ?: "",
                        fotoPerfil = documento.getString("fotoPerfil") ?: "",
                        fechaRegistro = documento.getTimestamp("fechaRegistro")
                            ?.toDate()?.toString() ?: ""
                    )

                    callback(usuario, null)
                } else {
                    callback(null, "El usuario no existe")
                }
            }
            .addOnFailureListener {
                callback(null, "No se pudo cargar el perfil")
            }
    }

    // Actualizar el perfil del usuario conectado
    fun actualizarPerfil(
        nombre: String,
        biografia: String,
        callback: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            callback(false, "No hay ningún usuario conectado")
            return
        }

        val datos = hashMapOf(
            "nombre" to nombre,
            "biografia" to biografia
        )

        db.collection("usuarios")
            .document(uid)
            .update(datos as Map<String, Any>)
            .addOnSuccessListener {
                callback(true, null)
            }
            .addOnFailureListener {
                callback(false, "No se pudo actualizar el perfil")
            }
    }

    // Obtener todos los perfiles
    fun obtenerUsuarios(
        callback: (List<Usuario>?, String?) -> Unit
    ) {
        db.collection("usuarios")
            .get()
            .addOnSuccessListener { resultado ->

                val usuarios = resultado.documents.map { documento ->
                    Usuario(
                        uid = documento.id,
                        nombre = documento.getString("nombre") ?: "",
                        correo = documento.getString("correo") ?: "",
                        biografia = documento.getString("biografia") ?: "",
                        fotoPerfil = documento.getString("fotoPerfil") ?: ""
                    )
                }

                callback(usuarios, null)
            }
            .addOnFailureListener {
                callback(null, "No se pudieron cargar los usuarios")
            }
    }

    fun cerrarSesion() {
        auth.signOut()
    }
}
