package com.example.vxmusic.repositorio

import android.content.Context
import android.net.Uri
import com.example.vxmusic.cloudinary.CloudinaryClient
import com.example.vxmusic.modelo.Publicacion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class PublicacionRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun obtenerUidActual(): String? {
        return auth.currentUser?.uid
    }

    // Escuchar publicaciones en tiempo real
    fun escucharPublicaciones(
        callback: (List<Publicacion>?, String?) -> Unit
    ): ListenerRegistration {

        return db.collection("publicaciones")
            .orderBy(
                "fecha",
                com.google.firebase.firestore.Query.Direction.DESCENDING
            )
            .addSnapshotListener { resultado, error ->

                if (error != null) {
                    callback(null, "Error al cargar las publicaciones")
                    return@addSnapshotListener
                }

                val publicaciones = resultado?.documents?.map { documento ->
                    Publicacion(
                        id = documento.id,
                        uid = documento.getString("uid") ?: "",
                        nombreUsuario = documento.getString("nombreUsuario") ?: "",
                        texto = documento.getString("texto") ?: "",
                        imagenUrl = documento.getString("imagenUrl") ?: "",
                        fecha = documento.getLong("fecha") ?: 0L
                    )
                } ?: emptyList()

                callback(publicaciones, null)
            }
    }

    // Subir imagen a Cloudinary
    private suspend fun subirImagen(
        context: Context,
        uri: Uri
    ): String = withContext(Dispatchers.IO) {

        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw Exception("No se pudo abrir la imagen")

        val archivo = File.createTempFile("imagen_", ".jpg", context.cacheDir)

        try {
            inputStream.use { entrada ->
                archivo.outputStream().use { salida ->
                    entrada.copyTo(salida)
                }
            }

            val cuerpoImagen = archivo.asRequestBody("image/*".toMediaType())

            val imagen = MultipartBody.Part.createFormData(
                "file",
                archivo.name,
                cuerpoImagen
            )

            val preset = "vxmusic_unsigned"
                .toRequestBody("text/plain".toMediaType())

            val respuesta = CloudinaryClient.api.subirImagen(
                imagen,
                preset
            )

            if (respuesta.secure_url.isBlank()) {
                throw Exception("Cloudinary no devolvió una URL")
            }

            respuesta.secure_url

        } finally {
            archivo.delete()
        }
    }

    // Crear una publicación
    suspend fun crearPublicacion(
        context: Context,
        texto: String,
        imagenUri: Uri?,
        callback: (Boolean, String?) -> Unit
    ) {

        val usuario = auth.currentUser

        if (usuario == null) {
            callback(false, "Debes iniciar sesión")
            return
        }

        try {
            val imagenUrl = if (imagenUri != null) {
                subirImagen(context, imagenUri)
            } else {
                ""
            }

            val documento = db.collection("usuarios")
                .document(usuario.uid)
                .get()
                .await()

            val nombre = documento.getString("nombre") ?: "Usuario"

            val datos = hashMapOf(
                "uid" to usuario.uid,
                "nombreUsuario" to nombre,
                "texto" to texto,
                "imagenUrl" to imagenUrl,
                "fecha" to System.currentTimeMillis()
            )

            db.collection("publicaciones")
                .add(datos)
                .await()

            callback(true, "Publicación creada")

        } catch (e: Exception) {
            callback(false, "No se pudo crear la publicación: ${e.message}")
        }
    }

    // Eliminar una publicación propia
    fun eliminarPublicacion(
        publicacion: Publicacion,
        callback: (Boolean, String?) -> Unit
    ) {
        val uidActual = auth.currentUser?.uid

        if (uidActual == null || uidActual != publicacion.uid) {
            callback(false, "No puedes eliminar esta publicación")
            return
        }

        db.collection("publicaciones")
            .document(publicacion.id)
            .delete()
            .addOnSuccessListener {
                callback(true, "Publicación eliminada")
            }
            .addOnFailureListener {
                callback(false, "No se pudo eliminar la publicación")
            }
    }
}


