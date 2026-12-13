package com.example.vxmusic.repositorio

import com.example.vxmusic.modelo.Mensaje
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun obtenerUidActual(): String? {
        return auth.currentUser?.uid
    }

    private fun obtenerChatId(uid1: String, uid2: String): String {
        return listOf(uid1, uid2).sorted().joinToString("_")
    }

    private fun obtenerParticipantes(uid1: String, uid2: String): List<String> {
        return listOf(uid1, uid2).sorted()
    }


    fun escucharMensajes(
        otroUsuarioUid: String,
        callback: (List<Mensaje>) -> Unit,
        listenerPreparado: (ListenerRegistration) -> Unit
    ) {
        val miUid = auth.currentUser?.uid ?: return
        val chatId = obtenerChatId(miUid, otroUsuarioUid)
        val chatRef = db.collection("chats").document(chatId)

        chatRef.set(
            mapOf("participantes" to obtenerParticipantes(miUid, otroUsuarioUid))
        ).addOnSuccessListener {

            val listener = chatRef.collection("mensajes")
                .orderBy("fecha", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->

                    if (error != null || snapshot == null) {
                        callback(emptyList())
                        return@addSnapshotListener
                    }

                    val mensajes = snapshot.documents.mapNotNull { documento ->
                        documento.toObject(Mensaje::class.java)?.copy(
                            id = documento.id
                        )
                    }

                    callback(mensajes)
                }

            listenerPreparado(listener)

        }.addOnFailureListener {
            callback(emptyList())
        }
    }


    fun enviarMensaje(
        otroUsuarioUid: String,
        texto: String,
        callback: (Boolean, String?) -> Unit
    ) {

        val miUid = auth.currentUser?.uid

        if (miUid == null) {
            callback(false, "No hay una sesión iniciada")
            return
        }

        if (texto.isBlank()) {
            callback(false, "El mensaje no puede estar vacío")
            return
        }

        val chatId = obtenerChatId(miUid, otroUsuarioUid)
        val chatRef = db.collection("chats").document(chatId)

        chatRef.set(
            mapOf("participantes" to obtenerParticipantes(miUid, otroUsuarioUid))
        ).addOnSuccessListener {

            val mensaje = Mensaje(
                emisorUid = miUid,
                receptorUid = otroUsuarioUid,
                texto = texto.trim(),
                fecha = System.currentTimeMillis()
            )

            chatRef.collection("mensajes")
                .add(mensaje)
                .addOnSuccessListener {
                    callback(true, "Mensaje enviado")
                }
                .addOnFailureListener { error ->
                    callback(false, error.message)
                }

        }.addOnFailureListener { error ->
            callback(false, error.message)
        }
    }
}
