package com.example.vxmusic.repositorio

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    private val db = FirebaseFirestore.getInstance()

    // Comprobar si hay una sesión iniciada
    fun haySesionIniciada(): Boolean {
        return auth.currentUser != null
    }

    // Iniciar sesión
    fun iniciarSesion(
        correo: String,
        contrasena: String,
        callback: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->

                if (tarea.isSuccessful) {
                    callback(true, "Inicio de sesión correcto")
                } else {

                    val mensaje = when (val error = tarea.exception) {

                        is FirebaseNetworkException ->
                            "No hay conexión a Internet. Comprueba tu conexión"

                        is FirebaseAuthException -> when (error.errorCode) {
                            "ERROR_INVALID_CREDENTIAL",
                            "ERROR_WRONG_PASSWORD",
                            "ERROR_USER_NOT_FOUND" ->
                                "Correo o contraseña incorrectos"

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Demasiados intentos. Prueba más tarde"

                            else ->
                                "No se pudo iniciar sesión. Inténtalo de nuevo"
                        }

                        else ->
                            "Ha ocurrido un error inesperado"
                    }

                    callback(false, mensaje)
                }
            }
    }

    // Registrar usuario y guardar su perfil
    fun registrarUsuario(
        nombre: String,
        correo: String,
        contrasena: String,
        callback: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener { tarea ->

                if (tarea.isSuccessful) {

                    val uid = auth.currentUser?.uid

                    if (uid == null) {
                        callback(false, "No se pudo obtener el usuario registrado")
                        return@addOnCompleteListener
                    }

                    val datosUsuario = hashMapOf(
                        "nombre" to nombre,
                        "correo" to correo,
                        "fechaRegistro" to Timestamp.now()
                    )

                    db.collection("usuarios")
                        .document(uid)
                        .set(datosUsuario)
                        .addOnSuccessListener {
                            callback(true, "Registro completado correctamente")
                        }
                        .addOnFailureListener {
                            callback(
                                false,
                                "La cuenta se creó, pero no se pudo guardar el perfil"
                            )
                        }

                } else {

                    val mensaje = when (val error = tarea.exception) {

                        is FirebaseNetworkException ->
                            "No hay conexión a Internet. Comprueba tu conexión"

                        is FirebaseAuthException -> when (error.errorCode) {
                            "ERROR_EMAIL_ALREADY_IN_USE" ->
                                "Este correo ya tiene una cuenta"

                            "ERROR_WEAK_PASSWORD" ->
                                "La contraseña es demasiado débil"

                            "ERROR_INVALID_EMAIL" ->
                                "El correo electrónico no es válido"

                            "ERROR_TOO_MANY_REQUESTS" ->
                                "Demasiados intentos. Prueba más tarde"

                            else ->
                                "No se pudo crear la cuenta. Inténtalo de nuevo"
                        }

                        else ->
                            "Ha ocurrido un error inesperado"
                    }

                    callback(false, mensaje)
                }
            }
    }
}